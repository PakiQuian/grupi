package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.webapp.form.RegisterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;

@Controller
public class IndexController extends BaseController {

    @Autowired
    private PoolService poolService;

    @Autowired
    private RequestService requestService;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private LocationService locationService;

    @Autowired
    private ProductService productService;
    // TODO: revisar! esto no debería ser así ni estar acá (de aca a constructBaseUrl)
    @Autowired
    private ServletContext servletContext;

    @Autowired
    private HttpServletRequest servletRequest;
    private String constructBaseUrl() {
        StringBuffer url = servletRequest.getRequestURL();
        String uri = servletRequest.getRequestURI();
        String host = url.substring(0, url.indexOf(uri));
        String base = servletContext.getContextPath();
        return host + base;
    }
    @RequestMapping("/")
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("index/home");

        List<Pool> pools = poolService.getPools();
        Map<Integer, Long> requestsCounts = requestService.getRequestsCounts(pools);
        List<Category> categories = categoryService.getAll();

        mav.addObject("pools", pools);
        mav.addObject("requestsCounts", requestsCounts);
        mav.addObject("categories", categories);

        return mav;
    }

    @RequestMapping("/login")
    public ModelAndView login() {
        return new ModelAndView("index/login");
    }

    @RequestMapping("/register")
    public ModelAndView register(@ModelAttribute("register_form") final RegisterForm form){
        ModelAndView mav = new ModelAndView("index/register");
        mav.addObject("locations", locationService.getAll());
        return mav;
    }

    @RequestMapping(path = "/register", method = RequestMethod.POST)
    public ModelAndView register(
            @Valid @ModelAttribute("register_form") final RegisterForm form,
            final BindingResult errors,
            RedirectAttributes redirectAttributes
    ) {

        if (errors.hasErrors()) {
            return register(form);
        }
        if (!form.getPassword().equals(form.getPasswordConfirmation())) {
            errors.rejectValue("passwordConfirmation", "passwordsDoNotMatch");
            return register(form);
        }

        userService.create(
                form.getEmail(),
                form.getPassword(),
                form.getFirstName(),
                form.getLastName(),
                null,
                form.getLocationId()
        );

        Locale locale = new Locale("es");
        emailService.sendWelcomeEmailAsync(form.getEmail(), locale, constructBaseUrl());
        redirectAttributes.addFlashAttribute("messages", new Message[]{Message.success("successfull_register")});
        return new ModelAndView("redirect:/login");
    }

    @RequestMapping("/profile")
    public ModelAndView profile() {
        ModelAndView mav = new ModelAndView("index/profile");
        if(getAuthUser().getCompanyId()!=null){
            List<Pool> list =  poolService.getPoolsFromCompany(getAuthUser().getCompanyId());
            Map<Integer, Long> requestsCounts = requestService.getRequestsCounts(list);
            List<Product> products = productService.getProductsByCompany(getAuthUser().getCompanyId());
            mav.addObject("products", products);
            mav.addObject("pools", list);
            mav.addObject("requestsCounts", requestsCounts);
            return mav;

        }
        List<Request> req = requestService.getRequestsByUser(getAuthUser().getId());
        if(req==null){
            return mav;
        }
        List<Pool> list = req.stream().map(Request::getPool).toList();
        Map<Integer, Long> requestsCounts = requestService.getRequestsCounts(list);
        mav.addObject("locations", locationService.getAll());
        mav.addObject("requests", req);
        mav.addObject("requestsCounts", requestsCounts);
        return mav;
    }

    @RequestMapping(method = RequestMethod.POST, value ="/profile/edit")
    public ModelAndView editProfile(
            @RequestParam("first_name") final String firstName,
            @RequestParam("last_name") final String lastName,
            @RequestParam("prefered_location") final Integer locationId
    ) {
        userService.editUser(getAuthUser().getId(), firstName, lastName, locationId);
        return new ModelAndView("redirect:/profile");
    }


    @RequestMapping("/change_password")
    public ModelAndView changePassword() {
        return new ModelAndView("index/change_password");
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_password")
    public ModelAndView changePassword(
            @RequestParam("old_password") final String oldPassword,
            @RequestParam("new_password") final String newPassword,
            RedirectAttributes redirectAttributes
    ) {
        final User user = getAuthUser();
        if (!userService.changePassword(user.getId(), oldPassword, newPassword)) {
            redirectAttributes.addFlashAttribute("messages", new Message[]{Message.error("wrong_password")});
            return new ModelAndView("redirect:/change_password");
        }
        return new ModelAndView("redirect:/profile");
    }

    // TODO: arreglar 404
//    @RequestMapping(value = "/{otherPath:[a-zA-Z0-9]+}", method = RequestMethod.GET)
//    public ModelAndView showError() throws PageNotFoundException {
//        throw new PageNotFoundException();
//    }

}
