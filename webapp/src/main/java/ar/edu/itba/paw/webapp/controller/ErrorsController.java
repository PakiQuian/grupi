package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.webapp.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.servlet.ModelAndView;

@Controller
@ControllerAdvice
public class ErrorsController extends BaseController {

    @Autowired
    public ErrorsController(UserService userService) {
        super(userService);
    }

    @RequestMapping(path = "/errors/403", method = RequestMethod.GET)
    @ResponseStatus(code = HttpStatus.FORBIDDEN)
    public ModelAndView error403() {
        return new ModelAndView("errors/403");
    }

    @ExceptionHandler({
            UserNotFoundException.class,
            CompanyNotFoundException.class,
            CategoryNotFoundException.class,
            ImageNotFoundException.class,
            LocationNotFoundException.class,
            ProductNotFoundException.class,
            PoolNotFoundException.class,
            RequestNotFoundException.class
    })
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    public ModelAndView error404() {
        return new ModelAndView("errors/404");
    }

}
