package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.form.CompanyForm;
import ar.edu.itba.paw.webapp.form.PoolForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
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
    public ModelAndView createPool(@ModelAttribute("pool_form") final PoolForm form) {
        final ModelAndView mav = new ModelAndView("pools/create");
        mav.addObject("products", productService.findProducts(null));
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/create")
    public ModelAndView createPool(
            @Valid @ModelAttribute("pool_form") final PoolForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {
        if (errors.hasErrors()) {
            return createPool(form);
        }

        final Pool pool = poolService.create(
                form.getMinQuantity(),
                form.getProductId()
        );

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La pool se creó correctamente")}
        );
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequestForPool(
            @PathVariable("id") final long poolId,
            @RequestParam("quantity") final long quantity,
            @RequestParam("email") final String customerEmail,
            RedirectAttributes redirectAttributes
    ) {
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("Funcionalidad no implementada")});
        return new ModelAndView("redirect:/pools/" + poolId);

//        final Customer customer = customerService.findByEmail(customerEmail).orElseGet(() -> customerService.create(customerEmail, ""));
//        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
//        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
//        requestService.create(quantity, customer.getId(), poolId);
//
//        double price = product.getPrice();
//        double total = price * quantity;
//
//        new Thread(() -> {
//            try {
//                Map<String, Object> params = new HashMap<>();
//
//                params.put("quantity", quantity);
//                params.put("name", product.getName());
//                params.put("price", price);
//                params.put("total", total);
//
//                Locale locale = new Locale("es");
//                emailService.sendOrderEmail(customerEmail, locale, params);
//            } catch (Exception e) {
//                // Handle exception appropriately, e.g., logging
//                e.printStackTrace();
//            }
//        }).start();
//
//        redirectAttributes.addFlashAttribute(
//                "messages",
//                new Message[]{Message.success("La solicitud se creó correctamente")}
//        );
//        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }


}