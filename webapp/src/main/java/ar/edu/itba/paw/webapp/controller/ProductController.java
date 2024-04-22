package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.exception.CategoryNotFoundException;
import ar.edu.itba.paw.webapp.exception.CompanyNotFoundException;
import ar.edu.itba.paw.webapp.exception.ProductNotFoundException;
import ar.edu.itba.paw.webapp.utils.QueryHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private RequestService requestService;

    @Autowired
    private PoolService poolService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private CategoryService categoryService;

    @RequestMapping("/products")
    public ModelAndView listProducts(
            @RequestParam(value = "name", required = false) final String name,
            @RequestParam(value = "category_id", required = false) final Long categoryId,
            @RequestParam(value = "company_id", required = false) final Long companyId
    ) {
        final ModelAndView mav = new ModelAndView("products/list");

//        HashMap<String, Object> conditions = new HashMap<>();
        QueryHelper queryHelper = new QueryHelper();
        queryHelper.put("p.name", name);
        queryHelper.put("category_id", categoryId);
        queryHelper.put("company_id", companyId);

        mav.addObject("products", productService.findProducts(queryHelper.getConditions()));


//        mav.addObject("products", productService.findProducts(name));
//        if (categoryId != null) {
//            mav.addObject("products", productService.findProductsCat(categoryId));
//        }
        mav.addObject("companies", companyService.getAll());
        mav.addObject("categories", categoryService.getAll());

        return mav;
    }

    @RequestMapping("/products/{id}")
    public ModelAndView detailProduct(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("products/detail");
        mav.addObject("product", productService.findById(id).orElseThrow(ProductNotFoundException::new));

        List<Pool> pools = poolService.getPools(id);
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

    @RequestMapping("/products/create")
    public ModelAndView createProduct() {
        final ModelAndView mav = new ModelAndView("products/create");
        mav.addObject("companies", companyService.getAll());
        mav.addObject("categories", categoryService.getAll());
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, path = "/products/create")
    public ModelAndView createProduct(
            @RequestParam("company_id") final long companyId,
            @RequestParam("name") final String name,
            @RequestParam("description") final String description,
            @RequestParam("price") final double price,
            @RequestParam("image") final MultipartFile image,
            @RequestParam("category_id") final long categoryId,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        final Company company = companyService.findById(companyId).orElseThrow(CompanyNotFoundException::new);
        final Image productImage = imageService.create(image.getBytes());
        final Category category = categoryService.findById(categoryId).orElseThrow(CategoryNotFoundException::new);
        final Product product = productService.create(name, description, price, company.getId(), productImage.getId(), category.getId());

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("El producto se creó correctamente")}
        );

        return new ModelAndView("redirect:/products/" + product.getId());
    }

    @RequestMapping(method = RequestMethod.POST, path = "/products/{id}/pools/create")
    public ModelAndView createPoolForProduct(
            @PathVariable("id") final long productId,
            @RequestParam("min_quantity") final long minQuantity,
            RedirectAttributes redirectAttributes
    ) {
        productService.findById(productId).orElseThrow(ProductNotFoundException::new);
        poolService.create(minQuantity, productId);

        redirectAttributes.addFlashAttribute(
                "messages",
                new Message[]{Message.success("La pool se creó correctamente")}
        );

        return new ModelAndView("redirect:/products/" + productId);
    }

}