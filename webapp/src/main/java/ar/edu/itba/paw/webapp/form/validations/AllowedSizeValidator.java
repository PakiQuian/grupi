package ar.edu.itba.paw.webapp.form.validations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class AllowedSizeValidator implements ConstraintValidator<AllowedSize, MultipartFile> {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Autowired
    private Environment environment;

    @Override
    public void initialize(AllowedSize constraintAnnotation) {
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext constraintValidatorContext) {
        return file.getSize() < MAX_FILE_SIZE;
    }

}
