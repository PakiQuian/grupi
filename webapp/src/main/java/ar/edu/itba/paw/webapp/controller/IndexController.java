package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.LocationNotFoundException;
import ar.edu.itba.paw.webapp.form.CompanyRegisterForm;
import ar.edu.itba.paw.webapp.form.UserRegisterForm;
import ar.edu.itba.paw.webapp.exception.UserAlreadyExistException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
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
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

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
        Paginator<Pool> pools = poolService.filter(conditions, 0, 6, "p.productsRequestedCount", true);
        mav.addObject("pools", pools);

        final User user = getAuthUser();
        if (user != null && user.getCompany() == null) {
            conditions.put("p.location_id", user.getLocation().getId(), QueryCondition.EQUALS, false);
            Paginator<Pool> poolsNear = poolService.filter(conditions, 0, 6, "p.productsRequestedCount", true);
            mav.addObject("poolsNear", poolsNear);
        }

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

        try {
            User registered = userService.create(
                    form.getEmail(),
                    form.getPassword(),
                    form.getFirstName(),
                    form.getLastName(),
                    location
            );

            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(form.getEmail(), form.getPassword());
            Authentication authentication = authenticationManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            emailService.sendWelcomeEmailAsync(form.getEmail(), req.getLocale(), getBaseUrl(req), registered.getToken());

            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("successfully_register")});
            return new ModelAndView("redirect:/");

        } catch (UserAlreadyExistException uaeEx) {
            ModelAndView mav = registerUserForm(form);
            mav.addObject("message", "An account for that username/email already exists.");
            return mav;
        } catch (RuntimeException ex) {
            return new ModelAndView("emailError", "register_form", form);
        }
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
                form.getCbu(),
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
        emailService.sendWelcomeEmailAsync(form.getEmail(), locale, getBaseUrl(req), owner.getToken());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("company_created")});
        return new ModelAndView("redirect:/");
    }


    @RequestMapping(value = "/registrationConfirm", method = RequestMethod.GET)
    public ModelAndView confirmRegistration(
            @RequestParam("token") String token, RedirectAttributes redirectAttributes) {
        ModelAndView modelAndView;
        Optional<User> optionalUser = userService.findByToken(token);

        if (optionalUser.isEmpty()) {
            modelAndView = new ModelAndView("redirect:/error");
            redirectAttributes.addFlashAttribute("message", "Invalid token.");
            return modelAndView;
        }

        User user = optionalUser.get();

        if (user.getToken() == null || !user.getToken().equals(token)) {
            modelAndView = new ModelAndView("redirect:/error");
            redirectAttributes.addFlashAttribute("message", "Invalid token.");
            return modelAndView;
        }

        if(userService.verifyAccount(token)){
            if(getAuthUser() != null && getAuthUser().getId() == user.getId()){
                modelAndView = new ModelAndView("redirect:/");
            }
            else{
                modelAndView = new ModelAndView("redirect:/login");
            }

            redirectAttributes.addFlashAttribute("message", "Account verified successfully.");
            return modelAndView;
        }

        modelAndView = new ModelAndView("redirect:/login");
        redirectAttributes.addFlashAttribute("message", "Invalid Token");
        return modelAndView;
    }
}