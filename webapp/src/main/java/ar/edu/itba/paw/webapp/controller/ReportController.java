package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.ReportService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.message.Message;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.webapp.form.ReportForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
public class ReportController {

    private final ReportService reportService;
    private final UserService userService;

    @Autowired
    public ReportController(final ReportService reportService, final UserService userService) {
        this.reportService = reportService;
        this.userService = userService;
    }

    @RequestMapping(path = "/report/{id}", method = RequestMethod.GET)
    public ModelAndView reportUser(@PathVariable("id") final int id, @ModelAttribute("report_form") final ReportForm form) {
        return new ModelAndView("reports/create");
    }

    @RequestMapping(path = "/report/{id}", method = RequestMethod.POST)
    public ModelAndView reportUser(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("report_form") final ReportForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return reportUser(id, form);
        }

        User current_user = userService.getCurrentUser().orElseThrow(UserNotFoundException::new);
        if (current_user.getCompany() == null) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("message.user_report_failed")});
        } else {
            reportService.create(form.getDescription(), current_user.getCompany(), id);
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("message.user_reported")});
        }

        final String next = form.getNextURL() == null ? "my_pools" : form.getNextURL();
        return new ModelAndView("redirect:/" + next);
    }

    @RequestMapping(path = "/see_reports/{id}", method = RequestMethod.GET)
    public ModelAndView seeReports(
            @PathVariable("id") final int id,
            @RequestParam(value = "page", required = false, defaultValue = "0") final Integer page,
            @RequestParam(value = "orderBy", required = false, defaultValue = "createdAt") final String orderBy,
            @RequestParam(value = "desc", required = false, defaultValue = "true") final boolean desc
    ) {
        final ModelAndView mav = new ModelAndView("admin/user_reports");

        final QueryArguments conditions = new QueryArguments();
        conditions.put("user_id", id, QueryCondition.EQUALS, false);

        mav.addObject("reports", reportService.filter(conditions, page, orderBy, desc));
        mav.addObject("user", userService.findById(id).orElseThrow(UserNotFoundException::new));

        return mav;
    }

}
