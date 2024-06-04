package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.form.EditPoolForm;
import ar.edu.itba.paw.webapp.form.PoolForm;
import ar.edu.itba.paw.webapp.form.RequestForm;
import ar.edu.itba.paw.webapp.form.utils.Error;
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
    private final DocumentService documentService;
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
            final DocumentService documentService,
            final EmailService emailService
    ) {
        super(userService);
        this.poolService = poolService;
        this.requestService = requestService;
        this.productService = productService;
        this.companyService = companyService;
        this.locationService = locationService;
        this.categoryService = categoryService;
        this.documentService = documentService;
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
            @RequestParam(value = "order_by", required = false) final String orderBy,
            @RequestParam(value = "desc", required = false) final Boolean desc
    ) {
        final ModelAndView mav = new ModelAndView("pools/list");

        QueryArguments poolsConditions = new QueryArguments();
        poolsConditions.put("p.product_id", productId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.name", search, QueryCondition.ILIKE, false);
        poolsConditions.put("product.company_id", companyId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.price", priceMin, QueryCondition.GREATER_EQUALS, false);
        poolsConditions.put("product.price", priceMax, QueryCondition.LESS_EQUALS, false);
        poolsConditions.put("p.location_id", locationId, QueryCondition.EQUALS, false);
        poolsConditions.put("product.category_id", categoryId, QueryCondition.EQUALS, false);
        poolsConditions.put("p.status", Pool.Status.WAITING.ordinal(), QueryCondition.EQUALS, false);

        QueryArguments categoriesConditions = new QueryArguments();
        categoriesConditions.put("productsCount", 0, QueryCondition.GREATER, false);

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
            final Error error
    ) {
        final ModelAndView mav = new ModelAndView("pools/detail");

        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        mav.addObject("pool", pool);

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

        final User user = getAuthUser();

        if (user != null) {
            // POOL STATUS: 0 WAITING, 1 DELIVERING, 2 PAUSED, 3 CANCELLED, 4 FINISHED
            // REQUEST STATUS: 0 PENDING, 1 ACCEPTED, 2 REJECTED, 3 DELIVERED
            QueryArguments conditions = new QueryArguments();
            conditions.put("pool.id", id, QueryCondition.EQUALS, false);
            conditions.put("status", Request.Status.REJECTED, QueryCondition.EQUALS, false);

            mav.addObject("rejectedRequests", requestService.filter(conditions));

            List<Request> acceptedRequests = new ArrayList<>();
            List<Request> pendingRequests = new ArrayList<>();
            List<Request> deliveredRequests = new ArrayList<>();

            switch (pool.getStatus()) {
                case WAITING, PAUSED -> {
                    conditions.replace("status", Request.Status.PENDING, QueryCondition.EQUALS, false);
                    pendingRequests = requestService.filter(conditions);
                    conditions.replace("status", Request.Status.ACCEPTED, QueryCondition.EQUALS, false);
                    acceptedRequests = requestService.filter(conditions);
                }
                case DELIVERING -> {
                    conditions.replace("status", Request.Status.ACCEPTED, QueryCondition.EQUALS, false);
                    acceptedRequests = requestService.filter(conditions);
                    conditions.replace("status", Request.Status.DELIVERED, QueryCondition.EQUALS, false);
                    deliveredRequests = requestService.filter(conditions);
                }
                case FINISHED -> {
                    conditions.replace("status", Request.Status.DELIVERED, QueryCondition.EQUALS, false);
                    deliveredRequests = requestService.filter(conditions);
                }
            }

            mav.addObject("acceptedRequests", acceptedRequests);
            mav.addObject("pendingRequests", pendingRequests);
            mav.addObject("deliveredRequests", deliveredRequests);

            if (user.getCompany() == null) {
                final Request request = requestService.findByUserAndPool(user.getId(), id).orElse(null);
                mav.addObject("request", request);
            }
        }

        mav.addObject("error", error.getError());

        return mav;
    }

    @RequestMapping(path = "/pools/create", method = RequestMethod.GET)
    public ModelAndView createPoolForm(@ModelAttribute("pool_form") final PoolForm form) {
        final ModelAndView mav = new ModelAndView("pools/create");

        QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", getAuthUser().getCompany().getId(), QueryCondition.EQUALS, false);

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
        final Location location = locationService.findById(form.getLocationId()).orElseThrow(NoSuchElementException::new);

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

        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        QueryArguments conditions = new QueryArguments();
        conditions.put("pool_id", id, QueryCondition.EQUALS, false);

        mav.addObject("requests", requestService.filter(conditions));
        mav.addObject("pool", pool);

        return mav;
    }

    @RequestMapping(path = "/pools/{id}/edit", method = RequestMethod.POST)
    public ModelAndView editPool(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("pool_form") final EditPoolForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        if (errors.hasErrors()) {
            return editPoolForm(id, form);
        }
        if (pool.getProductsRequestedCount() > form.getMinQuantity()) {
            errors.rejectValue("minQuantity", "minQuantityExceeded");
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
        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        final Pool copyPool = poolService.create(pool.getMinQuantity(), pool.getDownPayment(), pool.getProduct(), pool.getLocation());
        final String next = nextUrl == null ? ("pools/" + copyPool.getId()) : nextUrl;
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/pools/{id}/await", method = RequestMethod.POST)
    public ModelAndView awaitPool(@PathVariable("id") final int id) {
        poolService.setStatus(id, Pool.Status.WAITING);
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

    @RequestMapping(path = "/pools/{id}/requests/create", method = RequestMethod.POST)
    public ModelAndView createRequestForPool(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("request_form") final RequestForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        Request request = requestService.findByUserAndPool(getAuthUser().getId(), id).orElse(null);

        if (errors.hasErrors()) {
            return detailPool(id, form, new Error(true));
        }

        final Map<String, Object> params = new HashMap<>();

        if (request != null) {
            if (form.getQuantity() > (request.getPool().getMinQuantity() - request.getPool().getProductsRequestedCount() + request.getQuantity())) {
                errors.rejectValue("quantity", "requestQuantityExceeded");
                return detailPool(id, form, new Error(true));
            }

            // TODO: revisar creacion dinamica
            Document document;
            if (request.getDocumentId() == null)
                document = documentService.create(form.getDocument().getOriginalFilename(), form.getDocument().getContentType(), form.getDocumentBytes());
            else
                document = documentService.findById(request.getDocumentId()).orElseThrow(NoSuchElementException::new);

            requestService.edit(request.getId(), form.getQuantity(), document.getId());
            request.setQuantity(form.getQuantity());

            params.put("edited", true);
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_updated")});
        } else {
            if (form.getQuantity() > (pool.getMinQuantity() - pool.getProductsRequestedCount())) {
                errors.rejectValue("quantity", "requestQuantityExceeded");
                return detailPool(id, form, new Error(true));
            }

//            if (form.getDocument() != null)
//                documentService.create(form.getDocumentName(), form.getDocumentBytes());

            final User user = getAuthUser();
            request = requestService.findById(requestService.create(form.getQuantity(), user, pool).getId()).orElse(null);

            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_created")});
        }
        final Locale locale = req.getLocale();
        emailService.sendOrderEmailAsync(locale, params, request, getBaseUrl(req));

        final String next = form.getNextURL() == null ? "pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

}
