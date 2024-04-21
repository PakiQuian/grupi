package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CompanyService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Message;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Controller
public class CompanyController {

    @Autowired
    private CompanyService cm;

    @Autowired
    private EmailService emailService;

    @RequestMapping("/companies/{id}")
    public ModelAndView detailCompany(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("companies/detail");
        mav.addObject("company", cm.findById(id).orElseThrow(CompanyNotFoundException::new));
        return mav;
    }

    @RequestMapping("/companies/create")
    public ModelAndView createCompany() {
        return new ModelAndView("companies/create");
    }

    @Async
    public CompletableFuture<Void> sendCompanyEmail(final Locale locale, final Map<String, Object> params) {
        try {
            emailService.sendCompanyEmail(locale, params);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return CompletableFuture.completedFuture(null);
    }

    @RequestMapping(method = RequestMethod.POST, path = "/companies/create")
    public ModelAndView createCompany(
            @RequestParam(value = "name") final String name,
            @RequestParam(value = "address") final String address,
            @RequestParam(value = "email") final String email,
            @RequestParam(value = "phone") final String phone,
            RedirectAttributes redirectAttributes
    ) {
        final Company c = cm.create(name, address, email, phone);
        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("email", email);
        params.put("phone", phone);
        params.put("address", address);
        Locale locale = new Locale("es");
        CompletableFuture.supplyAsync(() -> sendCompanyEmail(locale, params));
        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La empresa se creó correctamente")}
        );

        return new ModelAndView("redirect:/companies/" + c.getId());
    }

}