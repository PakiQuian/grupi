package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class CompanyController extends BaseController {

    private final CompanyService companyService;
    private final ProductService productService;

    @Autowired
    public CompanyController(
            final CompanyService companyService,
            final UserService userService,
            final ProductService productService
    ) {
        super(userService);
        this.companyService = companyService;
        this.productService = productService;
    }

    @RequestMapping(path = "/companies/{id}", method = RequestMethod.GET)
    public ModelAndView detailCompany(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("companies/detail");
        final Company company = companyService.findById(id).orElseThrow(CompanyNotFoundException::new);

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", company.getId(), QueryCondition.EQUALS, false);

        mav.addObject("products", productService.filter(conditions, 0, "rating", true));
        mav.addObject("company", company);

        return mav;
    }

}