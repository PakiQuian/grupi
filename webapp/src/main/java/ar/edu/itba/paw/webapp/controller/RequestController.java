package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
import ar.edu.itba.paw.webapp.form.RequestForm;
import ar.edu.itba.paw.webapp.form.UploadDocumentForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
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
    private final DocumentService documentService;
    private final EmailService emailService;

    @Autowired
    public RequestController(
            final UserService userService,
            final RequestService requestService,
            final DocumentService documentService,
            final EmailService emailService
    ) {
        super(userService);
        this.requestService = requestService;
        this.documentService = documentService;
        this.emailService = emailService;
    }

    @RequestMapping(path = "/requests/{id}/edit", method = RequestMethod.GET)
    public ModelAndView editRequestForm(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final RequestForm form
    ) {
        final ModelAndView mav = new ModelAndView("requests/edit");
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        mav.addObject("request", request);
        return mav;
    }

    @RequestMapping(path = "/requests/{id}/edit", method = RequestMethod.POST)
    public ModelAndView editRequest(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final RequestForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes,
            HttpServletRequest req
    ) {
        if (errors.hasErrors()) {
            return editRequestForm(id, form);
        }

        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.edit(id, form.getQuantity(), request.getDocumentId());

        Map<String, Object> params = new HashMap<>();
        final Locale locale = req.getLocale();
        params.put("edited", true);

        emailService.sendOrderEmailAsync(locale, params, request, getBaseUrl(req));

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_edited")});
        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }

    @RequestMapping(path = "/requests/{id}/upload", method = RequestMethod.GET)
    public ModelAndView uploadRequestForm(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final UploadDocumentForm form
    ) {
        final ModelAndView mav = new ModelAndView("requests/upload");
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        mav.addObject("request", request);
        return mav;
    }

    @RequestMapping(path = "/requests/{id}/upload", method = RequestMethod.POST)
    public ModelAndView uploadRequest(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final UploadDocumentForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return uploadRequestForm(id, form);
        }

        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final Document document = documentService.create(form.getDocument().getOriginalFilename(), form.getDocument().getContentType(), form.getDocumentBytes());
        requestService.edit(id, request.getQuantity(), document.getId());

        // TODO: enviar un mail al subir comprobante

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("down_payment_uploaded")});
        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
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
