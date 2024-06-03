package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.webapp.exception.ImageNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.MimeType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;

@Controller
public class DocumentController extends BaseController {

    private final DocumentService documentService;

    @Autowired
    public DocumentController(final UserService userService, final DocumentService documentService) {
        super(userService);
        this.documentService = documentService;
    }

    @RequestMapping(path = "/images/{id}", method = RequestMethod.GET)
    public ResponseEntity<byte[]> getImage(@PathVariable("id") final int id, HttpServletResponse response) {
        final Document document = documentService.findById(id).orElseThrow(ImageNotFoundException::new);
        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"" + document.getName() + "\"")
                .contentType(MediaType.valueOf(document.getFileType()))
                .body(document.getBytes());
    }

}
