package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CompanyService;
import ar.edu.itba.paw.interfaces.ProductService;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Customer;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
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
public class ProductController {
    @Autowired
    private ProductService pr;

    @Autowired
    private CompanyService cm;

    @RequestMapping("/product")
    public ModelAndView createForm() {
        return new ModelAndView("products/create_form");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/product/create")
    public ModelAndView create(@RequestParam(value = "name", required = true) final String name,
                               @RequestParam(value = "name", required = true) final String description,
                               @RequestParam(value = "price", required = true) final double price,
                               @RequestParam(value = "companyId", required = true) final long companyId) {
        final Product c = pr.create(name,description,price,companyId);
        return new ModelAndView("redirect:/product/" + c.getId());
    }

    @RequestMapping("/product/{id}")
    public ModelAndView productDetail(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("products/detail");
        mav.addObject("product", pr.findById(id).orElseThrow(ProductNotFoundException::new));
        return mav;
    }

    @RequestMapping("/products/search")
    public ModelAndView search() {
        final ModelAndView mav = new ModelAndView("products/search");
        List<Product> products = pr.getProducts();
        Map<Long, String> companies = new HashMap<>();
        for (Product product : products) {
            companies.put(product.getCompanyId(), cm.findById(product.getCompanyId()).orElseThrow(CompanyNotFoundException::new).getName());
        }

        mav.addObject("products", products);
        mav.addObject("companies", companies);
        return mav;
    }


}
