package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PoolService;
import ar.edu.itba.paw.interfaces.ProductService;
import ar.edu.itba.paw.interfaces.RequestService;
import ar.edu.itba.paw.models.Customer;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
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
public class PoolController {
    @Autowired
    private PoolService po;
    @Autowired
    private RequestService rs;

    @Autowired
    private ProductService pr;

    @RequestMapping("/pool")
    public ModelAndView createForm() {
        return new ModelAndView("pools/create_form");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/create")
    public ModelAndView create(
            @RequestParam(value = "minQuantity", required = true) final long minQuantity,
            @RequestParam(value = "productId", required = true) final long productId) {
        final Pool c = po.create(minQuantity, productId);
        return new ModelAndView("redirect:/pools/" + c.getId());
    }

    @RequestMapping("/pools/{id}")
    public ModelAndView poolDetail(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("pools/detail");
        mav.addObject("pool", po.findById(id).orElseThrow(PoolNotFoundException::new));
        mav.addObject("requests", rs.getRequests(id));
        return mav;
    }

    @RequestMapping("/pools/search")
    public ModelAndView search() {
        final ModelAndView mav = new ModelAndView("pools/search");
        List<Pool> pools = po.getPools();
        Map<Long, String> products = new HashMap<>();
        for (Pool pool : pools) {
            products.put(pool.getProductId(), pr.findById(pool.getProductId())
                    .orElseThrow(ProductNotFoundException::new).getName());
        }

        mav.addObject("pools", pools);
        mav.addObject("products", products);
        return mav;
    }
}
