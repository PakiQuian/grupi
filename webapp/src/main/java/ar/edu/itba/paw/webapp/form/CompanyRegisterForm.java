package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.form.validations.AllowedFiletypes;
import ar.edu.itba.paw.webapp.form.validations.AllowedSize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.IOException;

public class CompanyRegisterForm extends UserRegisterForm {

    private static final Logger LOGGER = LoggerFactory.getLogger(CompanyRegisterForm.class);

    @Size(min = 1, max = 30)
    private String companyName;

    @Size(min = 1, max = 100)
    private String companyAddress;

    @Email
    @Size(min = 1, max = 30)
    private String companyEmail;

    @Pattern(regexp = "\\d{10}")
    @Size(min = 1, max = 15)
    private String companyPhone;

    @Pattern(regexp = "\\d{22}")
    @Size(min = 1, max = 22)
    private String cbu;

    @NotNull
    @AllowedSize
    @AllowedFiletypes
    private MultipartFile companyImage;

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(final String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(final String email) {
        this.companyEmail = email;
    }

    public String getCompanyPhone() {
        return companyPhone;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public String getCbu() {
        return cbu;
    }

    public void setCbu(final String cbu) {
        this.cbu = cbu;
    }

    public MultipartFile getCompanyImage() {
        return companyImage;
    }

    public byte[] getCompanyImageBytes() {
        try {
            return companyImage.getBytes();
        } catch (IOException e) {
            LOGGER.error("Error getting company image bytes");
            return null;
        }
    }

    public void setCompanyImage(final MultipartFile image) {
        this.companyImage = image;
    }

}
