package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CustomerService;
import ar.edu.itba.paw.interfaces.PoolService;

import ar.edu.itba.paw.interfaces.RequestService;
import ar.edu.itba.paw.models.Customer;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PoolController {

    @Autowired
    PoolService poolService;

    @Autowired
    CustomerService customerService;

    @Autowired
    RequestService requestService;

    @RequestMapping("/pools")
    public ModelAndView listPools() {
        final ModelAndView mav = new ModelAndView("pools/list");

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

    @RequestMapping("/pools/{id}/requests/create")
    public ModelAndView createRequest(@PathVariable("id") final long poolId) {
        final ModelAndView mav = new ModelAndView("pools/create");
        mav.addObject("pool", poolService.findById(poolId).orElseThrow(PoolNotFoundException::new));
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequest(
            @PathVariable("id") final long poolId,
            @RequestParam(value = "quantity") final long quantity,
            @RequestParam(value = "email") final String customerEmail) {
        final Customer customer = customerService.findByEmail(customerEmail).orElseGet(() -> customerService.create(customerEmail, ""));
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
        requestService.create(quantity, customer.getId(), poolId);
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

}