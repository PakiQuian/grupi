package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.form.ReviewForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;

@Controller
public class ReviewController extends BaseController {

    private final ReviewService poolService;
    private final RequestService requestService;
    private final ProductService productService;
    private final CompanyService companyService;
    private final LocationService locationService;
    private final CategoryService categoryService;
    private final EmailService emailService;
    private final ReviewService reviewService;

    @Autowired
    public ReviewController(
            final ReviewService poolService,
            final UserService userService,
            final RequestService requestService,
            final ProductService productService,
            final CompanyService companyService,
            final LocationService locationService,
            final CategoryService categoryService,
            final EmailService emailService,
            final ReviewService reviewService
    ) {
        super(userService);
        this.poolService = poolService;
        this.requestService = requestService;
        this.productService = productService;
        this.companyService = companyService;
        this.locationService = locationService;
        this.categoryService = categoryService;
        this.emailService = emailService;
        this.reviewService = reviewService;
    }

//    @RequestMapping("/pools")
//    public ModelAndView listReviews(
//            @RequestParam(value = "search", required = false) final String search,
//            @RequestParam(value = "reviewed_company_id", required = false) final Integer reviewedCompanyId,
//            @RequestParam(value = "rating_min", required = false) final Double priceMin,
//            @RequestParam(value = "rating_max", required = false) final Double priceMax,
//            @RequestParam(value = "reviewed_product_id", required = false) final Integer reviewedProductId,
//            @RequestParam(value = "page", required = false, defaultValue = "0") final int page
//    ) {
//        final ModelAndView mav = new ModelAndView("reviews/list");
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("re.name", search, QueryCondition.ILIKE, false);
//        conditions.put("re.reviewed_company_id", reviewedCompanyId, QueryCondition.EQUALS, false);
//        conditions.put("re.price", priceMin, QueryCondition.GREATER_EQUALS, false);
//        conditions.put("re.price", priceMax, QueryCondition.LESS_EQUALS, false);
//        conditions.put("re.reviewed_product_id", reviewedProductId, QueryCondition.EQUALS, false);
//
//        mav.addObject("reviews", reviewService.filter(conditions, page < 0 ? 0 : page));
//        mav.addObject("companies", companyService.getAll());
//        mav.addObject("products", locationService.getAll());
//
//        return mav;
//    }

//
    @RequestMapping("/reviews/create")
    public ModelAndView createReview(@ModelAttribute("review_form") final ReviewForm form) {
        final ModelAndView mav = new ModelAndView("redirect:/"+
                ((form.getProductId() == 0) ?
                        String.format("companies/%d",form.getCompanyId()) :
                        String.format("products/%d",form.getProductId())));

//        QueryArguments conditions = new QueryArguments();
//        conditions.put("reviewer_id", getAuthUser().getId(), QueryCondition.EQUALS, false);
//
//        mav.addObject("products", productService.filter(conditions, -1));
//        mav.addObject("companies", companyService.getAll());

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/reviews/create")
    public ModelAndView createReview(
            @Valid @ModelAttribute("review_form") final ReviewForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
                // Log each error
            errors.getAllErrors().forEach(error -> System.out.println("Validation error: {}"+ error.getDefaultMessage()));
            System.out.println(form.getDescription());
            System.out.println(form.getCompanyId());
            System.out.println(form.getRating());
            return createReview(form);
        }

        boolean isReviewCompany = form.getCompanyId() > 0 ? true : false;

        final Product product = isReviewCompany ? null : productService.findById(form.getProductId()).orElseThrow(ProductNotFoundException::new);
        final Company company = isReviewCompany ? companyService.findById(form.getCompanyId()).orElseThrow(CompanyNotFoundException::new): null ;
        System.out.println(isReviewCompany);
        reviewService.create(getAuthUser(),company,product,form.getDescription(), form.getRating());
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("review_created")});

        final ModelAndView mav = new ModelAndView("redirect:/"+
                (isReviewCompany ?
                        String.format("companies/%d",form.getCompanyId()) :
                        String.format("products/%d",form.getProductId())));
        return mav;
    }

//    @RequestMapping("/pools/{id}/edit")
//    public ModelAndView editReview(
//            @PathVariable("id") final int id,
//            @ModelAttribute("pool_form") final EditReviewForm form
//    ) {
//        final ModelAndView mav = new ModelAndView("pools/edit");
//
//        Review pool = poolService.findById(id).orElseThrow(ReviewNotFoundException::new);
//
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("pool_id", id, QueryCondition.EQUALS, false);
//
//        mav.addObject("requests", requestService.filter(conditions));
//        mav.addObject("pool", pool);
//
//        return mav;
//    }
//
//    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/edit")
//    public ModelAndView editReview(
//            @PathVariable("id") final int id,
//            @Valid @ModelAttribute("pool_form") final EditReviewForm form,
//            final BindingResult errors,
//            RedirectAttributes redirectAttributes
//    ) {
//        Review pool = poolService.findById(id).orElseThrow(ReviewNotFoundException::new);
//
//        if (errors.hasErrors()) {
//            return editReview(id, form);
//        }
//        if (pool.getProductsRequestedCount() > form.getMinQuantity()) {
//            errors.rejectValue("minQuantity", "minQuantityExceeded");
//            return editReview(id, form);
//        }
//
//        poolService.edit(id, form.getMinQuantity());
//        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_updated")});
//
//        final String next = form.getNextURL() == null ? "my_pools" : form.getNextURL();
//        return new ModelAndView("redirect:/" + next);
//    }

}
