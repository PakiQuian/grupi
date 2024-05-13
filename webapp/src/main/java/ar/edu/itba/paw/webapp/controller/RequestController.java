package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
import ar.edu.itba.paw.webapp.form.RequestForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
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

        requestService.toggleDelivered(request.getId());

        // TODO: agregar mensaje de éxito

        return new ModelAndView("redirect:/pools/"+ request.getPool().getId());
    }

}
