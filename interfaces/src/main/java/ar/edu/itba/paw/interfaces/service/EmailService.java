package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.User;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface EmailService {

    CompletableFuture<Void> sendCompanyEmail(Locale locale, Map<String, Object> params);

    CompletableFuture<Void> sendOrderEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, User user, Request request, String baseUrl);

    CompletableFuture<Void> sendCompletePoolEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, String baseUrl);

    CompletableFuture<Void> sendWelcomeEmailAsync(String email, Locale locale, String baseUrl);

}
