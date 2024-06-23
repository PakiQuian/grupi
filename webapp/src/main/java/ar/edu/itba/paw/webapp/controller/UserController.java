package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.LocationNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
public class UserController {

    private final UserService userService;
    private final RequestService requestService;
    private final CompanyService companyService;
    private final LocationService locationService;
    private final ProductService productService;
    private final PoolService poolService;
    private final SessionRegistry sessionRegistry;

    public UserController(
            final UserService userService,
            final RequestService requestService,
            final CompanyService companyService,
            final LocationService locationService,
            final ProductService productService,
            final PoolService poolService,
            final SessionRegistry sessionRegistry
    ) {
        this.userService = userService;
        this.requestService = requestService;
        this.companyService = companyService;
        this.locationService = locationService;
        this.productService = productService;
        this.poolService = poolService;
        this.sessionRegistry = sessionRegistry;
    }

    @RequestMapping(path = "/profile", method = RequestMethod.GET)
    public ModelAndView profile() {
        return new ModelAndView("user/profile");
    }

    @RequestMapping(path = "/profile/edit", method = RequestMethod.GET)
    public ModelAndView editProfileForm(@ModelAttribute("edit_profile_form") final UserEditForm form) {
        final ModelAndView mav = new ModelAndView("user/edit_profile");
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

        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        final Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);
        userService.edit(user.getId(), form.getFirstName(), form.getLastName(), location);

