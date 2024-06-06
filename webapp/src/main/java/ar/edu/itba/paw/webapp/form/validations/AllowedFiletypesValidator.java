package ar.edu.itba.paw.webapp.form.validations;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;

public class AllowedFiletypesValidator implements ConstraintValidator<AllowedFiletypes, MultipartFile> {

    private boolean optional;
    private String[] filetypes;

    @Override
    public void initialize(AllowedFiletypes constraintAnnotation) {
         this.optional = constraintAnnotation.optional();
        this.filetypes = constraintAnnotation.filetypes();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext constraintValidatorContext) {
        if (optional && file.isEmpty())
            return true;
        return Arrays.stream(filetypes).anyMatch(filetype -> filetype.equals(file.getContentType()));
    }

}

