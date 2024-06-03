package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.LocationNotFoundException;
import ar.edu.itba.paw.webapp.form.ChangePasswordForm;
import ar.edu.itba.paw.webapp.form.CompanyRegisterForm;
import ar.edu.itba.paw.webapp.form.UserEditForm;
import ar.edu.itba.paw.webapp.form.UserRegisterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
public class IndexController extends BaseController {

    private final CompanyService companyService;
    private final PoolService poolService;
    private final CategoryService categoryService;
    private final LocationService locationService;
    private final EmailService emailService;
    private final DocumentService documentService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public IndexController(
            final CompanyService companyService,
            final PoolService poolService,
            final UserService userService,
            final CategoryService categoryService,
            final LocationService locationService,
            final EmailService emailService,
            final DocumentService documentService,
            final AuthenticationManager authenticationManager
    ) {
        super(userService);
        this.companyService = companyService;
        this.poolService = poolService;
        this.categoryService = categoryService;
        this.locationService = locationService;
        this.emailService = emailService;
        this.documentService = documentService;
        this.authenticationManager = authenticationManager;
    }

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("index/home");

        QueryArguments conditions = new QueryArguments();
        conditions.put("p.status", Pool.Status.WAITING.ordinal(), QueryCondition.EQUALS, false);

        mav.addObject("pools", poolService.filter(conditions, 0, "product.rating", true));
        mav.addObject("categories", categoryService.getAll());

        return mav;
    }

    @RequestMapping(path = "/login", method = RequestMethod.GET)
    public ModelAndView login() {
        return new ModelAndView("index/login");
    }

    @RequestMapping(path = "/register", method = RequestMethod.GET)
    public ModelAndView register() {
        return new ModelAndView("index/register");
    }

    @RequestMapping(path = "/register/user", method = RequestMethod.GET)
    public ModelAndView registerUserForm(@ModelAttribute("register_form") final UserRegisterForm form) {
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
            return registerUserForm(form);
        }
        if (!form.getPassword().equals(form.getPasswordConfirmation())) {
            errors.rejectValue("passwordConfirmation", "passwordsDoNotMatch");
            return registerUserForm(form);
        }

        final Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);

        userService.create(
                form.getEmail(),
                form.getPassword(),
                form.getFirstName(),
                form.getLastName(),
                location
        );

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(form.getEmail(), form.getPassword());
        Authentication authentication = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        final Locale locale = req.getLocale();
        emailService.sendWelcomeEmailAsync(form.getEmail(), locale, getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("successfully_register")});
        return new ModelAndView("redirect:/");
    }

    @RequestMapping(path = "/register/company", method = RequestMethod.GET)
    public ModelAndView registerCompanyForm(@ModelAttribute("register_form") final CompanyRegisterForm form) {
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
    ) {
        if (errors.hasErrors()) {
            return registerCompanyForm(form);
        }
        if (!form.getPassword().equals(form.getPasswordConfirmation())) {
            errors.rejectValue("passwordConfirmation", "passwordsDoNotMatch");
            return registerCompanyForm(form);
        }

        final Document companyDocument = documentService.create(form.getCompanyImage().getOriginalFilename(), form.getCompanyImage().getContentType(), form.getCompanyImageBytes());
        final Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);

        final User owner = userService.create(
                form.getEmail(),
                form.getPassword(),
                form.getFirstName(),
                form.getLastName(),
                location
        );

        companyService.create(
                form.getCompanyName(),
                form.getCompanyAddress(),
                form.getCompanyEmail(),
                form.getCompanyPhone(),
                companyDocument.getId(),
                owner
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

    @RequestMapping(path = "/profile", method = RequestMethod.GET)
    public ModelAndView profile() {
        return new ModelAndView("index/profile");
    }

    @RequestMapping(path = "/profile/edit", method = RequestMethod.GET)
    public ModelAndView editProfileForm(@ModelAttribute("edit_profile_form") final UserEditForm form) {
        final User user = getAuthUser();
        final ModelAndView mav = new ModelAndView("index/edit_profile");
        mav.addObject("user", user);
        mav.addObject("locations", locationService.getAll());
        return mav;
    }

    @RequestMapping(path = "/profile/edit", method = RequestMethod.POST)
    public ModelAndView editProfile(
            @Valid @ModelAttribute("edit_profile_form") final UserEditForm form,
            final BindingResult errors
    ) {
        if (errors.hasErrors()) {
            return editProfileForm(form);
        }

        User user = getAuthUser();
        Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);
        userService.edit(user.getId(), form.getFirstName(), form.getLastName(), location);
        return new ModelAndView("redirect:/profile");
    }

    @RequestMapping(path = "/change_password", method = RequestMethod.GET)
    public ModelAndView changePasswordForm(@ModelAttribute("change_password_form") final ChangePasswordForm form) {
        return new ModelAndView("index/change_password");
    }

    @RequestMapping(path = "/change_password", method = RequestMethod.POST)
    public ModelAndView changePassword(
            @Valid @ModelAttribute("change_password_form") final ChangePasswordForm form,
            final BindingResult errors
    ) {
        if (errors.hasErrors()) {
            return changePasswordForm(form);
        }

        final User user = getAuthUser();
        if (!userService.changePassword(user.getId(), form.getOldPassword(), form.getNewPassword())) {
            errors.rejectValue("oldPassword", "wrong_password");
            return changePasswordForm(form);
        }
        return new ModelAndView("redirect:/profile");
    }

}
