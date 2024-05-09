package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.form.RegisterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

@Controller
public class IndexController extends BaseController {

    private final PoolService poolService;
    private final RequestService requestService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final LocationService locationService;
    private final EmailService emailService;

    @Autowired
    public IndexController(
            final PoolService poolService,
            final RequestService requestService,
            final UserService userService,
            final ProductService productService,
            final CategoryService categoryService,
            final LocationService locationService,
            final EmailService emailService
    ) {
        super(userService);
        this.poolService = poolService;
        this.requestService = requestService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.locationService = locationService;
        this.emailService = emailService;
    }

    @RequestMapping("/")
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("index/home");
        List<Pool> pools = poolService.getPools();
        List<Category> categories = categoryService.getAll();
        mav.addObject("pools", pools);
        mav.addObject("categories", categories);
        return mav;
    }

    @RequestMapping("/login")
    public ModelAndView login() {
        return new ModelAndView("index/login");
    }

    @RequestMapping("/register")
    public ModelAndView register(@ModelAttribute("register_form") final RegisterForm form) {
        ModelAndView mav = new ModelAndView("index/register");
        mav.addObject("locations", locationService.getAll());
        return mav;
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView register(
            @Valid @ModelAttribute("register_form") final RegisterForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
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
                form.getFirstName(),
                form.getLastName(),
                null,
                form.getLocationId()
        );

        Locale locale = new Locale("es");
        emailService.sendWelcomeEmailAsync(form.getEmail(), locale, getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("successfully_register")});
        return new ModelAndView("redirect:/login");
    }

    @RequestMapping("/profile")
    public ModelAndView profile() {
        ModelAndView mav = new ModelAndView("index/profile");
        if (getAuthUser().getCompanyId() != null) {
            List<Pool> pools = poolService.getPoolsFromCompany(getAuthUser().getCompanyId());

            HashMap<String, Object> conditions = new HashMap<>();
            conditions.put("company_id", getAuthUser().getCompanyId());

            mav.addObject("pools", pools);
            mav.addObject("products", productService.filter(conditions));

            return mav;

        }

        // TODO: revisar esta cosa
        List<Request> requests = requestService.getRequestsByUser(getAuthUser().getId());
        List<Location> locations = locationService.getAll();

        mav.addObject("locations", locations);
        mav.addObject("requests", requests);

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, value = "/profile/edit")
    public ModelAndView editProfile(
            @RequestParam("first_name") final String firstName,
            @RequestParam("last_name") final String lastName,
            @RequestParam("prefered_location") final Integer locationId
    ) {
        User user = getAuthUser();
        userService.edit(user.getId(), firstName, lastName, user.getCompanyId(), locationId);
        return new ModelAndView("redirect:/profile");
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
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("wrong_password")});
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
