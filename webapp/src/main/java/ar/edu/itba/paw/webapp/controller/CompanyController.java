package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Message;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import ar.edu.itba.paw.webapp.form.CompanyForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
public class CompanyController extends BaseController {

    private final CompanyService companyService;
    private final EmailService emailService;
    private final ProductService productService;
    private final PoolService poolService;

    @Autowired
    public CompanyController(
            final CompanyService companyService,
            final UserService userService,
            final EmailService emailService,
            final ProductService productService,
            final PoolService poolService
    ) {
        super(userService);
        this.companyService = companyService;
        this.emailService = emailService;
        this.productService = productService;
        this.poolService = poolService;
    }

    @RequestMapping("/companies/{id}")
    public ModelAndView detailCompany(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("companies/detail");
        final Company company = companyService.findById(id).orElseThrow(CompanyNotFoundException::new);

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("company_id", company.getId());

        mav.addObject("products", productService.filter(conditions));
        mav.addObject("company", company);
        mav.addObject("pools", poolService.getPoolsFromCompany(company.getId()));

        return mav;
    }

    @RequestMapping("/companies/create")
    public ModelAndView createCompany(@ModelAttribute("company_form") final CompanyForm form) {
        return new ModelAndView("companies/create");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/companies/create")
    public ModelAndView createCompany(
            @Valid @ModelAttribute("company_form") final CompanyForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return createCompany(form);
        }
        final Company company = companyService.create(
                form.getName(),
                form.getAddress(),
                form.getEmail(),
                form.getPhone()
        );

        User user = getAuthUser();
        userService.edit(user.getId(), user.getFirstName(), user.getLastName(), company.getId(), user.getLocationId());

        Map<String, Object> params = new HashMap<>();
        params.put("name", form.getName());
        params.put("email", form.getEmail());
        params.put("phone", form.getPhone());
        params.put("address", form.getAddress());
        Locale locale = new Locale("es");

        emailService.sendCompanyEmail(locale, params);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("company_created")});
        return new ModelAndView("redirect:/companies/" + company.getId());
    }

}