        return new ModelAndView("redirect:/profile");
    }

    @RequestMapping(path = "/profile/edit/company", method = RequestMethod.GET)
    public ModelAndView editCompanyForm(@ModelAttribute("edit_company_form") final CompanyEditForm form) {
        return new ModelAndView("user/edit_company");
    }

    @RequestMapping(path = "/profile/edit/company", method = RequestMethod.POST)
    public ModelAndView editCompany(
            @Valid @ModelAttribute("edit_company_form") final CompanyEditForm form,
            final BindingResult errors
    ) {
        if (errors.hasErrors()) {
            return editCompanyForm(form);
        }

        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        companyService.edit(user.getCompany().getId(), form.getCompanyAddress(), form.getCompanyEmail(), form.getCompanyPhone(), form.getCbu());

        return new ModelAndView("redirect:/profile");
    }

    @RequestMapping(path = "/profile/change_password", method = RequestMethod.GET)
    public ModelAndView changePasswordForm(@ModelAttribute("change_password_form") final ChangePasswordForm form) {
        return new ModelAndView("user/change_password");
    }

    @RequestMapping(path = "/profile/change_password", method = RequestMethod.POST)
    public ModelAndView changePassword(
            @Valid @ModelAttribute("change_password_form") final ChangePasswordForm form,
            final BindingResult errors
    ) {
        if (errors.hasErrors()) {
            return changePasswordForm(form);
        }

        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        if (!userService.changePassword(user.getId(), form.getOldPassword(), form.getNewPassword())) {
            errors.rejectValue("oldPassword", "wrong_password");
            return changePasswordForm(form);
        }

        return new ModelAndView("redirect:/profile");
    }

    @RequestMapping(path = "/validate", method = RequestMethod.GET)
    public ModelAndView validateAccount(@RequestParam("token") final String token, final RedirectAttributes redirectAttributes) {
        final ModelAndView mav = new ModelAndView("user/validate");

        switch (userService.validateAccount(token)) {
            case VALIDATED:
                mav.addObject("validated", true);
                SecurityContextHolder.clearContext();
                break;

            case INVALID_TOKEN:
                redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("invalid_token")});
                return new ModelAndView("redirect:/profile");

            case EXPIRED_TOKEN:
                mav.addObject("validated", false);
                break;
        }

        return mav;
    }

    @RequestMapping(path = "/profile/resend_token", method = RequestMethod.GET)
    public ModelAndView resendValidationEmail(final RedirectAttributes redirectAttributes) {
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        userService.resendValidationEmail(user.getId());
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.info("token_sent")});
        return new ModelAndView("redirect:/profile");
    }

    @RequestMapping(path = "/recover_password", method = RequestMethod.GET)
    public ModelAndView recoverPasswordEmailForm(@ModelAttribute("recover_password_email_form") final RecoverPasswordEmailForm form) {
        return new ModelAndView("user/recover_password_email");
    }

    @RequestMapping(path = "/recover_password", method = RequestMethod.POST)
    public ModelAndView recoverPasswordEmail(
            @Valid @ModelAttribute("recover_password_email_form") final RecoverPasswordEmailForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return recoverPasswordEmailForm(form);
        }

        userService.sendRecoverPasswordToken(form.getEmail());
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.info("recover_password_email_sent")});
        return new ModelAndView("redirect:/recover_password");
    }

    @RequestMapping(path = "/recover_password/recover", method = RequestMethod.GET)
    public ModelAndView recoverPasswordForm(
            @RequestParam("token") final String token,
            @ModelAttribute("recover_password_form") final RecoverPasswordForm form
    ) {
        final ModelAndView mav = new ModelAndView("user/recover_password");
        mav.addObject("recovery_token", token);
        return mav;
    }

    @RequestMapping(path = "/recover_password/recover", method = RequestMethod.POST)
    public ModelAndView recoverPassword(
            @Valid @ModelAttribute("recover_password_form") final RecoverPasswordForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return recoverPasswordForm(form.getRecoveryToken(), form);
        }

        return switch (userService.recoverPassword(form.getRecoveryToken(), form.getPassword())) {
            case VALIDATED -> {
                redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("password_recovered")});
                yield new ModelAndView("redirect:/login");
            }

            case INVALID_TOKEN -> {
                redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("invalid_token")});
                yield new ModelAndView("redirect:/recover_password");
            }

            case EXPIRED_TOKEN -> {
                redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("token_expired")});
                yield new ModelAndView("redirect:/recover_password_email");
            }
        };
    }

    @RequestMapping(path = "/my_products", method = RequestMethod.GET)
    public ModelAndView myProducts(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page,
            @RequestParam(value = "order_by", required = false, defaultValue = "price") final String orderBy,
            @RequestParam(value = "desc", required = false, defaultValue = "false") final Boolean desc
    ) {
        final ModelAndView mav = new ModelAndView("user/my_products");
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);

        QueryArguments conditions = new QueryArguments();
        conditions.put("name", search, QueryCondition.ILIKE, false);
        conditions.put("company_id", user.getCompany().getId(), QueryCondition.EQUALS, false);
        conditions.put("active", true, QueryCondition.EQUALS, false);

        mav.addObject("products", productService.filter(conditions, page, orderBy, desc));

        return mav;
    }

    @RequestMapping(path = "/my_pools", method = RequestMethod.GET)
    public ModelAndView myPools(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "status", required = false) final Integer status,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page,
            @RequestParam(value = "order_by", required = false, defaultValue = "p.status") final String orderBy,
            @RequestParam(value = "desc", required = false, defaultValue = "false") final boolean desc
    ) {
        final ModelAndView mav = new ModelAndView("user/my_pools");
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);

        QueryArguments conditions = new QueryArguments();
        conditions.put("product.name", search, QueryCondition.ILIKE, false);
        conditions.put("p.status", status, QueryCondition.EQUALS, false);
        conditions.put("product.company_id", user.getCompany().getId(), QueryCondition.EQUALS, false);

        mav.addObject("pool_status", Pool.Status.values());
        mav.addObject("pools", poolService.filter(conditions, page, orderBy, desc));

        return mav;
    }

    @RequestMapping(path = "/my_requests", method = RequestMethod.GET)
    public ModelAndView myRequests(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "company_id", required = false) final Integer companyId,
            @RequestParam(value = "product_id", required = false) final Integer productId,
            @RequestParam(value = "pool_status", required = false) final Integer poolStatus,
            @RequestParam(value = "request_status", required = false) final Integer requestStatus,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page,
            @RequestParam(value = "order_by", required = false, defaultValue = "r.status") final String orderBy,
            @RequestParam(value = "desc", required = false, defaultValue = "false") final boolean desc
    ) {
        final ModelAndView mav = new ModelAndView("user/my_requests");
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);

        mav.addObject("pool_status", Pool.Status.values());
        mav.addObject("request_status", Request.Status.values());

        QueryArguments conditions = new QueryArguments();
        conditions.put("r.user_id", user.getId(), QueryCondition.EQUALS, false);
        conditions.put("product.name", search, QueryCondition.ILIKE, false);
        conditions.put("product.company_id", companyId, QueryCondition.EQUALS, false);
        conditions.put("pool.product_id", productId, QueryCondition.EQUALS, false);
        conditions.put("pool.status", poolStatus, QueryCondition.EQUALS, false);
        conditions.put("r.status", requestStatus, QueryCondition.EQUALS, false);

        mav.addObject("requests", requestService.filter(conditions, Math.max(page, 0), orderBy, desc));
        mav.addObject("companies", companyService.getAllFromRequest(user.getId()));
        mav.addObject("products", productService.getAllFromRequest(user.getId()));

        return mav;
    }

}
