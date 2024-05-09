package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.auth.AuthUser;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.PoolForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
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

        List<Pool> pools = poolService.getPools(conditions);

        mav.addObject("pools", pools);
        mav.addObject("locations", locationService.getAll());
        mav.addObject("products", productService.findProducts((HashMap<String, Object>) null));

        return mav;
    }

    @RequestMapping("/pools/create")
    public ModelAndView createPool(@ModelAttribute("pool_form") final PoolForm form) {
        final ModelAndView mav = new ModelAndView("pools/create");
        mav.addObject("products", productService.findProducts((HashMap<String, Object>) null));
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
        List<Request> requests = requestService.getRequestsWithUsers(id);
        mav.addObject("pool", pool);
        mav.addObject("requests", requests);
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

    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequestForPool(
            @PathVariable("id") final int poolId,
            @RequestParam("quantity") final int quantity,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final AuthUser authUser = (AuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        final User user = userService.findById(authUser.getUserId()).orElseThrow(UserNotFoundException::new);
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);

        // TODO: pasar a form
        if (quantity > pool.getMinQuantity() - pool.getRequestsCount()) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("request_quantity_exceeded")});
            return new ModelAndView("redirect:/pools");
        }

        Map<String, Object> params = new HashMap<>();
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        final Request request = Optional.ofNullable(requestService.getRequestsByUserFromProduct(user.getId(), product.getId()))
                .map(existingRequest -> {
                    requestService.edit(existingRequest.getId(), existingRequest.getQuantity() + quantity);
                    params.put("edited", true);
                    return existingRequest;
                })
                .orElseGet(() -> requestService.create(quantity, user.getId(), poolId));

        Locale locale = new Locale("es");
        emailService.sendOrderEmailAsync(locale, params, product, pool, user, request, getBaseUrl(req));

        if (pool.getMinQuantity() <= pool.getRequestsCount()) {
            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, getBaseUrl(req));
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_created")});
        return new ModelAndView("redirect:/pools");
    }

}