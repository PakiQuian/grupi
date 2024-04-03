package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CustomerService;
import ar.edu.itba.paw.models.Customer;
import ar.edu.itba.paw.webapp.exception.CustomerNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class CustomerController {

    @Autowired
    private CustomerService cs;

    @RequestMapping("/customers")
    public ModelAndView createForm() {
        return new ModelAndView("customers/create_form");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/customers/create")
    public ModelAndView create(@RequestParam("email") final String email,
            @RequestParam("address") final String address) {
        final Customer customer = cs.create(email, address);
        return new ModelAndView("redirect:/customers/" + customer.getId());
    }

    @RequestMapping("/customers/{id}")
    public ModelAndView customerDetail(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("customers/detail");
        mav.addObject("customer", cs.findById(id).orElseThrow(CustomerNotFoundException::new));
        return mav;
    }
}
