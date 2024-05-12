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

    private final RequestService requestService;
    private final EmailService emailService;

    @Autowired
    public RequestController(
            final UserService userService,
            final RequestService requestService,
            final EmailService emailService
    ) {
        super(userService);
        this.requestService = requestService;
        this.emailService = emailService;
    }

    @RequestMapping("/requests/{id}/edit")
    public ModelAndView editRequest(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("requests/edit");

        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);

        mav.addObject("request", request);
        mav.addObject("product", request.getPool().getProduct());
        mav.addObject("pool", request.getPool());

        return mav;
    }

    // TODO: pasar a form
    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/edit")
    public ModelAndView editRequest(
            @PathVariable("id") final int id,
            @RequestParam("quantity") final int quantity,
            @RequestParam(value = "nextURL", required = false) final String nextURL,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);

        requestService.edit(id, quantity);
        request.setQuantity(quantity);

        Map<String, Object> params = new HashMap<>();
        params.put("edited", true);
       final Locale locale = req.getLocale();

        emailService.sendOrderEmailAsync(locale, params, request.getPool().getProduct(), request.getPool(), request.getUser(), request, getBaseUrl(req));
        if (request.getPool().getMinQuantity() <= request.getPool().getRequestsCount()) {
            emailService.sendCompletePoolEmailAsync(locale, params, request.getPool().getProduct(), request.getPool(), getBaseUrl(req));
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_updated")});

        final String next = nextURL == null ? "pools" : nextURL;
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/delete")
    public ModelAndView cancelRequest(
            @PathVariable("id") final int id,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);

        requestService.delete(id);

        Map<String, Object> params = new HashMap<>();
       final Locale locale = req.getLocale();
        params.put("edited", false);

        emailService.sendOrderEmailAsync(locale, params, request.getPool().getProduct(), request.getPool(), request.getUser(), request, getBaseUrl(req));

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

        // TODO: agregar mensaje de éxito

        return new ModelAndView("redirect:/pools/"+ request.getPool().getId());
    }

}
