package ar.edu.itba.paw.webapp.form.validations;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;

public class OnlyPicturesValidator implements ConstraintValidator<OnlyPictures, MultipartFile> {

    @Override
    public void initialize(OnlyPictures constraintAnnotation) {
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext constraintValidatorContext) {
        return Arrays.asList("image/jpeg", "image/jpg", "image/png").contains(file.getContentType());
    }

}

