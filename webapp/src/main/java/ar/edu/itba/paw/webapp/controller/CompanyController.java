package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.Company;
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
    }

    @RequestMapping("/companies/{id}")
    public ModelAndView detailCompany(
            @PathVariable("id") final int id,
            @RequestParam(name = "productsPage", required = false, defaultValue = "0") final int products
    ) {
        final ModelAndView mav = new ModelAndView("companies/detail");

        final Company company = companyService.findById(id).orElseThrow(CompanyNotFoundException::new);

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("company_id", company.getId());

        mav.addObject("products", productService.filter(conditions, products));
        mav.addObject("company", company);

        return mav;
    }

    @RequestMapping("/my_products")
    public ModelAndView myProducts(
            @RequestParam(name = "page", required = false, defaultValue = "0") final int products
    ) {
        final ModelAndView mav = new ModelAndView("companies/my_products");

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("company_id", getAuthUser().getCompanyId());

        mav.addObject("products", productService.filter(conditions, products));

        return mav;
    }

}