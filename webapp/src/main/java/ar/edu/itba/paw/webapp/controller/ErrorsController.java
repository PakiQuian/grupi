package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ErrorsController extends BaseController {

    @Autowired
    public ErrorsController(UserService userService) {
        super(userService);
    }

    @RequestMapping("/errors/403")
    @ResponseStatus(code = HttpStatus.FORBIDDEN)
    public ModelAndView error403() {
        return new ModelAndView("errors/403");
    }

}
