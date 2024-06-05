package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.LocationNotFoundException;
import ar.edu.itba.paw.webapp.form.ChangePasswordForm;
import ar.edu.itba.paw.webapp.form.CompanyEditForm;
import ar.edu.itba.paw.webapp.form.UserEditForm;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;

@Controller
public class UserController extends BaseController{

    private final RequestService requestService;
    private final CategoryService categoryService;
    private final CompanyService companyService;
    private final LocationService locationService;
    private final ProductService productService;
    private final PoolService poolService;

    public UserController(
            final RequestService requestService,
            final CategoryService categoryService,
            final CompanyService companyService,
            final LocationService locationService,
            final UserService userService,
            final ProductService productService,
            final PoolService poolService
    ) {
        super(userService);
        this.requestService = requestService;
        this.categoryService = categoryService;
        this.companyService = companyService;
        this.locationService = locationService;
        this.productService = productService;
        this.poolService = poolService;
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

        User user = getAuthUser();
        Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);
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

        User user = getAuthUser();
        companyService.edit(user.getCompany().getId(), form.getCompanyAddress(), form.getCompanyEmail(), form.getCompanyPhone(), form.getCbu());
        return new ModelAndView("redirect:/profile");
    }

    @RequestMapping(path = "/change_password", method = RequestMethod.GET)
    public ModelAndView changePasswordForm(@ModelAttribute("change_password_form") final ChangePasswordForm form) {
        return new ModelAndView("user/change_password");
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

    @RequestMapping(path = "/my_products", method = RequestMethod.GET)
    public ModelAndView myProducts(@RequestParam(value = "page", required = false, defaultValue = "0") final int page) {
        final ModelAndView mav = new ModelAndView("user/my_products");

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", getAuthUser().getCompany().getId(), QueryCondition.EQUALS, false);
        conditions.put("active", true, QueryCondition.EQUALS, false);

        // TODO: order by y filters
        mav.addObject("products", productService.filter(conditions, page, "id", false));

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

        QueryArguments conditions = new QueryArguments();
        conditions.put("product.name", search, QueryCondition.ILIKE, false);
        conditions.put("p.status", status, QueryCondition.EQUALS, false);
        conditions.put("product.company_id", getAuthUser().getCompany().getId(), QueryCondition.EQUALS, false);

        // TODO:Revisar este codigo
        mav.addObject("STATUS_CANCELLED", Pool.Status.CANCELLED);
        mav.addObject("STATUS_WAITING", Pool.Status.WAITING);
        mav.addObject("STATUS_DELIVERING", Pool.Status.DELIVERING);
        mav.addObject("STATUS_FINISHED", Pool.Status.FINISHED);
        mav.addObject("STATUS_PAUSED", Pool.Status.PAUSED);

        mav.addObject("pools", poolService.filter(conditions, page, orderBy, desc));

        return mav;
    }

    @RequestMapping(path = "/my_requests", method = RequestMethod.GET)
    public ModelAndView myRequests(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "company_id", required = false) final Integer companyId,
            @RequestParam(value = "product_id", required = false) final Integer productId,
            @RequestParam(value = "pool_status", required = false) final Integer poolStatus,
            @RequestParam(value = "request_status", required = false) final Integer requestStatus
    ) {
        final ModelAndView mav = new ModelAndView("user/my_requests");
        final User user = getAuthUser();

        // TODO:Revisar este codigo
        mav.addObject("STATUS_CANCELLED", Pool.Status.CANCELLED);
        mav.addObject("STATUS_WAITING", Pool.Status.WAITING);
        mav.addObject("STATUS_DELIVERING", Pool.Status.DELIVERING);
        mav.addObject("STATUS_FINISHED", Pool.Status.FINISHED);
        mav.addObject("STATUS_PAUSED", Pool.Status.PAUSED);

        mav.addObject("REQUEST_STATUS_ACCEPTED", Request.Status.ACCEPTED);
        mav.addObject("REQUEST_STATUS_REJECTED", Request.Status.REJECTED);
        mav.addObject("REQUEST_STATUS_PENDING", Request.Status.PENDING);
        mav.addObject("REQUEST_STATUS_DELIVERED", Request.Status.DELIVERED);

        QueryArguments conditions = new QueryArguments();
        conditions.put("user.id", user.getId(), QueryCondition.EQUALS, false);
        conditions.put("pool.product.name", search, QueryCondition.ILIKE, false);
        conditions.put("pool.product.company.id", companyId, QueryCondition.EQUALS, false);
        conditions.put("pool.product.id", productId, QueryCondition.EQUALS, false);
        conditions.put("pool.status", poolStatus == null ? null : Pool.Status.values()[poolStatus], QueryCondition.EQUALS, false);
        conditions.put("status", requestStatus == null ? null : Request.Status.values()[requestStatus], QueryCondition.EQUALS, false);

        mav.addObject("requests", requestService.filter(conditions));
        mav.addObject("companies", companyService.getAllFromRequest(user.getId()));
        mav.addObject("products", productService.getAllFromRequest(user.getId()));

        return mav;
    }
}
