package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
import ar.edu.itba.paw.webapp.form.EditPoolForm;
import ar.edu.itba.paw.webapp.form.utils.Error;
import ar.edu.itba.paw.webapp.form.PoolForm;
import ar.edu.itba.paw.webapp.form.RequestForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;

@Controller
public class PoolController extends BaseController {

    private final PoolService poolService;
    private final RequestService requestService;
    private final ProductService productService;
    private final CompanyService companyService;
    private final LocationService locationService;
    private final CategoryService categoryService;
    private final EmailService emailService;

    @Autowired
    public PoolController(
            final PoolService poolService,
            final UserService userService,
            final RequestService requestService,
            final ProductService productService,
            final CompanyService companyService,
            final LocationService locationService,
            final CategoryService categoryService,
            final EmailService emailService
    ) {
        super(userService);
        this.poolService = poolService;
        this.requestService = requestService;
        this.productService = productService;
        this.companyService = companyService;
        this.locationService = locationService;
        this.categoryService = categoryService;
        this.emailService = emailService;
    }

    @RequestMapping("/pools")
    public ModelAndView listPools(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "company_id", required = false) final Integer companyId,
            @RequestParam(value = "location_id", required = false) final Integer locationId,
            @RequestParam(value = "category_id", required = false) final Integer categoryId,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page
    ) {
        final ModelAndView mav = new ModelAndView("pools/list");

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("pr.name", search);
        conditions.put("pr.company_id", companyId);
        conditions.put("p.location_id", locationId);
        conditions.put("pr.category_id", categoryId);
        conditions.put("p.finished", false);
        conditions.put("p.canceled", false);

        mav.addObject("pools", poolService.filter(conditions, page));
        mav.addObject("companies", companyService.getAll());
        mav.addObject("locations", locationService.getAll());
        mav.addObject("categories", categoryService.getAll());

        return mav;
    }

    @RequestMapping("/pools/create")
    public ModelAndView createPool(@ModelAttribute("pool_form") final PoolForm form) {
        final ModelAndView mav = new ModelAndView("pools/create");

        final HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("company_id", getAuthUser().getCompanyId());

        mav.addObject("products", productService.filter(conditions, -1));
        mav.addObject("locations", locationService.getAll());

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/create")
    public ModelAndView createPool(
            @Valid @ModelAttribute("pool_form") final PoolForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return createPool(form);
        }

        poolService.create(form.getMinQuantity(), form.getProductId(), form.getLocationId());
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_created")});

        final String next = form.getNextURL() == null ? "my_pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping("/pools/{id}/copy")
    public ModelAndView reCreatePool(@PathVariable("id") final int id) {
        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        poolService.create(pool.getMinQuantity(), pool.getProductId(), pool.getLocationId());
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

    @RequestMapping("/pools/{id}/edit")
    public ModelAndView editPool(
            @PathVariable("id") final int id,
            @ModelAttribute("pool_form") final EditPoolForm form
    ) {
        final ModelAndView mav = new ModelAndView("pools/edit");

        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("pool_id", id);

        mav.addObject("requests", requestService.filter(conditions));
        mav.addObject("pool", pool);

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/edit")
    public ModelAndView editPool(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("pool_form") final EditPoolForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        if (errors.hasErrors()) {
            return editPool(id, form);
        }
        if (pool.getRequestsCount() > form.getMinQuantity()) {
            errors.rejectValue("minQuantity", "minQuantityExceeded");
            return editPool(id, form);
        }

        poolService.edit(id, form.getMinQuantity());
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_updated")});

        final String next = form.getNextURL() == null ? "my_pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping("/pools/{id}/finish")
    public ModelAndView finishPool(@PathVariable("id") final int id) {
        poolService.updateFinished(id, false);
        return new ModelAndView("redirect:/pools/"+ id);
    }

    @RequestMapping("/pools/{id}/cancel")
    public ModelAndView cancelPool(@PathVariable("id") final int id) {
        poolService.updateCanceled(id);
        poolService.updateFinished(id, false);
        return new ModelAndView("redirect:/pools/"+ id);
    }

    @RequestMapping("/pools/{id}")
    public ModelAndView detailPool(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final RequestForm form,
            final Error error
    ) {
        ModelAndView mav = new ModelAndView("pools/detail");

        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        mav.addObject("pool", pool);

        final User user = getAuthUser();

        if (user != null) {
            HashMap<String, Object> conditionsDelivered = new HashMap<>();
            conditionsDelivered.put("pool_id", id);
            conditionsDelivered.put("re.delivered", true);

            HashMap<String, Object> conditionsNotDelivered = new HashMap<>();
            conditionsNotDelivered.put("pool_id", id);
            conditionsNotDelivered.put("re.delivered", false);

            mav.addObject("deliveredRequests", requestService.filter(conditionsDelivered));
            mav.addObject("notDeliveredRequests", requestService.filter(conditionsNotDelivered));

            if (user.getCompanyId() == null) {
                final Request request = requestService.findByUserAndPool(user.getId(), id).orElse(null);
                mav.addObject("request", request);
            }
        }

        mav.addObject("error", error.getError());

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequestForPool(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("request_form") final RequestForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        if (requestService.findByUserAndPool(getAuthUser().getId(), id).isPresent()) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("request_already_created")});
            return new ModelAndView("redirect:/pools/" + id);
        }

        if (errors.hasErrors()) {
            return detailPool(id, form, new Error(true));
        }
        if (form.getQuantity() > (pool.getMinQuantity() - pool.getRequestsCount())) {
            errors.rejectValue("quantity", "requestQuantityExceeded");
            return detailPool(id, form, new Error(true));
        }

        final User user = getAuthUser();
        final Request request = requestService.create(form.getQuantity(), user.getId(), id);

        Map<String, Object> params = new HashMap<>();
        final Locale locale = req.getLocale();
        emailService.sendOrderEmailAsync(locale, params, pool.getProduct(), pool, user, request, getBaseUrl(req));

        if (pool.getMinQuantity() <= pool.getRequestsCount() + request.getQuantity()) {
            emailService.sendCompletePoolEmailAsync(locale, params, pool.getProduct(), pool, getBaseUrl(req));
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_created")});

        final String next = form.getNextURL() == null ? "pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/edit")
    public ModelAndView editRequestForPool(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("request_form") final RequestForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);

        if (errors.hasErrors()) {
            return detailPool(id, form, new Error(true));
        }
        if (form.getQuantity() > (request.getPool().getMinQuantity() - request.getPool().getRequestsCount() + request.getQuantity())) {
            errors.rejectValue("quantity", "requestQuantityExceeded");
            return detailPool(id, form, new Error(true));
        }

        requestService.edit(id, form.getQuantity());
        request.setQuantity(form.getQuantity());

        Map<String, Object> params = new HashMap<>();
        final Locale locale = req.getLocale();
        params.put("edited", true);

        emailService.sendOrderEmailAsync(locale, params, request.getPool().getProduct(), request.getPool(), request.getUser(), request, getBaseUrl(req));
        if (request.getPool().getMinQuantity() <= request.getPool().getRequestsCount() + request.getQuantity()) {
            emailService.sendCompletePoolEmailAsync(locale, params, request.getPool().getProduct(), request.getPool(), getBaseUrl(req));
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_updated")});

        final String next = form.getNextURL() == null ? "pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

}