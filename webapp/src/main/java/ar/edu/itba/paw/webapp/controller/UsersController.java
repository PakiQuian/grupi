package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class UsersController {

    @Autowired
    private UserService us;

    // La primera view a encontrarse será la página de registro de usuarios
    @RequestMapping("/")
    public ModelAndView registerForm() {
        return new ModelAndView("users/register_form");
    }

    @RequestMapping(method = RequestMethod.POST, path = "/register")
    public ModelAndView register(@RequestParam("username") final String username) {
        final User user = us.create(username);
        return new ModelAndView("redirect:/" + user.getId());
    }

    @RequestMapping("/{id:\\d+}")
    public ModelAndView userProfile(@PathVariable("id") final long id) {
        final ModelAndView mav = new ModelAndView("users/profile");
        mav.addObject("user", us.findById(id).orElseThrow(UserNotFoundException::new));
        return mav;
    }
}
