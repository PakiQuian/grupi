package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;

import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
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
import java.util.concurrent.CompletableFuture;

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

    @RequestMapping("/pools/create")
    public ModelAndView createPool() {
        final ModelAndView mav = new ModelAndView("pools/create");
        mav.addObject("products", productService.findProducts(null));
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path ="/pools/create")
    public ModelAndView createPool(
            @RequestParam("product_id") final long productId,
            @RequestParam("min_quantity") final long minQuantity,
            RedirectAttributes redirectAttributes
    ) {
        productService.findById(productId).orElseThrow(ProductNotFoundException::new);
        poolService.create(minQuantity, productId);

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La pool se creó correctamente")}
        );
        return new ModelAndView("redirect:/pools");
    }

    public CompletableFuture<Void> sendOrderEmailAsync(final String customerEmail, final Locale locale, final Map<String, Object> params) {
        try {
            emailService.sendOrderEmail(customerEmail, locale, params);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return CompletableFuture.completedFuture(null);
    }
    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequestForPool(
            @PathVariable("id") final long poolId,
            @RequestParam("quantity") final long quantity,
            @RequestParam("email") final String customerEmail,
            RedirectAttributes redirectAttributes
    ) {
        final Customer customer = customerService.findByEmail(customerEmail).orElseGet(() -> customerService.create(customerEmail, ""));
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        requestService.create(quantity, customer.getId(), poolId);

        double price = product.getPrice();
        double total = price * quantity;

        Map<String, Object> params = new HashMap<>();
        params.put("quantity", quantity);
        params.put("name", product.getName());
        params.put("price", price);
        params.put("total", total);

        Locale locale = new Locale("es");

        CompletableFuture.supplyAsync(() -> sendOrderEmailAsync(customerEmail, locale, params));

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La solicitud se creó correctamente")}
        );
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

}