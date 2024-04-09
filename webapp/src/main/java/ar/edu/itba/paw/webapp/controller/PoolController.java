package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class PoolController {

    @Autowired
    PoolService poolService;

    @Autowired
    CustomerService customerService;

    @Autowired
    RequestService requestService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ProductService productService;

    @RequestMapping("/pools")
    public ModelAndView listPools(@RequestParam(value = "product_id", required = false) final Long productId) {
        final ModelAndView mav = new ModelAndView("pools/list");

        List<Pool> pools = productId != null ? poolService.getPools(productId) : poolService.getPools();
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
        mav.addObject("products", productService.findProducts(null));

        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequest(
            @PathVariable("id") final long poolId,
            @RequestParam(value = "quantity") final long quantity,
            @RequestParam(value = "email") final String customerEmail,
            RedirectAttributes redirectAttributes
    ) {
        final Customer customer = customerService.findByEmail(customerEmail).orElseGet(() -> customerService.create(customerEmail, ""));
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(PoolNotFoundException::new);
        requestService.create(quantity, customer.getId(), poolId);

        double price = product.getPrice();
        double total = price * quantity;
        new Thread(() -> {
            try {
                Map<String, Object> params = new HashMap<>();
                Locale locale = new Locale("es");
                params.put("quantity", quantity);
                String name = productService.findById(pool.getProductId()).get().getName();
                params.put("name", name);
                params.put("price", price);
                params.put("total", total);
                emailService.sendOrderEmail(customerEmail, locale, params);
            } catch (Exception e) {
                // Handle exception appropriately, e.g., logging
                e.printStackTrace();
            }
        }).start();

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("Request created successfully")}
        );
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }


}