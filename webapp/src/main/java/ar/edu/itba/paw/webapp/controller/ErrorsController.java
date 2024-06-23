package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.*;
import ar.edu.itba.paw.webapp.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
@ControllerAdvice
public class ErrorsController {

    @ExceptionHandler({
            UserNotFoundException.class,
            CompanyNotFoundException.class,
            CategoryNotFoundException.class,
            DocumentNotFoundException.class,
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
