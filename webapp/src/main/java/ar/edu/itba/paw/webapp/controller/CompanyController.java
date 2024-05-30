package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Review;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import ar.edu.itba.paw.webapp.form.PoolFromProductForm;
import ar.edu.itba.paw.webapp.form.ReviewForm;
import ar.edu.itba.paw.webapp.form.ReviewForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.management.Query;

@Controller
public class CompanyController extends BaseController {

    private final CompanyService companyService;
    private final ProductService productService;
    private final ReviewService reviewService;
    private final PoolService poolService;

    @Autowired
    public CompanyController(
            final CompanyService companyService,
            final UserService userService,
            final ProductService productService,
            final PoolService poolService,
            final ReviewService reviewService
            ) {
        super(userService);
        this.companyService = companyService;
        this.productService = productService;
        this.poolService = poolService;
        this.reviewService = reviewService;
    }

    @RequestMapping(path = "/companies/{id}", method = RequestMethod.GET)
    public ModelAndView detailCompany(@PathVariable("id") final int id,
                                      @ModelAttribute("review_form") final ReviewForm form) {
        final ModelAndView mav = new ModelAndView("companies/detail");


        final Company company = companyService.findById(id).orElseThrow(CompanyNotFoundException::new);

        form.setCompanyId(id);
        form.setProductId(0);

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", company.getId(), QueryCondition.EQUALS, false);

        QueryArguments reviewConditions = new QueryArguments();

        reviewConditions.put("company_id", company.getId(), QueryCondition.EQUALS, false);
        mav.addObject("reviews", reviewService.filter(reviewConditions,0));

        mav.addObject("products", productService.filter(conditions, 0, null, false));
        mav.addObject("company", company);

        return mav;
    }

    @RequestMapping(path = "/my_products", method = RequestMethod.GET)
    public ModelAndView myProducts(@RequestParam(name = "page", required = false, defaultValue = "0") final int page) {
        final ModelAndView mav = new ModelAndView("companies/my_products");

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", getAuthUser().getCompany().getId(), QueryCondition.EQUALS, false);
        conditions.put("active", true, QueryCondition.EQUALS, false);

        // TODO: order by y filters
        mav.addObject("products", productService.filter(conditions, page, "id", false));

        return mav;
    }

    @RequestMapping(path = "/my_pools", method = RequestMethod.GET)
    public ModelAndView myPools(@RequestParam(name = "page", required = false, defaultValue = "0") final int page) {
        final ModelAndView mav = new ModelAndView("companies/my_pools");

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", getAuthUser().getCompany().getId(), QueryCondition.EQUALS, false);

        // TODO:Revisar este codigo
        mav.addObject("STATUS_CANCELLED", Pool.Status.CANCELLED);
        mav.addObject("STATUS_WAITING", Pool.Status.WAITING);
        mav.addObject("STATUS_DELIVERING", Pool.Status.DELIVERING);
        mav.addObject("STATUS_FINISHED", Pool.Status.FINISHED);
        mav.addObject("STATUS_PAUSED", Pool.Status.PAUSED);

        mav.addObject("pools", poolService.filter(conditions, page));

        return mav;
    }

}