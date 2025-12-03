package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.models.db.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);
    private static final int MULTIPART_MODE = MimeMessageHelper.MULTIPART_MODE_RELATED;
    private static final String ENCODING = StandardCharsets.UTF_8.name();
    private static final String FROM = "groupbysharing@gmail.com";

    private final JavaMailSender javaMailSender;
    private final SpringTemplateEngine templateEngine;
    private final MessageSource messageSource;

    @Qualifier("basePath")
    private final String basePath;

    @Qualifier("baseLogoPath")
    private final String baseLogoPath;

    @Qualifier("frontendBasePath")
    private final String frontendBasePath;

    @Autowired
    public EmailServiceImpl(
            final JavaMailSender javaMailSender,
            final SpringTemplateEngine templateEngine,
            final MessageSource messageSource,
            final String basePath,
            final String baseLogoPath,
            final String frontendBasePath
    ) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
        this.messageSource = messageSource;
        this.basePath = basePath;
        this.baseLogoPath = baseLogoPath;
        this.frontendBasePath = frontendBasePath;
    }

    @Async
    @Override
    public void sendUserRegisterEmail(final User to, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("username", to.getFirstName());
        mailVariables.put("token", to.getValidationToken());
        mailVariables.put("tokenDisplay", extractTokenCode(to.getValidationToken()));
        final String subject = messageSource.getMessage("email.register.subject", null, locale);
        sendEmail(to.getEmail(), subject, "userRegister.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendUserPasswordResetEmail(final User to, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("token", to.getPasswordToken());
        mailVariables.put("tokenDisplay", extractTokenCode(to.getPasswordToken()));
        mailVariables.put("userId", to.getId());
        mailVariables.put("resetPasswordLink", buildResetPasswordLink(to));
        final String subject = messageSource.getMessage("email.password.reset.subject", null, locale);
        sendEmail(to.getEmail(), subject, "userPasswordReset.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendCompanyRegisterEmail(final Company to, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("companyId", to.getId());
        mailVariables.put("companyName", to.getName());

        final String subject = messageSource.getMessage("email.register.company.subject", null, locale);
        sendEmail(to.getOwner().getEmail(), subject, "companyRegister.html", mailVariables, locale);

        final String adminSubject = messageSource.getMessage("email.register.company.admin.subject", null, locale);
        sendEmail(FROM, adminSubject, "companyRegisterAdmin.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendValidationTokenEmail(final User to, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("username", to.getFirstName());
        mailVariables.put("token", to.getValidationToken());
        mailVariables.put("tokenDisplay", extractTokenCode(to.getValidationToken()));
        final String subject = messageSource.getMessage("email.validation.token.subject", null, locale);
        sendEmail(to.getEmail(), subject, "validationToken.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendRequestMadeEmail(final Request request, final Locale locale) {
        final Map<String, Object> mailVariables = getRequestMailVariables(request, locale);
        final String subject = messageSource.getMessage("email.request.made.subject", null, locale);
        sendEmail(request.getUser().getEmail(), subject, "requestMade.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendRequestDeletedEmail(final Request request, final Locale locale) {
        final Map<String, Object> mailVariables = getRequestMailVariables(request, locale);
        final String subject = messageSource.getMessage("email.request.deleted.subject", null, locale);
        sendEmail(request.getUser().getEmail(), subject, "requestDeleted.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendRequestAcceptedEmail(final Request request, final Locale locale) {
        final Map<String, Object> mailVariables = getRequestMailVariables(request, locale);
        final String subject = messageSource.getMessage("email.request.accepted.subject", null, locale);
        sendEmail(request.getUser().getEmail(), subject, "requestAccepted.html", mailVariables, locale);

        if (request.getPool().getAcceptedRequestsSum() < request.getPool().getMinQuantity() &&
                request.getPool().getAcceptedRequestsSum() + request.getQuantity() >= request.getPool().getMinQuantity()) {
            sendPoolFullEmail(request.getPool(), locale);
        }
    }

    @Async
    @Override
    public void sendRequestRejectedEmail(final Request request, final Locale locale) {
        final Map<String, Object> mailVariables = getRequestMailVariables(request, locale);
        final String subject = messageSource.getMessage("email.request.rejected.subject", null, locale);
        sendEmail(request.getUser().getEmail(), subject, "requestRejected.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendRequestDeliveredEmail(final Request request, final Locale locale) {
        final Map<String, Object> mailVariables = getRequestMailVariables(request, locale);
        final String subject = messageSource.getMessage("email.request.delivered.subject", null, locale);
        sendEmail(request.getUser().getEmail(), subject, "requestDelivered.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendPoolFullEmail(final Pool pool, final Locale locale) {
        final Map<String, Object> mailVariables = getPoolMailVariables(pool, locale);
        final String[] bcc = pool.getRequests().stream().map(request -> request.getUser().getEmail()).toArray(String[]::new);
        final String subject = messageSource.getMessage("email.pool.full.subject", null, locale);
        sendEmail(pool.getProduct().getCompany().getOwner().getEmail(), bcc, subject, "poolFull.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendPoolStartsDeliveringEmail(final Pool pool, final Locale locale) {
        final Map<String, Object> mailVariables = getPoolMailVariables(pool, locale);
        final String[] bcc = pool.getRequests().stream().map(request -> request.getUser().getEmail()).toArray(String[]::new);
        final String subject = messageSource.getMessage("email.pool.delivering.subject", null, locale);
        sendEmail(pool.getProduct().getCompany().getOwner().getEmail(), bcc, subject, "poolStartsDelivering.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendPoolFinishedEmail(final Pool pool, final Locale locale) {
        final Map<String, Object> mailVariables = getPoolMailVariables(pool, locale);
        final String[] bcc = pool.getRequests().stream().map(request -> request.getUser().getEmail()).toArray(String[]::new);
        final String subject = messageSource.getMessage("email.pool.finished.subject", null, locale);
        sendEmail(pool.getProduct().getCompany().getOwner().getEmail(), bcc, subject, "poolFinished.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendPoolCancelledEmail(final Pool pool, final Locale locale) {
        final Map<String, Object> mailVariables = getPoolMailVariables(pool, locale);
        final String[] bcc = pool.getRequests().stream().map(request -> request.getUser().getEmail()).toArray(String[]::new);
        final String subject = messageSource.getMessage("email.pool.cancelled.subject", null, locale);
        sendEmail(pool.getProduct().getCompany().getOwner().getEmail(), bcc, subject, "poolCancelled.html", mailVariables, locale);
    }

    @Async
    @Override
    public void sendProductDeletedEmail(final Product product, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("productName", product.getName());
        mailVariables.put("productCategory", resolveCategoryName(product.getCategory(), locale));
        mailVariables.put("productPrice", product.getPrice());
        final String subject = messageSource.getMessage("email.product.deleted.subject", null, locale);
        sendEmail(product.getCompany().getOwner().getEmail(), subject, "productDeleted.html", mailVariables, locale);
    }

    private Map<String, Object> getRequestMailVariables(final Request request, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("poolId", request.getPool().getId());
        mailVariables.put("productName", request.getPool().getProduct().getName());
        mailVariables.put("productCategory", resolveCategoryName(request.getPool().getProduct().getCategory(), locale));
        mailVariables.put("poolLocation", request.getPool().getLocation().getName());
        mailVariables.put("quantity", request.getQuantity());
        mailVariables.put("unitPrice", request.getPool().getProduct().getPrice());
        mailVariables.put("totalPrice", request.getQuantity() * request.getPool().getProduct().getPrice());
        mailVariables.put("downPaymentPercentage", request.getPool().getDownPayment());
        mailVariables.put("downPaymentPrice", request.getQuantity() * request.getPool().getProduct().getPrice() / 100 * request.getPool().getDownPayment());
        return mailVariables;
    }

    private Map<String, Object> getPoolMailVariables(final Pool pool, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("poolId", pool.getId());
        mailVariables.put("productName", pool.getProduct().getName());
        mailVariables.put("productCategory", resolveCategoryName(pool.getProduct().getCategory(), locale));
        mailVariables.put("poolLocation", pool.getLocation().getName());
        mailVariables.put("companyName", pool.getProduct().getCompany().getName());
        return mailVariables;
    }

    private String resolveCategoryName(final Category category, final Locale locale) {
        if (category == null) {
            return "";
        }
        return messageSource.getMessage(
                "category." + category.getName(),
                null,
                category.getName(),
                locale
        );
    }

    private void sendEmail(final String to, final String subject, final String template, final Map<String, Object> variables, final Locale locale) {
        sendEmail(to, null, subject, template, variables, locale);
    }

    private void sendEmail(final String to, final String[] bcc, final String subject, final String template, final Map<String, Object> variables, final Locale locale) {
        final MimeMessage mimeMessage = javaMailSender.createMimeMessage();

        try {
            final MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, MULTIPART_MODE, ENCODING);

            mimeMessageHelper.setTo(to);
            mimeMessageHelper.setFrom(FROM);
            mimeMessageHelper.setSubject(subject);
            if (bcc != null) {
                mimeMessageHelper.setBcc(bcc);
            }
            mimeMessageHelper.setText(getHtmlBody(template, variables, locale), true);

            javaMailSender.send(mimeMessage);
        } catch (MessagingException e) {
            LOGGER.error("Sending email to {} with subject {} failed: ", to, subject, e);
        }
    }

    private String getHtmlBody(final String template, Map<String, Object> variables, final Locale locale) {
        final Context thymeleafContext = new Context(locale);

        if (variables == null) {
            variables = Map.of();
        }

        variables.put("basePath", basePath);
        variables.put("baseLogoPath", baseLogoPath);
        variables.put("frontendBasePath", resolveFrontendUrl(""));
        variables.put("frontendValidateUrl", resolveFrontendUrl("/validate-account"));
        variables.put("frontendResetPasswordUrl", resolveFrontendUrl("/reset-password"));
        variables.put("hiddenMarker", UUID.randomUUID().toString());
        thymeleafContext.setVariables(variables);
        return templateEngine.process(template, thymeleafContext);
    }

    private String extractTokenCode(final String token) {
        if (token == null) {
            return "";
        }
        final int separatorIndex = token.indexOf(':');
        if (separatorIndex == -1) {
            return token;
        }
        return token.substring(0, separatorIndex);
    }

    private String resolveFrontendUrl(final String path) {
        final String base = (frontendBasePath != null && !frontendBasePath.isBlank()) ? frontendBasePath : basePath;
        if (path == null || path.isBlank()) {
            return base;
        }
        final boolean baseEndsWithSlash = base.endsWith("/");
        final boolean pathStartsWithSlash = path.startsWith("/");

        if (baseEndsWithSlash && pathStartsWithSlash) {
            return base + path.substring(1);
        } else if (!baseEndsWithSlash && !pathStartsWithSlash) {
            return base + "/" + path;
        }
        return base + path;
    }

    private String buildResetPasswordLink(final User user) {
        final String base = resolveFrontendUrl("/reset-password");
        final String token = user.getPasswordToken();
        final String encodedToken = token != null ? URLEncoder.encode(token, StandardCharsets.UTF_8) : "";
        final String separator = base.contains("?") ? "&" : "?";
        return base + separator + "token=" + encodedToken + "&userId=" + user.getId();
    }

}
