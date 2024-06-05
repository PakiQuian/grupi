package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.webapp.auth.AuthUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Enumeration;

@Controller
public abstract class BaseController {

    protected final UserService userService;

    @Autowired
    public BaseController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("auth_user")
    public User getAuthUser() {
        Object auth = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(auth instanceof AuthUser u)) {
            return null;
        }
        return userService.findById(u.getUserId()).orElse(null);
    }

    @ModelAttribute("url_without_page_param")
    public String getUrlWithParams(HttpServletRequest req) {
        return excludeParam(req, new String[]{"page", "focus"});
    }

    @ModelAttribute("url_without_location_param")
    public String getUrlWithoutLocationParam(HttpServletRequest req) {
        return excludeParam(req, "location_id");
    }

    @ModelAttribute("url_without_category_param")
    public String getUrlWithoutCategoryParam(HttpServletRequest req) {
        return excludeParam(req, "category_id");
    }

    @ModelAttribute("url_without_order_param")
    public String getUrlWithoutOrderParam(HttpServletRequest req) {
        return excludeParam(req, new String[]{"order_by", "desc"});
    }

    public String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }

    private String excludeParam(HttpServletRequest req, String param) {
        return excludeParam(req, new String[]{param});
    }

    private String excludeParam(HttpServletRequest req, String[] params) {
        StringBuilder ret = new StringBuilder(req.getRequestURI()).append("?");
        final Enumeration<String> paramNames = req.getParameterNames();

        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            if (Arrays.asList(params).contains(paramName))
                continue;
            String paramValue = req.getParameter(paramName);
            ret.append(paramName).append("=").append(paramValue);
            ret.append("&");
        }

        return ret.toString();
    }

}
