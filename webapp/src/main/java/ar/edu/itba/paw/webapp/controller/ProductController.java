package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.CompanyService;
import ar.edu.itba.paw.interfaces.ProductService;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ProductController {

    @Autowired
    private ProductService ps;

    @Autowired
    private CompanyService cs;

    @RequestMapping("/products")
    public ModelAndView productsList(
            @RequestParam(value = "name", required = false) final String name) {
        final ModelAndView mav = new ModelAndView("products/list");
        mav.addObject("products", ps.findProducts(name));
        return mav;
    }

    @RequestMapping("/products/{id}")
    public ModelAndView productDetail(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("products/detail");
        mav.addObject("product", ps.findById(id).orElseThrow(ProductNotFoundException::new));
        return mav;
    }

    @RequestMapping("/products/create")
    public ModelAndView createProduct() {
        return new ModelAndView("products/create");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/products/create")
    public ModelAndView createProductPost(
            @RequestParam(value = "company_name", required = true) final String companyName,
            @RequestParam(value = "name", required = true) final String name,
            @RequestParam(value = "description", required = true) final String description,
            @RequestParam(value = "price", required = true) final double price) {
        final Company company = cs.findByName(companyName).orElseGet(() -> cs.create(companyName));
        final Product product = ps.create(name, description, price, company.getId());
        return new ModelAndView("redirect:/products/" + product.getId());
    }

    // @RequestMapping("/products/search")
    // public ModelAndView search() {
    // final ModelAndView mav = new ModelAndView("products/search");
    // List<Product> products = pr.findProducts();
    // Map<Long, String> companies = new HashMap<>();
    // for (Product product : products) {
    // companies.put(product.getCompanyId(),
    // cm.findById(product.getCompanyId())
    // .orElseThrow(CompanyNotFoundException::new).getName());
    // }
    //
    // mav.addObject("products", products);
    // mav.addObject("companies", companies);
    // return mav;
    // }
}
