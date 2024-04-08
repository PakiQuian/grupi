package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CompanyService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
public class CompanyController {

    @Autowired
    private CompanyService cm;

    @Autowired
    private EmailService emailService;

    @RequestMapping("/companies/create")
    public ModelAndView createCompany() {
        return new ModelAndView("companies/create");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/companies/create")
    public ModelAndView createCompany(@RequestParam(value = "name") final String name,
                                      @RequestParam(value = "email") final String email,
                                      RedirectAttributes redirectAttributes) {
//                               @RequestParam(value = "contactName", required = true) final String contactName,
//                               @RequestParam(value = "phoneNumber", required = true) final String phoneNumber,
//                               @RequestParam(value = "bestProduct", required = true) final String bestProduct,
//                               @RequestParam(value = "minPurchase", required = true) final int minPurchase,
//                               @RequestParam(value = "price", required = true) final double price) {
        final Company c = cm.create(name);

        Map<String, Object> params = new HashMap<>();


        params.put("name", name);
//        params.put("contactName", contactName);
        params.put("email", email);
//        params.put("phoneNumber", phoneNumber);
//        params.put("bestProduct", bestProduct);
//        params.put("minPurchase", minPurchase);
//        params.put("price", price);

        Locale locale = new Locale("es");
        emailService.sendCompanyEmail(locale, params);

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{
                        new Message("success", "Company created successfully")
                }
        );

        return new ModelAndView("redirect:/companies/" + c.getId());
    }

}