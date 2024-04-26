package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.PoolNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.exception.RequestNotFoundException;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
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
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
public class RequestController extends BaseController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PoolService poolService;

    @Autowired
    private RequestService requestService;

    @Autowired
    private EmailService emailService;

    // TODO: revisar! esto no debería ser así ni estar acá (de aca a constructBaseUrl)
    @Autowired
    private ServletContext servletContext;

    @Autowired
    private HttpServletRequest servletRequest;

    private long getRequestsCount(Pool pool) {
        return requestService.getRequests(pool.getId()).stream().mapToLong(Request::getQuantity).sum();
    }

    private String constructBaseUrl() {
        StringBuffer url = servletRequest.getRequestURL();
        String uri = servletRequest.getRequestURI();
        String host = url.substring(0, url.indexOf(uri));
        String base = servletContext.getContextPath();
        return host + base;
    }

    @RequestMapping("/requests/{id}/edit")
    public ModelAndView editRequest(@PathVariable("id") final int id) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final Pool pool = poolService.findById(request.getPoolId()).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);
        final ModelAndView mav = new ModelAndView("requests/edit");

//        mav.addObject("request", request);
//        mav.addObject("name", product.getName());
//        mav.addObject("quantity", request.getQuantity());
//        mav.addObject("price", product.getPrice());
//        mav.addObject("total", product.getPrice() * request.getQuantity());
//        mav.addObject("image", product.getImageId());
//        mav.addObject("requestCount", pool.getMinQuantity() - getRequestsCount(pool) + request.getQuantity());
        mav.addObject("requestCount", getRequestsCount(pool));
        mav.addObject("request", request);
        mav.addObject("product", product);
        mav.addObject("pool", pool);


        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/edit")
    public ModelAndView editRequest(
            @PathVariable("id") final int id,
            @RequestParam("quantity") final int quantity,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final User user = userService.findById(request.getUserId()).orElseThrow(UserNotFoundException::new);
        final Pool pool = poolService.findById(request.getPoolId()).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);

        requestService.edit(id, quantity);

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");
        params.put("edited", true);

        emailService.sendOrderEmailAsync(locale, params, product, pool, user, request, constructBaseUrl());
        if (pool.getMinQuantity() <= getRequestsCount(pool)) {
            emailService.sendCompletePoolEmailAsync(locale, params, product, pool, constructBaseUrl());
        }

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("La solicitud se actualizó correctamente")});
        return new ModelAndView("redirect:/pools");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/requests/{id}/delete")
    public ModelAndView cancelRequestForPool(
            @PathVariable("id") final int id,
            RedirectAttributes redirectAttributes
    ) {
        final Request request = requestService.findById(id).orElseThrow(RequestNotFoundException::new);
        final User user = userService.findById(request.getUserId()).orElseThrow(UserNotFoundException::new);
        final Pool pool = poolService.findById(request.getPoolId()).orElseThrow(PoolNotFoundException::new);
        final Product product = productService.findById(pool.getProductId()).orElseThrow(ProductNotFoundException::new);

        requestService.delete(id);

        Map<String, Object> params = new HashMap<>();
        Locale locale = new Locale("es");
        params.put("edited", false);

        emailService.sendOrderEmailAsync(locale, params, product, pool, user, request, constructBaseUrl());

        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("La solicitud se canceló correctamente")});
        return new ModelAndView("redirect:/pools");
    }

}
