package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.User;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface EmailService {

    /**
     * Sends an HTML email message.
     *
     * @param to       recipient's email address
     * @param subject  email subject
     * @param htmlBody HTML content of the email
     */
    void sendHtmlMessage(String to, String subject, String htmlBody);

    /**
     * Sends an email message using Thymeleaf template.
     *
     * @param template Thymeleaf template name
     * @param to       recipient's email address
     * @param subject  email subject
     * @param locale   locale for the email content
     * @param params   parameters to be used in the template
     */
    void sendMessageUsingThymeleafTemplate(String template, String to, String subject, Locale locale, Map<String, Object> params);

    void sendCompanyEmail(Locale locale, Map<String, Object> params);

    CompletableFuture<Void> sendOrderEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, User user, Request request, String baseUrl);

    CompletableFuture<Void> sendCompletePoolEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, String baseUrl);

    CompletableFuture<Void> sendWelcomeEmailAsync(String email, Locale locale, String baseUrl);



}
