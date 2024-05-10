package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.AuthUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;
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

    @ModelAttribute("url_with_params")
    public String getUrlWithParams(HttpServletRequest req) {
        StringBuilder ret = new StringBuilder(req.getRequestURI()).append("?");
        final Enumeration<String> paramNames = req.getParameterNames();

        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            if (paramName.equals("page"))
                continue;
            String paramValue = req.getParameter(paramName);
            ret.append(paramName).append("=").append(paramValue);
            ret.append("&");
        }

        return ret.toString();
    }

    public String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }

}
