package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.form.PoolForm;
import ar.edu.itba.paw.webapp.exception.*;

import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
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
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Controller
public class PoolController {

    @Autowired
    private PoolService poolService;

    @Autowired
    private UserService userService;

    @Autowired
    private RequestService requestService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ServletContext servletContext;

    @Autowired
    private HttpServletRequest request;

    @RequestMapping("/pools")
    public ModelAndView listPools(@RequestParam(value = "product_id", required = false) final Integer productId) {
        final ModelAndView mav = new ModelAndView("pools/list");

        List<Pool> pools = productId != null ? poolService.getPools(productId) : poolService.getPools();
        Map<Integer, Long> requestsCounts = new HashMap<>();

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
        mav.addObject("products", productService.findProducts((HashMap<String, Object>)null));

        return mav;
    }

    @RequestMapping("/pools/create")
    public ModelAndView createPool(@ModelAttribute("pool_form") final PoolForm form) {
        final ModelAndView mav = new ModelAndView("pools/create");
        mav.addObject("products", productService.findProducts((HashMap<String, Object>) null));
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

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("La pool se creó correctamente")});
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

    @RequestMapping("/pools/{id}/edit")
    public ModelAndView editPool(@PathVariable("id") final int id) {
        final ModelAndView mav = new ModelAndView("pools/edit");
        mav.addObject("pool", poolService.findById(id).orElseThrow(PoolNotFoundException::new));
        return mav;
    }

    // TODO: PASAR A FORMS
    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/edit")
    public ModelAndView editPool(
            @PathVariable("id") final int id,
            @RequestParam("min_quantity") final int minQuantity,
            RedirectAttributes redirectAttributes
    ) {
        poolService.edit(id, minQuantity);
        Pool pool = poolService.findById(id).orElseThrow(PoolNotFoundException::new);

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("La pool se actualizó correctamente")});
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }






    // TODO: revisar! esto no debería ser así ni estar acá
    private long getRequestsCount(Pool pool) {
       return requestService.getRequests(pool.getId()).stream().mapToLong(Request::getQuantity).sum();
    }

    @RequestMapping(method = RequestMethod.GET, path = "/pools/requests/{id}/edit")
    public ModelAndView editRequestForPool(
            @PathVariable("id") final int requestId,
            RedirectAttributes redirectAttributes
    ){
        final Request request = requestService.findById(requestId).orElseThrow(RequestNotFoundException::new);
        Pool pool = poolService.findById(request.getPoolId()).orElseThrow(PoolNotFoundException::new);
        Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        ModelAndView mav = new ModelAndView("pools/editRequest");
        mav.addObject("request", request);
        mav.addObject("name", product.getName());
        mav.addObject("quantity", request.getQuantity());
        mav.addObject("price", product.getPrice());
        mav.addObject("total", product.getPrice() * request.getQuantity());
        mav.addObject("image", product.getImageId());
        mav.addObject("maxQuantity", pool.getMinQuantity() - getRequestsCount(pool) + request.getQuantity());


        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/pools/requests/{id}/update")
    public ModelAndView updateRequestForPool(
            @PathVariable("id") final int requestId,
            @RequestParam("quantity") final int quantity,
            RedirectAttributes redirectAttributes
    ){
        final Request req = requestService.findById(requestId).orElseThrow(RequestNotFoundException::new);
        Pool pool = poolService.findById(req.getPoolId()).orElseThrow(PoolNotFoundException::new);
        Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        long productId = product.getId();

        req.setQuantity(quantity);
        requestService.update(req.getId(), req.getQuantity());

        Map<String, Object> params = new HashMap<>();
        params.put("edited", true);
        Locale locale = new Locale("es");

         emailService.sendOrderEmailAsync(locale, params, product, pool, userService.findById(req.getUserId()).orElseThrow(UserNotFoundException::new), req, constructBaseUrl());
        if(pool.getMinQuantity() <= getRequestsCount(pool)){
            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, constructBaseUrl());
        }
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("La solicitud se actualizó correctamente")});
        return new ModelAndView("redirect:/pools?product_id=" + productId);
    }


    @RequestMapping(method = RequestMethod.POST, path = "/pools/requests/{id}/cancel")
    public ModelAndView cancelRequestForPool(
            @PathVariable("id") final int requestId,
            RedirectAttributes redirectAttributes
    ){
        final Request req = requestService.findById(requestId).orElseThrow(RequestNotFoundException::new);
        Pool pool = poolService.findById(req.getPoolId()).orElseThrow(PoolNotFoundException::new);
        Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        requestService.delete(requestId);
        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");
        params.put("edited", false);
        emailService.sendOrderEmailAsync(locale, params, product, pool, userService.findById(req.getUserId()).orElseThrow(UserNotFoundException::new), req, constructBaseUrl());        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La solicitud se canceló correctamente")}
        );
        return new ModelAndView("redirect:/pools");
    }


    private String constructBaseUrl() {
        StringBuffer url = request.getRequestURL();
        String uri = request.getRequestURI();
        String host = url.substring(0, url.indexOf(uri));
        String base = servletContext.getContextPath();
        return host + base;
    }
    @RequestMapping(method = RequestMethod.POST, path = "/pools/{id}/requests/create")
    public ModelAndView createRequestForPool(
            @PathVariable("id") final int poolId,
            @RequestParam("quantity") final int quantity,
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


//    TODO: Reviser tema mail porque esto deberia cambiar

//        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
//        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
//        final User customer = userService.findByEmail(customerEmail).orElseGet(() -> userService.create(customerEmail, ""));
//        final Request newRequest =  requestService.create(quantity, customer.getId(), poolId);
//
//        Map<String, Object> params = new HashMap<>();
//        Locale locale = new Locale("es");
//        emailService.sendOrderEmailAsync(locale, params, product, pool, user, newRequest, constructBaseUrl());
//        if(pool.getMinQuantity() <= getRequestsCount(pool)){
//            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, constructBaseUrl());
//        }
//        redirectAttributes.addFlashAttribute(
//                "messages",
//                new Message[]{Message.success("La solicitud se creó correctamente")}
//        );
//        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

}