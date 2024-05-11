package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
public class RequestController extends BaseController {

    private final ProductService productService;
    private final PoolService poolService;
    private final RequestService requestService;
    private final EmailService emailService;

    @Autowired
    public RequestController(
            final UserService userService,
            final ProductService productService,
            final PoolService poolService,
            final RequestService requestService,
            final EmailService emailService
    ) {
        super(userService);
        this.productService = productService;
        this.poolService = poolService;
        this.requestService = requestService;
        this.emailService = emailService;
    }

    @RequestMapping("/requests/{id}/edit")
    public ModelAndView editRequest(@PathVariable("id") final int id) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final Pool pool = poolService.findById(request.getPoolId()).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        final ModelAndView mav = new ModelAndView("requests/edit");

        mav.addObject("request", request);
        mav.addObject("product", product);
        mav.addObject("pool", pool);

        return mav;
    }

    // TODO: pasar a form
    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/edit")
    public ModelAndView editRequest(
            @PathVariable("id") final int id,
            @RequestParam("quantity") final int quantity,
            @RequestParam(value = "nextURL", defaultValue = "") final String nextURL,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final User user = userService.findById(request.getUserId()).orElseThrow(UserNotFoundException::new);
        final Pool pool = poolService.findById(request.getPoolId()).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);

        requestService.edit(id, quantity);
        request.setQuantity(quantity);

        Map<String, Object> params = new HashMap<>();
        params.put("edited", true);
        Locale locale = new Locale("es");

        emailService.sendOrderEmailAsync(locale, params, product, pool, user, request, getBaseUrl(req));
        if (pool.getMinQuantity() <= pool.getRequestsCount()) {
            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, getBaseUrl(req));
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_updated")});
        final String next = nextURL.isEmpty() ? "pools" : nextURL;
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/delete")
    public ModelAndView cancelRequest(
            @PathVariable("id") final int id,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final User user = userService.findById(request.getUserId()).orElseThrow(UserNotFoundException::new);
        final Pool pool = poolService.findById(request.getPoolId()).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);

        requestService.delete(id);

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");
        params.put("edited", false);

        emailService.sendOrderEmailAsync(locale, params, product, pool, user, request, getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_deleted")});
        return new ModelAndView("redirect:/pools");
    }

    @RequestMapping("/requests/{id}/toggle")
    public ModelAndView toggleRequest(
            @PathVariable("id") final int id,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);

        requestService.toggleActive(request.getId());

        return new ModelAndView("redirect:/pools/"+ request.getPool().getId());
    }

}
