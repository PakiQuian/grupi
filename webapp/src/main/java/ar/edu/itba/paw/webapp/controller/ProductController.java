package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.CategoryNotFoundException;
import ar.edu.itba.paw.webapp.exception.LocationNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserAlreadyExistException;
import ar.edu.itba.paw.webapp.form.EditProductForm;
import ar.edu.itba.paw.webapp.form.PoolFromProductForm;
import ar.edu.itba.paw.webapp.form.ProductForm;
import ar.edu.itba.paw.webapp.form.ReviewForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.Optional;

@Controller
public class ProductController {

    private final ProductService productService;
    private final PoolService poolService;
    private final RequestService requestService;
    private final UserService userService;
    private final CompanyService companyService;
    private final CategoryService categoryService;
    private final LocationService locationService;
    private final ReviewService reviewService;

    @Autowired
    public ProductController(
            final UserService userService,
            final ProductService productService,
            final PoolService poolService,
            final RequestService requestService,
            final CompanyService companyService,
            final CategoryService categoryService,
            final ReviewService reviewService,
            final LocationService locationService
    ) {
        this.productService = productService;
        this.poolService = poolService;
        this.requestService = requestService;
        this.userService = userService;
        this.companyService = companyService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.locationService = locationService;
    }

    @RequestMapping(path = "/products", method = RequestMethod.GET)
    public ModelAndView listProducts(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "category_id", required = false) final Integer categoryId,
            @RequestParam(value = "company_id", required = false) final Integer companyId,
            @RequestParam(value = "price_min", required = false) final Double priceMin,
            @RequestParam(value = "price_max", required = false) final Double priceMax,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page,
            @RequestParam(value = "order_by", required = false, defaultValue = "price") final String orderBy,
            @RequestParam(value = "desc", required = false, defaultValue = "false") final Boolean desc
    ) {
        final ModelAndView mav = new ModelAndView("products/list");

        QueryArguments productsConditions = new QueryArguments();
        productsConditions.put("name", search, QueryCondition.ILIKE, false);
        productsConditions.put("category_id", categoryId, QueryCondition.EQUALS, false);
        productsConditions.put("company_id", companyId, QueryCondition.EQUALS, false);
        productsConditions.put("price", priceMin == null ? null : Math.max(priceMin, 0), QueryCondition.GREATER_EQUALS, false);
        productsConditions.put("price", priceMax == null ? null : Math.max(priceMax, 0), QueryCondition.LESS_EQUALS, false);
        productsConditions.put("active", true, QueryCondition.EQUALS, false);

        QueryArguments categoriesConditions = new QueryArguments();
        categoriesConditions.put("productsCount", 0, QueryCondition.GREATER, false);

        mav.addObject("products", productService.filter(productsConditions, page, orderBy, desc));
        mav.addObject("categories", categoryService.filter(categoriesConditions));
        mav.addObject("companies", companyService.getAll());

        return mav;
    }

    @RequestMapping(path = "/products/{id}", method = RequestMethod.GET)
    public ModelAndView detailProduct(
            @PathVariable("id") final int id,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page,
            @ModelAttribute("review_form") final ReviewForm form
    ) {
        final ModelAndView mav = new ModelAndView("products/detail");

        final QueryArguments poolsConditions = new QueryArguments();
        poolsConditions.put("product.id", id, QueryCondition.EQUALS, false);
        poolsConditions.put("p.status", Pool.Status.AVAILABLE.ordinal(), QueryCondition.EQUALS, false);

        final QueryArguments reviewsConditions = new QueryArguments();
        reviewsConditions.put("product_id", id, QueryCondition.EQUALS, false);

        final Optional<User> user = userService.getCurrentUser();

        if (user.isPresent()) {
            final QueryArguments hasInteractedWithProductConditions = new QueryArguments();
            hasInteractedWithProductConditions.put("pool.product_id", id, QueryCondition.EQUALS, false);
            hasInteractedWithProductConditions.put("pool.status", Pool.Status.FINISHED.ordinal(), QueryCondition.EQUALS, false);
            hasInteractedWithProductConditions.put("r.user_id", user.get().getId(), QueryCondition.EQUALS, false);
            hasInteractedWithProductConditions.put("r.status", Request.Status.DELIVERED.ordinal(), QueryCondition.EQUALS, false);

            final Optional<Request> request = requestService.filter(hasInteractedWithProductConditions, 0, null, false).getList().stream().findFirst();
            mav.addObject("hasInteractedWithProduct", request.isPresent());
        }

        mav.addObject("product", productService.findById(id).orElseThrow(ProductNotFoundException::new));
        mav.addObject("pools", poolService.filter(poolsConditions, 0, "p.productsRequestedCount", true));
        mav.addObject("reviews", reviewService.filter(reviewsConditions, page));

        return mav;
    }

    @RequestMapping(path = "/products/create", method = RequestMethod.GET)
    public ModelAndView createProductForm(@ModelAttribute("product_form") final ProductForm form) {
        final ModelAndView mav = new ModelAndView("products/create");
        mav.addObject("categories", categoryService.getAll());
        return mav;
    }

    @RequestMapping(path = "/products/create", method = RequestMethod.POST)
    public ModelAndView createProduct(
            @Valid @ModelAttribute("product_form") final ProductForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return createProductForm(form);
        }

        final User user = userService.getCurrentUser().orElseThrow(UserAlreadyExistException::new);
        final Category category = categoryService.findById(form.getCategoryId()).orElseThrow(CategoryNotFoundException::new);

        final Product product = productService.create(
                form.getName(),
                form.getDescription(),
                form.getPrice(),
                form.getImage().getOriginalFilename(),
                form.getImage().getContentType(),
                form.getImageBytes(),
                user.getCompany(),
                category
        );

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("product_created")});

        String next = form.getNextURL() == null ? ("products/" + product.getId()) : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/products/{id}/edit", method = RequestMethod.GET)
    public ModelAndView editProductForm(
            @PathVariable("id") final int id,
            @ModelAttribute("product_form") final EditProductForm form
    ) {
        final ModelAndView mav = new ModelAndView("products/edit");

        mav.addObject("product", productService.findById(id).orElseThrow(ProductNotFoundException::new));
        mav.addObject("categories", categoryService.getAll());

        return mav;
    }

    @RequestMapping(path = "/products/{id}/edit", method = RequestMethod.POST)
    public ModelAndView editProduct(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("product_form") final EditProductForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return editProductForm(id, form);
        }

        final Category category = categoryService.findById(form.getCategoryId()).orElseThrow(CategoryNotFoundException::new);
        productService.edit(id, form.getName(), form.getDescription(), form.getPrice(), category);

        if (!form.getDocument().isEmpty()) {
            productService.uploadImage(id, form.getDocument().getOriginalFilename(), form.getDocument().getContentType(), form.getDocumentBytes());
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("product_updated")});

        String next = form.getNextURL() == null ? "my_products" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/products/{id}/delete", method = RequestMethod.POST)
    public ModelAndView deleteProduct(@PathVariable("id") final int id) {
        productService.delete(id);
        return new ModelAndView("redirect:/my_products");
    }

    @RequestMapping(path = "/products/{id}/pools/create", method = RequestMethod.GET)
    public ModelAndView createPoolFromProductForm(
            @PathVariable("id") final int id,
            @ModelAttribute("pool_form") final PoolFromProductForm form
    ) {
        final ModelAndView mav = new ModelAndView("products/create_pool");

        mav.addObject("product", productService.findById(id).orElseThrow(ProductNotFoundException::new));
        mav.addObject("locations", locationService.getAll());

        return mav;
    }

    @RequestMapping(path = "/products/{id}/pools/create", method = RequestMethod.POST)
    public ModelAndView createPoolFromProduct(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("pool_form") final PoolFromProductForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return createPoolFromProductForm(id, form);
        }

        final Product product = productService.findById(id).orElseThrow(ProductNotFoundException::new);
        final Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);
        final Pool pool = poolService.create(form.getMinQuantity(), form.getDownPayment(), product, location);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_created")});

        final String next = form.getNextURL() == null ? ("pools/" + pool.getId()) : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/products/{id}/reviews/create", method = RequestMethod.POST)
    public ModelAndView createReviewForProduct(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("review_form") final ReviewForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return detailProduct(id, 0, form);
        }

        final User user = userService.getCurrentUser().orElseThrow(UserAlreadyExistException::new);
        reviewService.create(user, id, form.getDescription(), form.getRating());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("review_created")});
        return new ModelAndView("redirect:/products/" + id);
    }

}
