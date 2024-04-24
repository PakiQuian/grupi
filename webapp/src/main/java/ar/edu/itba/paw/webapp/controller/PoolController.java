package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.*;

import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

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
    @Autowired
    ServletContext servletContext;
    @Autowired
    HttpServletRequest request;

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



    private long getRequestsCount(Pool pool) {
       return requestService.getRequests(pool.getId()).stream().mapToLong(Request::getQuantity).sum();
    }

    @RequestMapping(method = RequestMethod.GET, path = "/pools/requests/{id}/edit")
    public ModelAndView editRequestForPool(
            @PathVariable("id") final long requestId,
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
            @PathVariable("id") final long requestId,
            @RequestParam("quantity") final long quantity,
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

         emailService.sendOrderEmailAsync(locale, params, product, pool, customerService.findById(req.getCustomerId()).orElseThrow(CustomerNotFoundException::new), req, constructBaseUrl());
        if(pool.getMinQuantity() <= getRequestsCount(pool)){
            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, constructBaseUrl());
        }
        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La solicitud se actualizó correctamente")}
        );
        return new ModelAndView("redirect:/pools?product_id=" + productId);
    }


    @RequestMapping(method = RequestMethod.POST, path = "/pools/requests/{id}/cancel")
    public ModelAndView cancelRequestForPool(
            @PathVariable("id") final long requestId,
            RedirectAttributes redirectAttributes
    ){
        final Request req = requestService.findById(requestId).orElseThrow(RequestNotFoundException::new);
        Pool pool = poolService.findById(req.getPoolId()).orElseThrow(PoolNotFoundException::new);
        Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        requestService.delete(requestId);
        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");
        params.put("edited", false);
        emailService.sendOrderEmailAsync(locale, params, product, pool, customerService.findById(req.getCustomerId()).orElseThrow(CustomerNotFoundException::new), req, constructBaseUrl());        redirectAttributes.addFlashAttribute(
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
            @PathVariable("id") final long poolId,
            @RequestParam("quantity") final long quantity,
            @RequestParam("email") final String customerEmail,
            RedirectAttributes redirectAttributes
    ) {
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        final Customer customer = customerService.findByEmail(customerEmail).orElseGet(() -> customerService.create(customerEmail, ""));
        final Request newRequest =  requestService.create(quantity, customer.getId(), poolId);

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");
        emailService.sendOrderEmailAsync(locale, params, product, pool, customer, newRequest, constructBaseUrl());
        if(pool.getMinQuantity() <= getRequestsCount(pool)){
            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, constructBaseUrl());
        }
        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La solicitud se creó correctamente")}
        );
        return new ModelAndView("redirect:/products/" + pool.getProductId());
    }

}