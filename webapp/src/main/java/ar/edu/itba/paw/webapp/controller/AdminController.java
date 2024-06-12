package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class AdminController {

    private final UserService userService;
    private final CompanyService companyService;

    @Autowired
    public AdminController(
            final UserService userService,
            final CompanyService companyService
    ) {
        this.userService = userService;
        this.companyService = companyService;
    }

    @RequestMapping(path = "/admin/users", method = RequestMethod.GET)
    public ModelAndView listUsers(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "validated", required = false) final Boolean validated,
            @RequestParam(value = "page", required = false, defaultValue = "0") final Integer page
    ) {
        final ModelAndView mav = new ModelAndView("admin/users");

        final QueryArguments conditions = new QueryArguments();
        conditions.put("validated", validated, QueryCondition.EQUALS, false);
        conditions.put("full_name", search, QueryCondition.ILIKE, true);
        conditions.put("email", search, QueryCondition.ILIKE, false);

        mav.addObject("users", userService.filter(conditions, page));

        return mav;
    }

    @RequestMapping(path = "/admin/companies", method = RequestMethod.GET)
    public ModelAndView listCompanies() {
        final ModelAndView mav = new ModelAndView("admin/companies");
        mav.addObject("companies", companyService.getAll());
        return mav;
    }

}