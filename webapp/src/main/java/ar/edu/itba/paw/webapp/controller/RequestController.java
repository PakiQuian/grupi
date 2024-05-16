package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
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

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/delete")
    public ModelAndView deleteRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);

        requestService.delete(id);

        Map<String, Object> params = new HashMap<>();
        final Locale locale = req.getLocale();
        params.put("edited", false);

        emailService.sendOrderEmailAsync(locale, params, request, getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_deleted")});
        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/toggleDeliver")
    public ModelAndView toggleRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.toggleDelivered(request.getId());

        if (request.isDelivered()) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_undelivered")});
        } else {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_delivered")});
        }

        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/accept")
    public ModelAndView acceptRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.accept(request.getId());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_accepted")});

        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/reject")
    public ModelAndView rejectRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.reject(request.getId());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_rejected")});

        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

}
