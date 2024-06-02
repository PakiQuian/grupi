package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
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

    @RequestMapping(path = "/requests/{id}/delete", method = RequestMethod.POST)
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

    @RequestMapping(path = "/requests/{id}/await", method = RequestMethod.POST)
    public ModelAndView awaitRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.setStatus(request.getId(), Request.Status.PENDING);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_pending")});

        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/requests/{id}/accept", method = RequestMethod.POST)
    public ModelAndView acceptRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        Request.Status oldStatus = request.getStatus();

        requestService.setStatus(request.getId(), Request.Status.ACCEPTED);

        if (oldStatus == Request.Status.PENDING) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_accepted")});
        } else if ( oldStatus == Request.Status.DELIVERED) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_undelivered")});
        }

        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/requests/{id}/reject", method = RequestMethod.POST)
    public ModelAndView rejectRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.setStatus(request.getId(), Request.Status.REJECTED);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_rejected")});

        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/requests/{id}/deliver", method = RequestMethod.POST)
    public ModelAndView deliverRequest(
            @PathVariable("id") final int id,
            @RequestParam(value = "nexturl", required = false) final String nextUrl,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.setStatus(request.getId(), Request.Status.DELIVERED);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_delivered")});

        final String next = nextUrl != null ? nextUrl : "/pools";
        return new ModelAndView("redirect:/" + next);
    }

}
