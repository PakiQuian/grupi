package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.form.PoolForm;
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
    private final LocationService locationService;
    private final EmailService emailService;

    @Autowired
    public PoolController(
            final PoolService poolService,
            final UserService userService,
            final RequestService requestService,
            final ProductService productService,
            final LocationService locationService,
            final EmailService emailService
    ) {
        super(userService);
        this.poolService = poolService;
        this.requestService = requestService;
        this.productService = productService;
        this.locationService = locationService;
        this.emailService = emailService;
    }

    @RequestMapping("/pools")
    public ModelAndView listPools(
            @RequestParam(value = "product_id", required = false) final Integer productId,
            @RequestParam(value = "location_id", required = false) final Integer locationId
    ) {
        final ModelAndView mav = new ModelAndView("pools/list");

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("pr.id", productId);
        conditions.put("p.location_id", locationId);

        List<Pool> pools = poolService.filter(conditions);

        mav.addObject("pools", pools);
        mav.addObject("locations", locationService.getAll());
        mav.addObject("products", productService.getAll());

        return mav;
    }

    @RequestMapping("/pools/create")
    public ModelAndView createPool(@ModelAttribute("pool_form") final PoolForm form) {
        final ModelAndView mav = new ModelAndView("pools/create");
        mav.addObject("products", productService.getAll());
        mav.addObject("locations", locationService.getAll());
        return mav;
    }

    @RequestMapping("/pools/create/{id}")
    public ModelAndView reCreatePool(@PathVariable("id") final int id) {
        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        poolService.create(pool.getMinQuantity(), pool.getProductId(), pool.getLocationId());
        return new ModelAndView("redirect:/products/" + pool.getProductId());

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
        final User user = getAuthUser();
        if (user.getCompanyId() != productService.findById(form.getProductId()).orElseThrow(ProductNotFoundException::new).getCompanyId()) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("pool_created_not_owner")});
            return new ModelAndView("redirect:/products/");
        }
        final Pool pool = poolService.create(
                form.getMinQuantity(),
                form.getProductId(),
                form.getLocationId()
        );

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_created")});
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

    @RequestMapping("/pools/{id}/edit")
    public ModelAndView editPool(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("pools/edit");

        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("pool_id", id);

        mav.addObject("requests", requestService.filter(conditions));
        mav.addObject("pool", pool);

        return mav;
    }

    // TODO: PASAR A FORMS
    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/edit")
    public ModelAndView editPool(
            @PathVariable("id") final int id,
            @RequestParam("min_quantity") final int minQuantity,
            RedirectAttributes redirectAttributes
    ) {
        poolService.edit(id, minQuantity);
        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("pool_updated")});
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

    @RequestMapping("/pools/{id}/finish")
    public ModelAndView finishPool(@PathVariable("id") final int id) {
        poolService.setActive(id, false);
        return new ModelAndView("redirect:/pools/"+ id);
    }

    @RequestMapping("/pools/{id}")
    public ModelAndView pool(@PathVariable("id") final int id) {
        ModelAndView mav = new ModelAndView("pools/detail");
        final Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);
        mav.addObject("pool", pool);
        HashMap<String, Object> conditions = new HashMap<>();
        HashMap<String, Object> conditions2 = new HashMap<>();
        conditions.put("pool_id", id);
        conditions2.put("pool_id", id);
        conditions.put("re.active", true);
        conditions2.put("re.active", false);

        mav.addObject("activeReq", requestService.filter(conditions));
        mav.addObject("notActiveReq", requestService.filter(conditions2));

        return mav;

    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequestForPool(
            @PathVariable("id") final int poolId,
            @RequestParam("quantity") final int quantity,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final User user = getAuthUser();
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);

        // TODO: pasar a form
        if (quantity > (pool.getMinQuantity() - pool.getRequestsCount())) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("request_quantity_exceeded")});
            return new ModelAndView("redirect:/pools");
        }

        Map<String, Object> params = new HashMap<>();

        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        final Request request = requestService.findByUserAndPool(user.getId(), pool.getId()).map(r -> {
            r.setQuantity(r.getQuantity() + quantity);
            requestService.edit(r.getId(), r.getQuantity());
            params.put("edited", true);
            return r;
        }).orElseGet(() -> requestService.create(quantity, user.getId(), poolId, true));

        Locale locale = new Locale("es");
        emailService.sendOrderEmailAsync(locale, params, product, pool, user, request, getBaseUrl(req));

        if (pool.getMinQuantity() <= pool.getRequestsCount()) {
            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, getBaseUrl(req));
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_created")});
        return new ModelAndView("redirect:/pools");
    }

}