package ar.edu.itba.paw.webapp.form.validations;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;

public class OnlyPicturesValidator implements ConstraintValidator<OnlyPictures, MultipartFile> {

    private boolean optional;

    @Override
    public void initialize(OnlyPictures constraintAnnotation) {
         this.optional = constraintAnnotation.optional();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext constraintValidatorContext) {
        if (optional && file.isEmpty())
            return true;
        return Arrays.asList("image/jpeg", "image/jpg", "image/png").contains(file.getContentType());
    }

}

