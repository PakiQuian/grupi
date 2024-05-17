package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.models.utils.QueryCondition;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;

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

    @RequestMapping("/companies/{id}")
    public ModelAndView detailCompany(
            @PathVariable("id") final int id,
            @RequestParam(name = "page", required = false, defaultValue = "0") final int page
    ) {
        final ModelAndView mav = new ModelAndView("companies/detail");

        final Company company = companyService.findById(id).orElseThrow(CompanyNotFoundException::new);

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", company.getId(), QueryCondition.EQUALS, false);

        mav.addObject("products", productService.filter(conditions, page));
        mav.addObject("company", company);

        return mav;
    }

    @RequestMapping("/my_products")
    public ModelAndView myProducts(@RequestParam(name = "page", required = false, defaultValue = "0") final int page) {
        final ModelAndView mav = new ModelAndView("companies/my_products");

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", getAuthUser().getCompanyId(), QueryCondition.EQUALS, false);

        mav.addObject("products", productService.filter(conditions, page));

        return mav;
    }

    @RequestMapping("/my_pools")
    public ModelAndView myPools(
            @RequestParam(name = "page", required = false, defaultValue = "0") final int pools
    ) {
        final ModelAndView mav = new ModelAndView("companies/my_pools");

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("company_id", getAuthUser().getCompanyId());

        // TODO:Revisar este codigo
        mav.addObject("STATUS_CANCELLED", Pool.Status.CANCELLED);
        mav.addObject("STATUS_WAITING", Pool.Status.WAITING);
        mav.addObject("STATUS_DELIVERING", Pool.Status.DELIVERING);
        mav.addObject("STATUS_FINISHED", Pool.Status.FINISHED);
        mav.addObject("STATUS_PAUSED", Pool.Status.PAUSED);

        mav.addObject("pools", poolService.filter(conditions, pools));

        return mav;
    }

}