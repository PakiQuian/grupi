package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Message;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.form.CompanyRegisterForm;
import ar.edu.itba.paw.webapp.form.UserRegisterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
public class IndexController extends BaseController {

    private final CompanyService companyService;
    private final PoolService poolService;
    private final RequestService requestService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final LocationService locationService;
    private final EmailService emailService;
    private final ImageService imageService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public IndexController(
            final CompanyService companyService,
            final PoolService poolService,
            final RequestService requestService,
            final UserService userService,
            final ProductService productService,
            final CategoryService categoryService,
            final LocationService locationService,
            final EmailService emailService,
            final ImageService imageService,
            final AuthenticationManager authenticationManager
    ) {
        super(userService);
        this.companyService = companyService;
        this.poolService = poolService;
        this.requestService = requestService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.locationService = locationService;
        this.emailService = emailService;
        this.imageService = imageService;
        this.authenticationManager = authenticationManager;
    }

    @RequestMapping("/")
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("index/home");

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("p.finished", false);
        conditions.put("p.canceled", false);

        mav.addObject("pools", poolService.filter(conditions, 0));
        mav.addObject("categories", categoryService.getAll());
        return mav;
    }

    @RequestMapping("/login")
    public ModelAndView login() {
        return new ModelAndView("index/login");
    }

    @RequestMapping("/register")
    public ModelAndView register() {
        return new ModelAndView("index/register");
    }

    @RequestMapping("/register/user")
    public ModelAndView registerUser(@ModelAttribute("register_form") final UserRegisterForm form) {
        ModelAndView mav = new ModelAndView("index/register_user");
        mav.addObject("locations", locationService.getAll());
        return mav;
    }

    @RequestMapping(path = "/register/user", method = RequestMethod.POST)
    public ModelAndView registerUser(
            @Valid @ModelAttribute("register_form") final UserRegisterForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        if (errors.hasErrors()) {
            return registerUser(form);
        }
        if (!form.getPassword().equals(form.getPasswordConfirmation())) {
            errors.rejectValue("passwordConfirmation", "passwordsDoNotMatch");
            return registerUser(form);
        }

        if (userService.findByEmail(form.getEmail()) != null) {
            errors.rejectValue("email", "EmailExists");
            return registerUser(form);
        }


        userService.create(
                form.getEmail(),
                form.getPassword(),
                form.getFirstName(),
                form.getLastName(),
                null,
                form.getLocationId()
        );

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(form.getEmail(), form.getPassword());
        Authentication authentication = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        final Locale locale = req.getLocale();
        emailService.sendWelcomeEmailAsync(form.getEmail(), locale, getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("successfully_register")});
        return new ModelAndView("redirect:/");
    }

    @RequestMapping("/register/company")
    public ModelAndView registerCompany(@ModelAttribute("register_form") final CompanyRegisterForm form) {
        ModelAndView mav = new ModelAndView("index/register_company");
        mav.addObject("locations", locationService.getAll());
        return mav;
    }

    @RequestMapping(path = "/register/company", method = RequestMethod.POST)
    public ModelAndView registerCompany(
            @Valid @ModelAttribute("register_form") final CompanyRegisterForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) throws IOException {
        if (errors.hasErrors()) {
            return registerCompany(form);
        }

        if (!form.getPassword().equals(form.getPasswordConfirmation())) {
            errors.rejectValue("passwordConfirmation", "passwordsDoNotMatch");
            return registerCompany(form);
        }

        final Image companyImage = imageService.create(form.getCompanyImage().getBytes());
        final Company company = companyService.create(
                form.getCompanyName(),
                form.getCompanyAddress(),
                form.getCompanyEmail(),
                form.getCompanyPhone(),
                companyImage.getId()
        );

        userService.create(
                form.getEmail(),
                form.getPassword(),
                form.getFirstName(),
                form.getLastName(),
                company.getId(),
                form.getLocationId()
        );

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(form.getEmail(), form.getPassword());
        Authentication authentication = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        final Locale locale = req.getLocale();
        final Map<String, Object> params = new HashMap<>();
        params.put("name", form.getCompanyName());
        params.put("email", form.getCompanyEmail());
        params.put("phone", form.getCompanyPhone());
        params.put("address", form.getCompanyAddress());

        emailService.sendCompanyEmail(locale, params);
        emailService.sendWelcomeEmailAsync(form.getEmail(), locale, getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("company_created")});
        return new ModelAndView("redirect:/");
    }

    @RequestMapping("/profile")
    public ModelAndView profile(
            @RequestParam(name = "products_page", required = false, defaultValue = "0") final int productsPage,
            @RequestParam(name = "pools_age", required = false, defaultValue = "0") final int poolsPage
    ) {
        final ModelAndView mav = new ModelAndView("index/profile");

        final User user = getAuthUser();

        if (user.getCompanyId() != null) {
            HashMap<String, Object> conditions = new HashMap<>();
            conditions.put("company_id", user.getCompanyId());
            mav.addObject("products", productService.filter(conditions, productsPage));
            conditions.put("p.active", true);

            mav.addObject("pools", poolService.filter(conditions, poolsPage));
            conditions.put("p.active", false);
            conditions.put("p.canceled", false);
            mav.addObject("finishedPools", poolService.filter(conditions, poolsPage));
            conditions.put("p.canceled", true);
            mav.addObject("canceledPools", poolService.filter(conditions, poolsPage));


            return mav;
        }

        final HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("user_id", user.getId());

        mav.addObject("requests", requestService.filter(conditions));
        mav.addObject("locations", locationService.getAll());

        return mav;
    }

    // TODO: pasar a form
    @RequestMapping(method = RequestMethod.POST, value = "/profile/edit")
    public ModelAndView editProfile(
            @RequestParam("first_name") final String firstName,
            @RequestParam("last_name") final String lastName,
            @RequestParam("preferred_location") final Integer locationId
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
