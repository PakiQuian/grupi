package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.webapp.auth.CustomerAuthUser;
import ar.edu.itba.paw.webapp.auth.CustomerUserDetailsService;
import ar.edu.itba.paw.webapp.exception.CustomerNotFoundException;
import ar.edu.itba.paw.webapp.exception.PageNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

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

    @RequestMapping("/customer/{id}")
    public ModelAndView customerHome(@PathVariable String id) {
        final ModelAndView mav = new ModelAndView("index/profile");
        mav.addObject("customerId", id);
        return mav;
    }

    @RequestMapping("/")
    public ModelAndView home() {
        final CustomerAuthUser customer = (CustomerAuthUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        final long customerId = customerService.findByEmail(customer.getUsername()).orElseThrow(CustomerNotFoundException::new).getId();
        return new ModelAndView("redirect:/customer/" + customerId);

//        final ModelAndView mav = new ModelAndView("index/home");
//
//        List<Pool> pools = poolService.getPools();
//        Map<Long, Long> requestsCounts = new HashMap<>();
//
//        if (pools != null) {
//            pools.forEach(pool -> {
//                List<Request> requests = requestService.getRequests(pool.getId());
//                if (requests != null) {
//                    pool.setRequests(requests);
//                    requestsCounts.put(pool.getId(), requests.stream().mapToLong(Request::getQuantity).sum());
//                }
//            });
//        }
//
//        mav.addObject("pools", pools);
//        mav.addObject("requestsCounts", requestsCounts);
//
//        return mav;
    }

    @RequestMapping("/login")
    public ModelAndView login() {
        return new ModelAndView("index/login");
    }

    @RequestMapping("/register")
    public ModelAndView register() {
        return new ModelAndView("index/register");
    }

//    @RequestMapping(path = "/register", method = RequestMethod.POST)
//    public ModelAndView register() {
//        return new ModelAndView("index/register");
//    }

    @RequestMapping(value = "/{otherPath:[a-zA-Z0-9]+}", method = RequestMethod.GET)
    public ModelAndView showError() throws PageNotFoundException {
        throw new PageNotFoundException();
    }

}
