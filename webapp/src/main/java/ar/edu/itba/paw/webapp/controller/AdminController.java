package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.CompanyService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.webapp.auth.AuthUser;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final UserService userService;
    private final CompanyService companyService;
    private final SessionRegistry sessionRegistry;

    @Autowired
    public AdminController(
            final UserService userService,
            final CompanyService companyService,
            final SessionRegistry sessionRegistry
    ) {
        this.userService = userService;
        this.companyService = companyService;
        this.sessionRegistry = sessionRegistry;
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
    public ModelAndView listCompanies(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "validated", required = false) final Boolean validated,
            @RequestParam(value = "page", required = false, defaultValue = "0") final Integer page
    ) {
        final ModelAndView mav = new ModelAndView("admin/companies");

        final QueryArguments conditions = new QueryArguments();
        conditions.put("validated", validated, QueryCondition.EQUALS, false);
        conditions.put("name", search, QueryCondition.ILIKE, true);
        conditions.put("email", search, QueryCondition.ILIKE, false);

        mav.addObject("companies", companyService.filter(conditions, page));
        return mav;
    }

    @RequestMapping(path = "/admin/companies/{id}/validate", method = RequestMethod.POST)
    public ModelAndView validateCompany(
            @PathVariable("id") final int id,
            RedirectAttributes redirectAttributes
    ) {
        final Company company = companyService.findById(id).orElseThrow(CompanyNotFoundException::new);
        companyService.validate(company.getId());

        sessionRegistry.getAllPrincipals().stream()
                .filter(principal -> ((AuthUser) principal).getUserId() == company.getOwner().getId())
                .forEach(principal -> sessionRegistry.getAllSessions(principal, false)
                        .forEach(SessionInformation::expireNow));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("message.company_validated")});
        return new ModelAndView("redirect:/admin/companies");
    }

    @RequestMapping(path = "/admin/users/{id}/block", method = RequestMethod.POST)
    public ModelAndView blockUser(
            @PathVariable("id") final int id,
            RedirectAttributes redirectAttributes
    ) {
        userService.blockUser(id);

        sessionRegistry.getAllPrincipals().stream()
                .filter(principal -> ((AuthUser) principal).getUserId() == id)
                .forEach(principal -> sessionRegistry.getAllSessions(principal, false)
                        .forEach(SessionInformation::expireNow));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("message.user_blocked")});
        return new ModelAndView("redirect:/admin/users");
    }
}