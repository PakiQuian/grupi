package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CustomerService;
import ar.edu.itba.paw.interfaces.RequestService;
import ar.edu.itba.paw.interfaces.PoolService;
import ar.edu.itba.paw.models.Customer;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.webapp.exception.CustomerNotFoundException;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class RequestController {
    @Autowired
    private RequestService rs;

    @Autowired
    private PoolService po;

    @Autowired
    private CustomerService cs;

    @RequestMapping("/request")
    public ModelAndView createForm() {
        return new ModelAndView("requests/create_form");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/create")
    public ModelAndView create(
            @RequestParam(value = "quantity", required = true) final long quantity,
            @RequestParam(value = "customerId", required = true) final long customerId,
            @RequestParam(value = "poolId", required = true) final long poolId) {
        final Request c = rs.create(quantity, customerId, poolId);
        final ModelAndView mav = new ModelAndView("redirect:/requests/" + c.getId());

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/create-by-email")
    public ModelAndView createByEmail(
            @RequestParam(value = "quantity", required = true) final long quantity,
            @RequestParam(value = "customerEmail", required = true) String customerEmail,
            @RequestParam(value = "poolId", required = true) final long poolId) {
        Customer customer = cs.findByEmail(customerEmail).orElseThrow(CustomerNotFoundException::new);
//        final Request c = rs.create(quantity, customer.getId(), poolId);
        return this.create(quantity,customer.getId(),poolId);
    }

    @RequestMapping("/requests/{id}")
    public ModelAndView requestDetail(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("requests/detail");
        long poolId = rs.findById(id).orElseThrow(RequestNotFoundException::new).getPoolId();
        mav.addObject("productId",po.findById(poolId).orElseThrow(PoolNotFoundException::new).getProductId());

        mav.addObject("request", rs.findById(id).orElseThrow(RequestNotFoundException::new));
        return mav;
    }
}
