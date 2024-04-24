package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.CategoryNotFoundException;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.form.ProductForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private RequestService requestService;

    @Autowired
    private PoolService poolService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private CategoryService categoryService;

    @RequestMapping("/products")
    public ModelAndView listProducts(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "category_id", required = false) final Integer categoryId,
            @RequestParam(value = "company_id", required = false) final Integer companyId
    ) {
        final ModelAndView mav = new ModelAndView("products/list");

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("p.name", search);
        conditions.put("category_id", categoryId);
        conditions.put("company_id", companyId);

        mav.addObject("products", productService.findProducts(conditions));
        mav.addObject("companies", companyService.getAll());
        mav.addObject("categories", categoryService.getAll());

        return mav;
    }

    @RequestMapping("/products/{id}")
    public ModelAndView detailProduct(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("products/detail");
        mav.addObject("product", productService.findById(id).orElseThrow(ProductNotFoundException::new));

        List<Pool> pools = poolService.getPools(id);
        Map<Integer, Long> requestsCounts = new HashMap<>();

        if (pools != null) {
            pools.forEach(pool -> {
                List<Request> requests = requestService.getRequests(pool.getId());

                if (requests != null) {
                    pool.setRequests(requests);
                    requestsCounts.put(pool.getId(), requests.stream().mapToLong(Request::getQuantity).sum());
                }
            });
        }

        mav.addObject("pools", pools);
        mav.addObject("requestsCounts", requestsCounts);

        return mav;
    }

    @RequestMapping("/products/create")
    public ModelAndView createProduct(@ModelAttribute("product_form") final ProductForm form) {
        final ModelAndView mav = new ModelAndView("products/create");
        mav.addObject("companies", companyService.getAll());
        mav.addObject("categories", categoryService.getAll());
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/products/create")
    public ModelAndView createProduct(
            @Valid @ModelAttribute("product_form") final ProductForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        if (errors.hasErrors()) {
            return createProduct(form);
        }

        final Company company = companyService.findById(form.getCompanyId()).orElseThrow(CompanyNotFoundException::new);
        final Image productImage = imageService.create(form.getImage().getBytes());
        final Category category = categoryService.findById(form.getCategoryId()).orElseThrow(CategoryNotFoundException::new);

        final Product product = productService.create(
                form.getName(),
                form.getDescription(),
                form.getPrice(),
                company.getId(),
                productImage.getId(),
                category.getId()
        );

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("El producto se creó correctamente")}
        );

        return new ModelAndView("redirect:/products/" + product.getId());
    }

    @RequestMapping("/products/{id}/edit")
    public ModelAndView editProduct(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("products/edit");
        mav.addObject("product", productService.findById(id).orElseThrow(ProductNotFoundException::new));
        mav.addObject("categories", categoryService.getAll());
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/products/{id}/edit")
    public ModelAndView editProduct(
            @PathVariable("id") final int id,
            @RequestParam("name") final String name,
            @RequestParam("description") final String description,
            @RequestParam("price") final double price,
            @RequestParam("category_id") final int categoryId,
            @RequestParam("image") final MultipartFile image,
            RedirectAttributes redirectAttributes
    ) throws IOException {
//        final Image productImage = (image.isEmpty())? imageService.findById(productService.findById(id).get().getImageId()).get(): imageService.create(image.getBytes());
//
//        HashMap<String,Object> conditions = new HashMap<>();
//
//        conditions.put("name", name);
//        conditions.put("description", description);
//        conditions.put("price", price);
//        conditions.put("image_id", productImage.getId());

        int imageId = productService.findById(id).orElseThrow(ProductNotFoundException::new).getImageId();
        if (!image.isEmpty()) {
            imageId = imageService.create(image.getBytes()).getId();
        }
        final Category category = categoryService.findById(categoryId).orElseThrow(CategoryNotFoundException::new);
        productService.edit(id, name, description, price, category.getId(), imageId);

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("El producto se editó correctamente")}
        );

        return new ModelAndView("redirect:/products/" + id);
    }

    // TODO: edit pool
//    @RequestMapping(method = RequestMethod.POST, path = "/products/{id}/pools/create")
//    public ModelAndView createPoolForProduct(
//            @PathVariable("id") final long productId,
//            @RequestParam("min_quantity") final long minQuantity,
//            RedirectAttributes redirectAttributes
//    ) {
//        productService.findById(productId).orElseThrow(ProductNotFoundException::new);
//        poolService.create(minQuantity, productId);
//
//        redirectAttributes.addFlashAttribute(
//                "messages",
//                new Message[]{Message.success("La pool se creó correctamente")}
//        );
//
//        return new ModelAndView("redirect:/products/" + productId);
//    }
//    @RequestMapping(method = RequestMethod.POST, path = "/products/{productId}/pools/{poolId}/edit")
//    public ModelAndView editPoolForProduct(
//            @PathVariable("productId") final long productId,
//            @PathVariable("poolId") final long poolId,
//            @RequestParam("min_quantity") final long minQuantity,
//            RedirectAttributes redirectAttributes
//    ) {
//        productService.findById(productId).orElseThrow(ProductNotFoundException::new);
//        HashMap<String,Object> conditions = new HashMap<>();
//        QueryHelper.put(conditions,"product_id",productId);
//        QueryHelper.put(conditions,"min_quantity",minQuantity);
//
//        poolService.edit(conditions,poolId);
//
//        redirectAttributes.addFlashAttribute(
//                "messages",
//                new Message[]{Message.success("La pool se editó correctamente")}
//        );
//
//        return new ModelAndView("redirect:/products/" + productId);
//    }


}