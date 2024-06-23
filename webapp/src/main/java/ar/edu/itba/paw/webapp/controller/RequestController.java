package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.webapp.form.RequestForm;
import ar.edu.itba.paw.webapp.form.UploadDocumentForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RequestController {

    private final RequestService requestService;

    @Autowired
    public RequestController(final RequestService requestService) {
        this.requestService = requestService;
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
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return editRequestForm(id, form);
        }

        final Request request = requestService.edit(id, form.getQuantity());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_edited")});
        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }

    @RequestMapping(path = "/requests/{id}/upload_down_payment", method = RequestMethod.GET)
    public ModelAndView uploadDownPaymentRequestForm(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final UploadDocumentForm form
    ) {
        final ModelAndView mav = new ModelAndView("requests/upload_down_payment");
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        mav.addObject("request", request);
        return mav;
    }

    @RequestMapping(path = "/requests/{id}/upload_down_payment", method = RequestMethod.POST)
    public ModelAndView uploadDownPaymentRequestForm(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final UploadDocumentForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return uploadDownPaymentRequestForm(id, form);
        }

        final Request request = requestService.uploadDownPaymentReceipt(id, form.getReceipt().getOriginalFilename(), form.getReceipt().getContentType(), form.getReceiptBytes());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("down_payment_uploaded")});
        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }

    @RequestMapping(path = "/requests/{id}/upload_final_payment", method = RequestMethod.GET)
    public ModelAndView uploadFinalPaymentRequestForm(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final UploadDocumentForm form
    ) {
        final ModelAndView mav = new ModelAndView("requests/upload_final_payment");
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        mav.addObject("request", request);
        return mav;
    }

    @RequestMapping(path = "/requests/{id}/upload_final_payment", method = RequestMethod.POST)
    public ModelAndView uploadFinalPaymentRequestForm(
            @PathVariable("id") final int id,
            @ModelAttribute("request_form") final UploadDocumentForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return uploadFinalPaymentRequestForm(id, form);
        }

        final Request request = requestService.uploadFinalPaymentReceipt(id, form.getReceipt().getOriginalFilename(), form.getReceipt().getContentType(), form.getReceiptBytes());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("final_payment_uploaded")});
        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }


    @RequestMapping(path = "/requests/{id}/delete", method = RequestMethod.POST)
    public ModelAndView deleteRequest(@PathVariable("id") final int id, RedirectAttributes redirectAttributes) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final Pool pool = request.getPool();

        requestService.delete(id);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_deleted")});
        return new ModelAndView("redirect:/pools/" + pool.getId());
    }

    @RequestMapping(path = "/requests/{id}/await", method = RequestMethod.POST)
    public ModelAndView awaitRequest(@PathVariable("id") final int id, RedirectAttributes redirectAttributes) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.setStatus(id, Request.Status.PENDING);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_pending")});

        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }

    @RequestMapping(path = "/requests/{id}/accept", method = RequestMethod.POST)
    public ModelAndView acceptRequest(@PathVariable("id") final int id, RedirectAttributes redirectAttributes) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final Request.Status oldStatus = requestService.setStatus(id, Request.Status.ACCEPTED);

        if (oldStatus == Request.Status.PENDING) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_accepted")});
        } else if (oldStatus == Request.Status.DELIVERED) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_undelivered")});
        }

        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }

    @RequestMapping(path = "/requests/{id}/reject", method = RequestMethod.POST)
    public ModelAndView rejectRequest(@PathVariable("id") final int id, RedirectAttributes redirectAttributes) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.setStatus(id, Request.Status.REJECTED);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_rejected")});

        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }

    @RequestMapping(path = "/requests/{id}/deliver", method = RequestMethod.POST)
    public ModelAndView deliverRequest(@PathVariable("id") final int id, RedirectAttributes redirectAttributes) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        requestService.setStatus(id, Request.Status.DELIVERED);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("request_delivered")});

        return new ModelAndView("redirect:/pools/" + request.getPool().getId());
    }

}
