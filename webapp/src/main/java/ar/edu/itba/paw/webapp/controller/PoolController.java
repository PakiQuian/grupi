package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.LocationNotFoundException;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.EditPoolForm;
import ar.edu.itba.paw.webapp.form.PoolForm;
import ar.edu.itba.paw.webapp.form.RequestForm;
import ar.edu.itba.paw.webapp.utils.RequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Stream;

@Controller
public class PoolController {

    private final PoolService poolService;
    private final RequestService requestService;
    private final ProductService productService;
    private final UserService userService;
    private final CompanyService companyService;
    private final LocationService locationService;
    private final CategoryService categoryService;
    private final EmailService emailService;

    @Autowired
    public PoolController(
            final PoolService poolService,
            final RequestService requestService,
            final ProductService productService,
            final UserService userService,
            final CompanyService companyService,
            final LocationService locationService,
            final CategoryService categoryService,
            final EmailService emailService
    ) {
        this.poolService = poolService;
        this.requestService = requestService;
        this.productService = productService;
        this.userService = userService;
        this.companyService = companyService;
        this.locationService = locationService;
        this.categoryService = categoryService;
        this.emailService = emailService;
    }

    @RequestMapping(path = "/pools", method = RequestMethod.GET)
    public ModelAndView listPools(
            @RequestParam(value = "product_id", required = false) final Integer productId,
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "company_id", required = false) final Integer companyId,
            @RequestParam(value = "price_min", required = false) final Double priceMin,
            @RequestParam(value = "price_max", required = false) final Double priceMax,
            @RequestParam(value = "location_id", required = false) final Integer locationId,
            @RequestParam(value = "category_id", required = false) final Integer categoryId,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page,
            @RequestParam(value = "order_by", required = false, defaultValue = "p.productsRequestedCount") final String orderBy,
            @RequestParam(value = "desc", required = false, defaultValue = "true") final Boolean desc
    ) {
        final ModelAndView mav = new ModelAndView("pools/list");

        QueryArguments poolsConditions = new QueryArguments();
        poolsConditions.put("p.product_id", productId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.name", search, QueryCondition.ILIKE, false);
        poolsConditions.put("product.company_id", companyId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.price", priceMin == null ? null : Math.max(priceMin, 0), QueryCondition.GREATER_EQUALS, false);
        poolsConditions.put("product.price", priceMax == null ? null : Math.max(priceMax, 0), QueryCondition.LESS_EQUALS, false);
        poolsConditions.put("p.location_id", locationId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.category_id", categoryId, QueryCondition.EQUALS, false);
        poolsConditions.put("p.status", Pool.Status.AVAILABLE.ordinal(), QueryCondition.EQUALS, false);

        QueryArguments categoriesConditions = new QueryArguments();
        categoriesConditions.put("poolsCount", 0, QueryCondition.GREATER, false);

        QueryArguments locationsConditions = new QueryArguments();
        locationsConditions.put("poolsCount", 0, QueryCondition.GREATER, false);

        mav.addObject("pools", poolService.filter(poolsConditions, page, orderBy, desc));
        mav.addObject("categories", categoryService.filter(categoriesConditions));
        mav.addObject("locations", locationService.filter(locationsConditions));
        mav.addObject("companies", companyService.getAll());

        return mav;
    }

    @RequestMapping(path = "/pools/{id}", method = RequestMethod.GET)
    public ModelAndView detailPool(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final RequestForm form,
            @RequestParam(value = "page", required = false, defaultValue = "0") final int page,
            @RequestParam(value = "focus", required = false) final String focus
    ) {
        final ModelAndView mav = new ModelAndView("pools/detail");

        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        mav.addObject("pool", pool);

        mav.addObject("pool_status", Pool.Status.values());
        mav.addObject("request_status", Request.Status.values());

        final Optional<User> user = userService.getCurrentUser();

        if (user.isPresent()) {
            // POOL STATUS: 0 AVAILABLE, 1 DELIVERING, 2 PAUSED, 3 CANCELLED, 4 FINISHED
            // REQUEST STATUS: 0 PENDING, 1 ACCEPTED, 2 REJECTED, 3 DELIVERED
            QueryArguments conditions = new QueryArguments();
            conditions.put("r.pool_id", id, QueryCondition.EQUALS, false);
            conditions.put("r.status", Request.Status.REJECTED.ordinal(), QueryCondition.EQUALS, false);

            final int acceptedPage = ((pool.getStatus() == Pool.Status.DELIVERING && focus == null) || "accepted".equals(focus)) ? page : 0;
            final int pendingPage = ((List.of(Pool.Status.AVAILABLE, Pool.Status.PAUSED).contains(pool.getStatus()) && focus == null) || "pending".equals(focus)) ? page : 0;
            final int deliveredPage = ((pool.getStatus() == Pool.Status.FINISHED && focus == null) || "delivered".equals(focus)) ? page : 0;
            final int rejectedPage = ((pool.getStatus() == Pool.Status.CANCELLED && focus == null) || "rejected".equals(focus)) ? page : 0;

            mav.addObject("rejectedRequests", requestService.filter(conditions, Math.max(rejectedPage, 0), "r.id", false));

            Paginator<Request> acceptedRequests = new Paginator<>();
            Paginator<Request> pendingRequests = new Paginator<>();
            Paginator<Request> deliveredRequests = new Paginator<>();

            switch (pool.getStatus()) {
                case AVAILABLE, PAUSED -> {
                    conditions.replace("r.status", Request.Status.PENDING.ordinal(), QueryCondition.EQUALS, false);
                    pendingRequests = requestService.filter(conditions, Math.max(pendingPage, 0), "r.id", false);
                    conditions.replace("r.status", Request.Status.ACCEPTED.ordinal(), QueryCondition.EQUALS, false);
                    acceptedRequests = requestService.filter(conditions, Math.max(acceptedPage, 0), "r.id", false);
                }
                case DELIVERING -> {
                    conditions.replace("r.status", Request.Status.ACCEPTED.ordinal(), QueryCondition.EQUALS, false);
                    acceptedRequests = requestService.filter(conditions, Math.max(acceptedPage, 0), "r.id", false);
                    conditions.replace("r.status", Request.Status.DELIVERED.ordinal(), QueryCondition.EQUALS, false);
                    deliveredRequests = requestService.filter(conditions, Math.max(deliveredPage, 0), "r.id", false);
                }
                case FINISHED -> {
                    conditions.replace("r.status", Request.Status.DELIVERED.ordinal(), QueryCondition.EQUALS, false);
                    deliveredRequests = requestService.filter(conditions, Math.max(deliveredPage, 0), "r.id", false);
                }
            }

            mav.addObject("acceptedRequests", acceptedRequests);
            mav.addObject("pendingRequests", pendingRequests);
            mav.addObject("deliveredRequests", deliveredRequests);

            if (user.get().getCompany() == null) {
                final Request request = requestService.findByUserAndPool(user.get().getId(), id).orElse(null);
                mav.addObject("request", request);
            }
        }

        return mav;
    }

    @RequestMapping(path = "/pools/{id}", method = RequestMethod.POST)
    public ModelAndView createRequestForPool(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("request_form") final RequestForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        if (errors.hasErrors()) {
            return detailPool(id, form, 0, null);
        }

        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        final Request request = requestService.create(form.getQuantity(), user, pool);

        final Map<String, Object> params = new HashMap<>();
        final Locale locale = req.getLocale();
//        emailService.sendOrderEmailAsync(locale, params, request, RequestUtils.getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_created")});
        return new ModelAndView("redirect:/pools/" + id);
    }

    @RequestMapping(path = "/pools/create", method = RequestMethod.GET)
    public ModelAndView createPoolForm(@ModelAttribute("pool_form") final PoolForm form) {
        final ModelAndView mav = new ModelAndView("pools/create");
        final User user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", user.getCompany().getId(), QueryCondition.EQUALS, false);

        // TODO: revisar traer todos los products
        mav.addObject("products", productService.filter(conditions, -1, "id", false));
        mav.addObject("locations", locationService.getAll());

        return mav;
    }

    @RequestMapping(path = "/pools/create", method = RequestMethod.POST)
    public ModelAndView createPool(
            @Valid @ModelAttribute("pool_form") final PoolForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return createPoolForm(form);
        }

        final Product product = productService.findById(form.getProductId()).orElseThrow(ProductNotFoundException::new);
        final Location location = locationService.findById(form.getLocationId()).orElseThrow(LocationNotFoundException::new);
        poolService.create(form.getMinQuantity(), form.getDownPayment(), product, location);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_created")});
        final String next = form.getNextURL() == null ? "my_pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/pools/{id}/edit", method = RequestMethod.GET)
    public ModelAndView editPoolForm(
            @PathVariable("id") final int id,
            @ModelAttribute("pool_form") final EditPoolForm form
    ) {
        final ModelAndView mav = new ModelAndView("pools/edit");
        mav.addObject("pool", poolService.findById(id).orElseThrow(PoolNotFoundException::new));
        return mav;
    }

    @RequestMapping(path = "/pools/{id}/edit", method = RequestMethod.POST)
    public ModelAndView editPool(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("pool_form") final EditPoolForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return editPoolForm(id, form);
        }

        poolService.edit(id, form.getMinQuantity());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_updated")});
        final String next = form.getNextURL() == null ? "my_pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/pools/{id}/copy", method = RequestMethod.GET)
    public ModelAndView copyPool(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl
    ) {
        final Pool copyPool = poolService.copy(id);
        final String next = nextUrl == null ? ("pools/" + copyPool.getId()) : nextUrl;
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/pools/{id}/await", method = RequestMethod.POST)
    public ModelAndView awaitPool(@PathVariable("id") final int id) {
        poolService.setStatus(id, Pool.Status.AVAILABLE);
        return new ModelAndView("redirect:/pools/" + id);
    }

    @RequestMapping(path = "/pools/{id}/pause", method = RequestMethod.POST)
    public ModelAndView pausePool(@PathVariable("id") final int id) {
        poolService.setStatus(id, Pool.Status.PAUSED);
        return new ModelAndView("redirect:/pools/" + id);
    }

    @RequestMapping(path = "/pools/{id}/cancel", method = RequestMethod.POST)
    public ModelAndView cancelPool(@PathVariable("id") final int id) {
        poolService.setStatus(id, Pool.Status.CANCELLED);
        return new ModelAndView("redirect:/pools/" + id);
    }

    @RequestMapping(path = "/pools/{id}/deliver", method = RequestMethod.POST)
    public ModelAndView deliverPool(@PathVariable("id") final int id) {
        poolService.setStatus(id, Pool.Status.DELIVERING);
        return new ModelAndView("redirect:/pools/" + id);
    }

    @RequestMapping(path = "/pools/{id}/finish", method = RequestMethod.POST)
    public ModelAndView finishPool(@PathVariable("id") final int id) {
        poolService.setStatus(id, Pool.Status.FINISHED);
        return new ModelAndView("redirect:/pools/" + id);
    }

}
