package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.models.db.Document;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Optional;

public class AllowedMimeTypesValidator implements ConstraintValidator<AllowedMimeTypes, Integer> {

    @Autowired
    private DocumentService documentService;

    private String[] allowedTypes;

    @Override
    public void initialize(AllowedMimeTypes constraintAnnotation) {
        this.allowedTypes = constraintAnnotation.allowedTypes();
    }

    @Override
    public boolean isValid(Integer documentId, ConstraintValidatorContext constraintValidatorContext) {
        if (documentId == null)
            return false;
        if (allowedTypes == null || allowedTypes.length == 0)
            return true;

        Optional<Document> document = documentService.findById(documentId);
        if (document.isEmpty())
            return false;

        String fileType = document.get().getFileType();
        return Arrays.asList(allowedTypes).contains(fileType);
    }

}

