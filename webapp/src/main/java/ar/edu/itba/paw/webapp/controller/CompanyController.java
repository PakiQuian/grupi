package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CompanyService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.webapp.config.EmailConfig;

@Controller
public class CompanyController {
    @Autowired
    private CompanyService cm;
    @Autowired
    private EmailService emailService;
    @RequestMapping("/company")
    public ModelAndView createForm() {
        return new ModelAndView("companies/create_form");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/companies/create")
    public ModelAndView create(@RequestParam(value = "name", required = true) final String name) {
        final Company c = cm.create(name);
        emailService.sendHtmlMessage("groupbysharing@gmail.com", "New Company Created", "<h1> Hello world </h1>");
        return new ModelAndView("redirect:/companies/" + c.getId());
    }


    @RequestMapping("/companies/{id}")
    public ModelAndView companyDetail(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("companies/detail");
        mav.addObject("company", cm.findById(id).orElseThrow(CompanyNotFoundException::new));
        return mav;
    }

}
