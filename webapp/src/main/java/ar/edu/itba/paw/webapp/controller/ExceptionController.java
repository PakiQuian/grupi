package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.webapp.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class ExceptionController extends BaseController {

    @Autowired
    public ExceptionController(UserService userService) {
        super(userService);
    }

    // TODO: esto esta medio raro, hay que cambiarlo
    @ExceptionHandler(
            {CompanyNotFoundException.class,
//                  CostumerNotFoundException.class,
                    ImageNotFoundException.class,
                    PageNotFoundException.class,
                    PoolNotFoundException.class,
                    ProductNotFoundException.class,
                    RequestNotFoundException.class})
    public ModelAndView handleExceptions(Exception ex) {
        return new ModelAndView("errors/404");
    }

//    @ExceptionHandler(Exception.class)
//    public ModelAndView handleErrorsExceptions(Exception ex) {
//        return new ModelAndView("errors/500");
//    }
}
