package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class EmailServiceImpl implements EmailService {

    private final static Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final UserService userService;
    private final RequestService requestService;
    private final JavaMailSender emailSender;
    private final TemplateEngine thymeleafTemplateEngine;
    private final Environment environment;

    @Autowired
    public EmailServiceImpl(final UserService userService, final RequestService requestService, final JavaMailSender emailSender, final TemplateEngine thymeleafTemplateEngine, final Environment environment) {
        this.userService = userService;
        this.requestService = requestService;
        this.emailSender = emailSender;
        this.thymeleafTemplateEngine = thymeleafTemplateEngine;
        this.environment = environment;
    }

    @Async
    @Override
    public CompletableFuture<Void> sendCompanyEmail(Locale locale, Map<String, Object> params) {
        sendMessageUsingThymeleafTemplate("CompanyTemplate", "groupbysharing@gmail.com", "Solicitud de creación de " + params.get("name"), locale, params);
        return CompletableFuture.completedFuture(null);
    }

    @Async
    @Override
    public CompletableFuture<Void> sendOrderEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, User user, Request request, String baseUrl) {
        setMailParams(params, product, pool, user, request, baseUrl);
        sendMessageUsingThymeleafTemplate("OrderTemplate", user.getEmail(), "Información sobre Pool de " + product.getName(), locale, params);
        return CompletableFuture.completedFuture(null);
    }

    @Async
    @Override
    public CompletableFuture<Void> sendCompletePoolEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, String baseUrl) {
        setMailParams(params, product, pool, null, null, baseUrl);

        Set<String> uniqueEmails = new HashSet<>();

        final HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("pool_id", pool.getId());

        for (Request request : requestService.filter(conditions)) {
            User user = userService.findById(request.getUserId()).orElseThrow(NoSuchElementException::new);
            uniqueEmails.add(user.getEmail());
        }

        uniqueEmails.add(product.getCompany().getEmail());

        for (String email : uniqueEmails) {
            try {
                sendMessageUsingThymeleafTemplate("CompletePoolTemplate", email, "Pool de " + product.getName() + " completado", locale, params);
            } catch (Exception e) {
                LOGGER.error("Failed to send email to {} with subject {}", email, "Solicitud de creación de " + product.getName(), e);
            }
        }

        return CompletableFuture.completedFuture(null);
    }

    @Async
    @Override
    public CompletableFuture<Void> sendWelcomeEmailAsync(String email, Locale locale, String baseUrl) {
        Map<String, Object> params = new HashMap<>();
        params.put("baseURL", baseUrl);
        sendMessageUsingThymeleafTemplate("WelcomeTemplate", email, "Bienvenido a GroupBySharing", locale, params);
        return CompletableFuture.completedFuture(null);
    }

    private void sendHtmlMessage(String to, String subject, String htmlBody) {
        try {
            final MimeMessage message = emailSender.createMimeMessage();
            final MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

            helper.setTo(to);
            helper.setFrom(Objects.requireNonNull(environment.getProperty("mail.username")));
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            emailSender.send(message);

            LOGGER.debug("Sent email to {} with body length {} and subject {}", to, htmlBody.length(), subject);
        } catch (MessagingException e) {
            LOGGER.error("Failed to send email to {} with subject {}", to, subject, e);
        }
    }

    private void sendMessageUsingThymeleafTemplate(String template, String to, String subject, Locale locale, Map<String, Object> params) {
        final Context thymeleafContext = new Context(locale);
        final String baseUrl = environment.getProperty("email.base_url");

        if (params.containsKey("link")) {
            params.put("link", baseUrl + params.get("link"));
        }

        thymeleafContext.setVariables(params);
        final String htmlBody = thymeleafTemplateEngine.process(template, thymeleafContext);
        sendHtmlMessage(to, subject, htmlBody);
    }

    private void setMailParams(Map<String, Object> params, Product product, Pool pool, User user, Request request, String baseUrl) {
        if (request != null) {
            params.put("quantity", request.getQuantity());
            params.put("total", product.getPrice() * request.getQuantity());
            params.put("requestId", request.getId());
        }
        params.put("name", product.getName());
        params.put("price", product.getPrice());
        params.put("productId", pool.getProductId());
        params.put("baseURL", baseUrl);
    }

}