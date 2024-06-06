package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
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
    private MessageSource messageSource;

    private static final String EMAIL = "email";

    private static final String DOT = ".";
    private static final String COMPANY_DETAILS = "company_details";
    private static final String COMPANY_NAME = "company_name";
    private static final String CONTACT_EMAIL = "contact_email";
    private static final String PHONE_NUMBER = "phone_number";
    private static final String ADDRESS = "address";
    private static final String HOME = "home";
    private static final String PRODUCTS = "products";
    private static final String POOLS = "pools";
    private static final String COMPLETE_POOL_TITLE = "complete_pool_title";
    private static final String POOL_COMPLETED_DETAILS = "pool_completed_details";
    private static final String PRODUCT = "product";
    private static final String DESCRIPTION = "description";
    private static final String PRICE = "priceTag";
    private static final String POOL_COMPLETED_MESSAGE = "pool_completed_message";
    private static final String VIEW_DETAILS = "view_details";

    private static final String COMPANY_TITLE = "company_title";

    private static final String NAME = "name";

    private static final String COMPANY_TEMPLATE = "CompanyTemplate";

    private static final String ORDER_TEMPLATE = "OrderTemplate";

    private static final String COMPLETE_POOL_TEMPLATE = "CompletePoolTemplate";
    private static final String OUR_MAIL = "groupbysharing@gmail.com";

    private static final String ORDER_UPDATED = "orderUpdated";
    private static final String ORDER_CANCELLED = "orderCancelled";
    private static final String COMMUNITY_THANKS = "communityThanks";
    private static final String REQUEST_DETAILS = "requestDetails";
    private static final String POOL_CONTACT_CONFIRMATION = "poolContactConfirmation";

    private static final String QUANTITY = "quantityTag";
    private static final String TOTAL = "totalTag";
    private static final String POOL_STATUS_VIEW = "poolStatusView";
    private static final String ORDER_MODIFY = "orderModify";

    private static final String ORDER_CREATED = "orderCreated";
    private static final String WELCOME_TEMPLATE = "WelcomeTemplate";
    private static final String WELCOME = "welcome";

    private static final String WELCOME_MESSAGE = "welcomeMessage";

    private static final String HELP = "help";

    private static final String WELCOME_TITLE = "welcome_title";

    private static final String FOOTER = "footer";

    private static final String VERIFY = "verify";

    private static final String VERIFY_LINK = "/registrationConfirm?token=";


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
    public void sendCompanyEmail(Locale locale, Map<String, Object> params) {
        params.put(COMPANY_DETAILS, messageSource.getMessage(EMAIL + DOT + COMPANY_DETAILS, null, locale));
        params.put(COMPANY_NAME, messageSource.getMessage(EMAIL + DOT + COMPANY_NAME, null, locale));
        params.put(CONTACT_EMAIL, messageSource.getMessage(EMAIL + DOT + CONTACT_EMAIL, null, locale));
        params.put(PHONE_NUMBER, messageSource.getMessage(EMAIL + DOT + PHONE_NUMBER, null, locale));
        params.put(ADDRESS, messageSource.getMessage(EMAIL + DOT + ADDRESS, null, locale));
        params.put(PRODUCT, messageSource.getMessage(EMAIL + DOT + PRODUCT, null, locale));
        params.put(POOL_COMPLETED_MESSAGE, messageSource.getMessage(EMAIL + DOT + POOL_COMPLETED_MESSAGE, null, locale));
        String tittle = messageSource.getMessage(EMAIL + DOT + COMPANY_TITLE, new Object[]{params.get(NAME)}, locale);
        sendMessageUsingThymeleafTemplate(COMPANY_TEMPLATE, OUR_MAIL, tittle, locale, params);
        CompletableFuture.completedFuture(null);
    }

    @Async
    @Override
    public void sendOrderEmailAsync(Locale locale, Map<String, Object> params, Request request, String baseUrl) {
        Pool pool = request.getPool();
        User user = request.getUser();
        setMailParams(params, pool.getProduct(), pool,  request, baseUrl);
        if (request.getPool().getMinQuantity() <= request.getPool().getAcceptedOrDeliveredRequestsSum() + request.getQuantity()) {
            setMailParams(params, pool.getProduct(), pool,  request, baseUrl);
            sendCompletePoolEmailAsync(locale, params, request.getPool().getProduct(), request.getPool(), baseUrl);
        }
        String title = messageSource.getMessage(EMAIL + DOT + ORDER_CREATED, null, locale);
        if (params.get("edited") != null) {
            if ((boolean) params.get("edited")) {
                title = messageSource.getMessage(EMAIL + DOT + ORDER_UPDATED, null, locale);
            } else {
                title = messageSource.getMessage(EMAIL + DOT + ORDER_CANCELLED, null, locale);
            }
        }

        params.put(ORDER_UPDATED, messageSource.getMessage(EMAIL + DOT + ORDER_UPDATED, null, locale));
        params.put(ORDER_CANCELLED, messageSource.getMessage(EMAIL + DOT + ORDER_CANCELLED, null, locale));
        params.put(COMMUNITY_THANKS, messageSource.getMessage(EMAIL + DOT + COMMUNITY_THANKS, null, locale));
        params.put(REQUEST_DETAILS, messageSource.getMessage(EMAIL + DOT + REQUEST_DETAILS, null, locale));
        params.put(POOL_CONTACT_CONFIRMATION, messageSource.getMessage(EMAIL + DOT + POOL_CONTACT_CONFIRMATION, null, locale));
        params.put(PRODUCT, messageSource.getMessage(EMAIL + DOT + PRODUCT, null, locale));
        params.put(QUANTITY, messageSource.getMessage(EMAIL + DOT + QUANTITY, null, locale));
        params.put(TOTAL, messageSource.getMessage(EMAIL + DOT + TOTAL, null, locale));
        params.put(POOL_STATUS_VIEW, messageSource.getMessage(EMAIL + DOT + POOL_STATUS_VIEW, null, locale));
        params.put(ORDER_MODIFY, messageSource.getMessage(EMAIL + DOT + ORDER_MODIFY, null, locale));
        params.put(PRICE, messageSource.getMessage(EMAIL + DOT + PRICE, null, locale));
        sendMessageUsingThymeleafTemplate(ORDER_TEMPLATE, user.getEmail(), title, locale, params);
        CompletableFuture.completedFuture(null);
    }

    @Async
    @Override
    public void sendCompletePoolEmailAsync(Locale locale, Map<String, Object> params, Product product, Pool pool, String baseUrl) {
        String tittle = messageSource.getMessage(EMAIL + DOT + COMPLETE_POOL_TITLE, new Object[]{product.getName()}, locale);
        params.put(COMPLETE_POOL_TITLE, tittle);
        params.put(POOL_COMPLETED_DETAILS, messageSource.getMessage(EMAIL + DOT + POOL_COMPLETED_DETAILS, null, locale));
        params.put(PRODUCT, messageSource.getMessage(EMAIL + DOT + PRODUCT, null, locale));
        params.put(DESCRIPTION, messageSource.getMessage(EMAIL + DOT + DESCRIPTION, null, locale));
        params.put(PRICE, messageSource.getMessage(EMAIL + DOT + PRICE, null, locale));
        params.put(POOL_COMPLETED_MESSAGE, messageSource.getMessage(EMAIL + DOT + POOL_COMPLETED_MESSAGE, null, locale));
        params.put(VIEW_DETAILS, messageSource.getMessage(EMAIL + DOT + VIEW_DETAILS, null, locale));


        Set<String> uniqueEmails = new HashSet<>();

        QueryArguments conditions = new QueryArguments();
        conditions.put("r.pool_id", pool.getId(), QueryCondition.EQUALS, false);

        for (Request request : requestService.filter(conditions, -1, null, false).getList()) {
            User user = userService.findById(request.getUser().getId()).orElseThrow(NoSuchElementException::new);
            uniqueEmails.add(user.getEmail());
        }

        for (String email : uniqueEmails) {
            try {
                sendMessageUsingThymeleafTemplate(COMPLETE_POOL_TEMPLATE, email, tittle, locale, params);
            } catch (Exception e) {
                LOGGER.error("Failed to send email to {} with subject {}", email, tittle, e);
            }
        }
        params.put("companyEmail", true);
        sendMessageUsingThymeleafTemplate(COMPLETE_POOL_TEMPLATE, product.getCompany().getEmail(), tittle, locale, params);

        CompletableFuture.completedFuture(null);
    }


    @Async
    @Override
    public void sendWelcomeEmailAsync(String email, Locale locale, String baseUrl, String token) {
        Map<String, Object> params = new HashMap<>();
        params.put("baseURL", baseUrl);
        String confirmationUrl = baseUrl + VERIFY_LINK + token;
        params.put(WELCOME, messageSource.getMessage(EMAIL + DOT + WELCOME, null, locale));
        params.put(WELCOME_MESSAGE, messageSource.getMessage(EMAIL + DOT + WELCOME_MESSAGE, null, locale));
        params.put(HELP, messageSource.getMessage(EMAIL + DOT + HELP, new Object[]{OUR_MAIL}, locale));
        params.put("confirmationUrl", confirmationUrl);
        params.put(VERIFY, messageSource.getMessage(EMAIL + DOT + VERIFY, null, locale));
        sendMessageUsingThymeleafTemplate(WELCOME_TEMPLATE, email, messageSource.getMessage(EMAIL + DOT + WELCOME_TITLE, null, locale), locale, params);
        CompletableFuture.completedFuture(null);
    }

    public void sendHtmlMessage(String to, String subject, String htmlBody) {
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
        params.put(HOME, messageSource.getMessage(EMAIL + DOT + HOME, null, locale));
        params.put(PRODUCTS, messageSource.getMessage(EMAIL + DOT + PRODUCTS, null, locale));
        params.put(POOLS, messageSource.getMessage(EMAIL + DOT + POOLS, null, locale));
        params.put(FOOTER, messageSource.getMessage(EMAIL + DOT + FOOTER, null, locale));
        thymeleafContext.setVariables(params);
        final String htmlBody = thymeleafTemplateEngine.process(template, thymeleafContext);
        sendHtmlMessage(to, subject, htmlBody);
    }

    private void setMailParams(Map<String, Object> params, Product product, Pool pool, Request request, String baseUrl) {
        if (request != null) {
            params.put("quantity", request.getQuantity());
            params.put("total", product.getPrice() * request.getQuantity());
            params.put("requestId", request.getId());
            params.put("poolId", request.getPool().getId());
        }
        params.put("name", product.getName());
        params.put("price", product.getPrice());
        params.put("productId", pool.getProduct().getId());
        params.put("baseURL", baseUrl);
    }

}