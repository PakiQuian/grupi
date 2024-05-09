package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.AuthUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;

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

    public String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }

}
