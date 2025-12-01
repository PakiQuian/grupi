package ar.edu.itba.paw.webapp.form.validations;

import ar.edu.itba.paw.interfaces.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class DocumentIdExistsValidator implements ConstraintValidator<DocumentIdExists, Integer> {

    @Autowired
    private DocumentService documentService;

    @Override
    public void initialize(DocumentIdExists constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer documentId, ConstraintValidatorContext constraintValidatorContext) {
        if (documentId == null)
            return false;
        return documentService.findById(documentId).isPresent();
    }

}
