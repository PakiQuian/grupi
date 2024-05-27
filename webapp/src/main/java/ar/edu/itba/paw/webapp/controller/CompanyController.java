package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class CompanyController extends BaseController {

    private final CompanyService companyService;
    private final ProductService productService;
    private final PoolService poolService;

    @Autowired
    public CompanyController(
            final CompanyService companyService,
            final UserService userService,
            final ProductService productService,
            final PoolService poolService
    ) {
        super(userService);
        this.companyService = companyService;
        this.productService = productService;
        this.poolService = poolService;
    }

    @RequestMapping(path = "/companies/{id}", method = RequestMethod.GET)
    public ModelAndView detailCompany(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("companies/detail");

        final Company company = companyService.findById(id).orElseThrow(CompanyNotFoundException::new);

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", company.getId(), QueryCondition.EQUALS, false);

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
        mav.addObject("products", productService.filter(conditions, page, "p.id", false));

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