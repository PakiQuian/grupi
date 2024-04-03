package ar.edu.itba.paw.webapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.interfaces.PoolService;

@Controller
public class IndexController {

    @Autowired
    private PoolService ps;

    @RequestMapping("/")
    public ModelAndView home() {
        final ModelAndView mav = new ModelAndView("index/home");
        mav.addObject("pools", ps.getPools());
        return mav;
    }
}
