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
import java.util.*;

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
        final Locale effectiveLocale = resolveLocale(to, locale);
        final String subject = messageSource.getMessage("email.register.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "userRegister.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendUserPasswordResetEmail(final User to, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("token", to.getPasswordToken());
        mailVariables.put("tokenDisplay", extractTokenCode(to.getPasswordToken()));
        mailVariables.put("email", to.getEmail());
        mailVariables.put("resetPasswordLink", buildResetPasswordLink(to));
        final Locale effectiveLocale = resolveLocale(to, locale);
        final String subject = messageSource.getMessage("email.password.reset.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "userPasswordReset.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendCompanyRegisterEmail(final Company to, final User owner, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("companyId", to.getId());
        mailVariables.put("companyName", to.getName());

        final Locale ownerLocale = resolveLocale(owner, locale);
        final String subject = messageSource.getMessage("email.register.company.subject", null, ownerLocale);
        sendEmail(owner.getEmail(), subject, "companyRegister.html", mailVariables, ownerLocale);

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
        final Locale effectiveLocale = resolveLocale(to, locale);
        final String subject = messageSource.getMessage("email.validation.token.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "validationToken.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendRequestMadeEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale) {
        final Locale effectiveLocale = resolveLocale(to, locale);
        final Map<String, Object> mailVariables = getRequestMailVariables(request, pool, product, category, location, effectiveLocale);
        final String subject = messageSource.getMessage("email.request.made.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "requestMade.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendRequestDeletedEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale) {
        final Locale effectiveLocale = resolveLocale(to, locale);
        final Map<String, Object> mailVariables = getRequestMailVariables(request, pool, product, category, location, effectiveLocale);
        final String subject = messageSource.getMessage("email.request.deleted.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "requestDeleted.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendRequestAcceptedEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale) {
        final Locale effectiveLocale = resolveLocale(to, locale);
        final Map<String, Object> mailVariables = getRequestMailVariables(request, pool, product, category, location, effectiveLocale);
        final String subject = messageSource.getMessage("email.request.accepted.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "requestAccepted.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendRequestRejectedEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale) {
        final Locale effectiveLocale = resolveLocale(to, locale);
        final Map<String, Object> mailVariables = getRequestMailVariables(request, pool, product, category, location, effectiveLocale);
        final String subject = messageSource.getMessage("email.request.rejected.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "requestRejected.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendRequestDeliveredEmail(final User to, final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale) {
        final Locale effectiveLocale = resolveLocale(to, locale);
        final Map<String, Object> mailVariables = getRequestMailVariables(request, pool, product, category, location, effectiveLocale);
        final String subject = messageSource.getMessage("email.request.delivered.subject", null, effectiveLocale);
        sendEmail(to.getEmail(), subject, "requestDelivered.html", mailVariables, effectiveLocale);
    }

    @Async
    @Override
    public void sendPoolFullEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale) {
        sendPoolEmailToParticipants(pool, product, company, owner, requesters, category, location, locale, "email.pool.full.subject", "poolFull.html");
    }

    @Async
    @Override
    public void sendPoolStartsDeliveringEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale) {
        sendPoolEmailToParticipants(pool, product, company, owner, requesters, category, location, locale, "email.pool.delivering.subject", "poolStartsDelivering.html");
    }

    @Async
    @Override
    public void sendPoolFinishedEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale) {
        sendPoolEmailToParticipants(pool, product, company, owner, requesters, category, location, locale, "email.pool.finished.subject", "poolFinished.html");
    }

    @Async
    @Override
    public void sendPoolCancelledEmail(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale locale) {
        sendPoolEmailToParticipants(pool, product, company, owner, requesters, category, location, locale, "email.pool.cancelled.subject", "poolCancelled.html");
    }

    @Async
    @Override
    public void sendProductRetiredEmail(final User to, final Product product, final Category category, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("productName", product.getName());
        final Locale ownerLocale = resolveLocale(to, locale);
        mailVariables.put("productCategory", resolveCategoryName(category, ownerLocale));
        mailVariables.put("productPrice", product.getPrice());
        final String subject = messageSource.getMessage("email.product.retired.subject", null, ownerLocale);
        sendEmail(to.getEmail(), subject, "productRetired.html", mailVariables, ownerLocale);
    }

    private Map<String, Object> getRequestMailVariables(final Request request, final Pool pool, final Product product, final Category category, final Location location, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("poolId", pool.getId());
        mailVariables.put("productName", product.getName());
        mailVariables.put("productCategory", resolveCategoryName(category, locale));
        mailVariables.put("poolLocation", location.getName());
        mailVariables.put("quantity", request.getQuantity());
        mailVariables.put("unitPrice", product.getPrice());
        mailVariables.put("totalPrice", request.getQuantity() * product.getPrice());
        mailVariables.put("downPaymentPercentage", pool.getDownPayment());
        mailVariables.put("downPaymentPrice", request.getQuantity() * product.getPrice() / 100 * pool.getDownPayment());
        return mailVariables;
    }

    private Map<String, Object> getPoolMailVariables(final Pool pool, final Product product, final Company company, final Category category, final Location location, final Locale locale) {
        final Map<String, Object> mailVariables = new HashMap<>();
        mailVariables.put("poolId", pool.getId());
        mailVariables.put("productName", product.getName());
        mailVariables.put("productCategory", resolveCategoryName(category, locale));
        mailVariables.put("poolLocation", location.getName());
        mailVariables.put("companyName", company.getName());
        return mailVariables;
    }

    private String resolveCategoryName(final Category category, final Locale locale) {
        if (category == null)
            return "";

        return messageSource.getMessage(
                "category." + category.getName(),
                null,
                category.getName(),
                locale
        );
    }

    private Locale resolveLocale(final String preferredLanguage, final Locale requestLocale) {
        if (preferredLanguage != null && !preferredLanguage.isBlank()) {
            if ("es".equalsIgnoreCase(preferredLanguage))
                return new Locale("es");
            if ("en".equalsIgnoreCase(preferredLanguage))
                return Locale.ENGLISH;
        }
        if (requestLocale != null) {
            final String reqLang = requestLocale.getLanguage();
            if ("es".equalsIgnoreCase(reqLang))
                return new Locale("es");
            if ("en".equalsIgnoreCase(reqLang))
                return Locale.ENGLISH;
        }
        return Locale.ENGLISH;
    }

    private Locale resolveLocale(final User user, final Locale requestLocale) {
        final String lang = user != null ? user.getPreferredLanguage() : null;
        return resolveLocale(lang, requestLocale);
    }

    private void sendPoolEmailToParticipants(final Pool pool, final Product product, final Company company, final User owner, final List<User> requesters, final Category category, final Location location, final Locale requestLocale, final String subjectKey, final String template) {
        final Set<User> recipients = new HashSet<>();
        if (owner != null)
            recipients.add(owner);

        recipients.addAll(requesters);

        for (final User user : recipients) {
            final Locale effectiveLocale = resolveLocale(user, requestLocale);
            final Map<String, Object> mailVariables = getPoolMailVariables(pool, product, company, category, location, effectiveLocale);
            final String subject = messageSource.getMessage(subjectKey, null, effectiveLocale);
            sendEmail(user.getEmail(), subject, template, mailVariables, effectiveLocale);
        }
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
            if (bcc != null)
                mimeMessageHelper.setBcc(bcc);

            mimeMessageHelper.setText(getHtmlBody(template, variables, locale), true);

            javaMailSender.send(mimeMessage);
        } catch (MessagingException e) {
            LOGGER.error("Sending email to {} with subject {} failed: ", to, subject, e);
        }
    }

    private String getHtmlBody(final String template, Map<String, Object> variables, final Locale locale) {
        final Context thymeleafContext = new Context(locale);

        if (variables == null)
            variables = Map.of();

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
        if (token == null)
            return "";

        final int separatorIndex = token.indexOf(':');
        if (separatorIndex == -1)
            return token;

        return token.substring(0, separatorIndex);
    }

    private String resolveFrontendUrl(final String path) {
        final String base = (frontendBasePath != null && !frontendBasePath.isBlank()) ? frontendBasePath : basePath;
        if (path == null || path.isBlank())
            return base;

        final boolean baseEndsWithSlash = base.endsWith("/");
        final boolean pathStartsWithSlash = path.startsWith("/");

        if (baseEndsWithSlash && pathStartsWithSlash)
            return base + path.substring(1);
        else if (!baseEndsWithSlash && !pathStartsWithSlash)
            return base + "/" + path;

        return base + path;
    }

    private String buildResetPasswordLink(final User user) {
        final String base = resolveFrontendUrl("/reset-password");
        final String email = user.getEmail();
        final String encodedEmail = email != null ? URLEncoder.encode(email, StandardCharsets.UTF_8) : "";
        final String separator = base.contains("?") ? "&" : "?";
        return base + separator + "email=" + encodedEmail;
    }

}
