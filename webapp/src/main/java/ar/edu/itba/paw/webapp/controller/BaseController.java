package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.webapp.utils.RequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;

@ControllerAdvice
public class BaseController {

    private final UserService userService;

    @Autowired
    public BaseController(final UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("current_user")
    public User getCurrentUser() {
        return userService.getCurrentUser().orElse(null);
    }

    @ModelAttribute("url_without_page_param")
    public String getUrlWithParams(HttpServletRequest req) {
        return RequestUtils.excludeParam(req, new String[]{"page", "focus"});
    }

    @ModelAttribute("url_without_location_param")
    public String getUrlWithoutLocationParam(HttpServletRequest req) {
        return RequestUtils.excludeParam(req, "location_id");
    }

    @ModelAttribute("url_without_category_param")
    public String getUrlWithoutCategoryParam(HttpServletRequest req) {
        return RequestUtils.excludeParam(req, "category_id");
    }

    @ModelAttribute("url_without_order_param")
    public String getUrlWithoutOrderParam(HttpServletRequest req) {
        return RequestUtils.excludeParam(req, new String[]{"order_by", "desc"});
    }

}
