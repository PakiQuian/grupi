package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.form.RegisterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class IndexController extends BaseController {

    private final PoolService poolService;
    private final RequestService requestService;
    private final EmailService emailService;
    private final ProductService productService;

    @Autowired
    public IndexController(
            final PoolService poolService,
            final RequestService requestService,
            final UserService userService,
            final EmailService emailService,
            final ProductService productService
    ) {
        super(userService);
        this.poolService = poolService;
        this.requestService = requestService;
        this.emailService = emailService;
        this.productService = productService;
    }

    // TODO: revisar! esto no debería ser así ni estar acá (de aca a constructBaseUrl)
    @Autowired
    private ServletContext servletContext;

    @Autowired
    private HttpServletRequest servletRequest;

    private String constructBaseUrl() {
        StringBuffer url = servletRequest.getRequestURL();
        String uri = servletRequest.getRequestURI();
        String host = url.substring(0, url.indexOf(uri));
        String base = servletContext.getContextPath();
        return host + base;
    }

    @RequestMapping("/")
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("index/home");
        List<Pool> pools = poolService.getPools();
        mav.addObject("pools", pools);
        return mav;
    }

    @RequestMapping("/login")
    public ModelAndView login() {
        return new ModelAndView("index/login");
    }

    @RequestMapping("/register")
    public ModelAndView register(@ModelAttribute("register_form") final RegisterForm form) {
        return new ModelAndView("index/register");
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView register(
            @Valid @ModelAttribute("register_form") final RegisterForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {

        if (errors.hasErrors()) {
            return register(form);
        }
        if (!form.getPassword().equals(form.getPasswordConfirmation())) {
            errors.rejectValue("passwordConfirmation", "passwordsDoNotMatch");
            return register(form);
        }

        userService.create(
                form.getEmail(),
                form.getPassword(),
                "",
                "",
                null,
                null
        );

        Locale locale = new Locale("es");
        emailService.sendWelcomeEmailAsync(form.getEmail(), locale, constructBaseUrl());
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("Registro exitoso!")});
        return new ModelAndView("redirect:/login");
    }

    @RequestMapping("/profile")
    public ModelAndView profile() {
        ModelAndView mav = new ModelAndView("index/profile");
        if (getAuthUser().getCompanyId() != null) {
            List<Pool> pools = poolService.getPoolsFromCompany(getAuthUser().getCompanyId());
            List<Product> products = productService.getProductsByCompany(getAuthUser().getCompanyId());
            mav.addObject("pools", pools);
            mav.addObject("products", products);
            return mav;

        }

        // TODO: revisar esta cosa
        List<Request> requests = requestService.getRequestsByUser(getAuthUser().getId());
        if (requests == null) {
            return mav;
        }
        mav.addObject("requests", requests);
        return mav;
    }

    @RequestMapping("/change_password")
    public ModelAndView changePassword() {
        return new ModelAndView("index/change_password");
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_password")
    public ModelAndView changePassword(
            @RequestParam("old_password") final String oldPassword,
            @RequestParam("new_password") final String newPassword,
            RedirectAttributes redirectAttributes
    ) {
        final User user = getAuthUser();
        if (!userService.changePassword(user.getId(), oldPassword, newPassword)) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("Contraseña incorrecta")});
            return new ModelAndView("redirect:/change_password");
        }
        return new ModelAndView("redirect:/profile");
    }

    // TODO: arreglar 404
//    @RequestMapping(value = "/{otherPath:[a-zA-Z0-9]+}", method = RequestMethod.GET)
//    public ModelAndView showError() throws PageNotFoundException {
//        throw new PageNotFoundException();
//    }

}
