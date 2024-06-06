package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;

import java.util.Locale;
import java.util.Map;

public interface EmailService {

    void sendCompanyEmail(Locale locale, Map<String, Object> params);

    void sendOrderEmailAsync(Locale locale, Map<String, Object> params, Request request, String baseUrl) ;

    void sendCompletePoolEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, String baseUrl);

    void sendWelcomeEmailAsync(String email, Locale locale, String baseUrl, String token);

    void sendHtmlMessage(String recipientAddress, String subject, String message);

}
