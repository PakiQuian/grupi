package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.Customer;
import ar.edu.itba.paw.webapp.auth.CustomerAuthUser;
import ar.edu.itba.paw.webapp.auth.CustomerUserDetailsService;
import ar.edu.itba.paw.webapp.exception.CustomerNotFoundException;
import ar.edu.itba.paw.webapp.exception.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.RegisterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class IndexController {

    @Autowired
    private PoolService poolService;

    @Autowired
    private RequestService requestService;

    @Autowired
    private CustomerService customerService;

    @RequestMapping("/")
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("index/home");

        List<Pool> pools = poolService.getPools();
        Map<Long, Long> requestsCounts = new HashMap<>();

        if (pools != null) {
            pools.forEach(pool -> {
                List<Request> requests = requestService.getRequests(pool.getId());
                if (requests != null) {
                    pool.setRequests(requests);
                    requestsCounts.put(pool.getId(), requests.stream().mapToLong(Request::getQuantity).sum());
                }
            });
        }

        mav.addObject("pools", pools);
        mav.addObject("requestsCounts", requestsCounts);

        return mav;
    }

    @RequestMapping("/login")
    public ModelAndView login() {
        return new ModelAndView("index/login");
    }

    @RequestMapping("/register")
    public ModelAndView register(@ModelAttribute("register_form") final RegisterForm form){
        return new ModelAndView("index/register");
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView register(
            @Valid @ModelAttribute("register_form") final RegisterForm form,
            final BindingResult errors
    ) {

        if (errors.hasErrors()) {
            return register(form);
        }
        if (!form.getPassword().equals(form.getPasswordConfirmation())) {
            errors.rejectValue("passwordConfirmation", "passwordsDoNotMatch");
            return register(form);
        }

        customerService.create(
                form.getEmail(),
                form.getPassword(),
                ""
        );

        return new ModelAndView("redirect:/login");
    }

    // TODO: arreglar 404
//    @RequestMapping(value = "/{otherPath:[a-zA-Z0-9]+}", method = RequestMethod.GET)
//    public ModelAndView showError() throws PageNotFoundException {
//        throw new PageNotFoundException();
//    }

}
