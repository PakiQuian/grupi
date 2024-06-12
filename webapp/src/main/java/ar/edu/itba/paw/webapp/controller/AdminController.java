package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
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
    public ModelAndView listUsers() {
        final ModelAndView mav = new ModelAndView("admin/users");
        mav.addObject("users", userService.getAll());
        return mav;
    }

    @RequestMapping(path = "/admin/companies", method = RequestMethod.GET)
    public ModelAndView listCompanies() {
        final ModelAndView mav = new ModelAndView("admin/companies");
        mav.addObject("companies", companyService.getAll());
        return mav;
    }

}