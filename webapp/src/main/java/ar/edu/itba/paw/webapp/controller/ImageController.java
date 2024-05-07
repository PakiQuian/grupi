package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import ar.edu.itba.paw.webapp.exception.ImageNotFoundException;

@Controller
public class ImageController extends BaseController {

    private final ImageService imageService;

    @Autowired
    public ImageController(final UserService userService, final ImageService imageService) {
        super(userService);
        this.imageService = imageService;
    }

    @RequestMapping(value = "/images/{id}", produces = {"image/jpg", "image/jpeg", "image/png"})
    public @ResponseBody byte[] getImage(@PathVariable("id") final int id) {
        return imageService.findById(id).orElseThrow(ImageNotFoundException::new).getBytes();
    }

}
