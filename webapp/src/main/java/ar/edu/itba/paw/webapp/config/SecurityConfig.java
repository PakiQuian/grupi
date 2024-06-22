package ar.edu.itba.paw.webapp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.expression.DefaultHttpSecurityExpressionHandler;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@EnableWebSecurity
@ComponentScan("ar.edu.itba.paw.webapp.auth")
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecurityConfig.class);

    private final UserDetailsService userDetailsService;
    private final ApplicationContext applicationContext;

    @Autowired
    public SecurityConfig(final UserDetailsService userDetailsService, final ApplicationContext applicationContext) {
        this.userDetailsService = userDetailsService;
        this.applicationContext = applicationContext;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler successHandler() {
        SimpleUrlAuthenticationSuccessHandler handler = new SimpleUrlAuthenticationSuccessHandler();
        handler.setUseReferer(true);
        return handler;
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.sessionManagement()
                .maximumSessions(-1)
                .sessionRegistry(sessionRegistry())
            .and()
                .invalidSessionUrl("/login")
            .and().authorizeHttpRequests()
                // Authentication
                .requestMatchers("/login", "/register/**", "/recover_password/**").anonymous()

                // Admin access
                .requestMatchers("/admin/users/{id}/block").access(getAuthManager("hasRole('ADMIN') and @accessValidator.canBlockUser(#id)"))
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Managing products
                .requestMatchers("/products/create").hasRole("COMPANY_PRODUCT_CREATE")
                .requestMatchers("/products/{id}/edit").access(getAuthManager("hasRole('COMPANY_PRODUCT_EDIT') and @accessValidator.isProductOwner(principal, #id)"))
                .requestMatchers("/products/{id}/delete").access(getAuthManager("hasRole('COMPANY_PRODUCT_DELETE') and @accessValidator.isProductOwner(principal, #id) and @accessValidator.canDeleteProduct(#id)"))

                // Managing pools
                .requestMatchers("/products/{id}/pools/create").access(getAuthManager("hasRole('COMPANY_POOL_CREATE') and @accessValidator.canCreatePool(principal) and @accessValidator.isProductOwner(principal, #id)"))
                .requestMatchers("/pools/create").access(getAuthManager("hasRole('COMPANY_POOL_CREATE') and @accessValidator.canCreatePool(principal)"))
                .requestMatchers("/pools/{id}/edit").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.canEditPool(#id)"))
                .requestMatchers("/pools/{id}/copy").access(getAuthManager("hasRole('COMPANY_POOL_CREATE') and @accessValidator.isPoolOwner(principal, #id)"))

                // Pool status logic
                .requestMatchers("/pools/{id}/await").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.canAwaitPool(#id)"))
                .requestMatchers("/pools/{id}/pause").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.canPausePool(#id)"))
                .requestMatchers("/pools/{id}/cancel").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.canCancelPool(#id)"))
                .requestMatchers("/pools/{id}/deliver").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.canDeliverPool(#id)"))
                .requestMatchers("/pools/{id}/finish").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.canFinishPool(#id)"))

                // Managing requests
                .requestMatchers("/pools/{id}").access(getAuthManager("@accessValidator.canCreateRequest(authentication, #id, request)"))
                .requestMatchers("/requests/{id}/edit").access(getAuthManager("hasRole('USER_REQUEST_EDIT') and @accessValidator.isRequestOwner(principal, #id) and @accessValidator.canEditRequest(#id)"))
                .requestMatchers("/requests/{id}/delete").access(getAuthManager("hasRole('USER_REQUEST_DELETE') and @accessValidator.isRequestOwner(principal, #id) and @accessValidator.canDeleteRequest(principal, #id)"))

                // Request status logic
                .requestMatchers("/requests/{id}/await").access(getAuthManager("hasRole('COMPANY_REQUEST_EDIT') and @accessValidator.isRequestPoolOwner(principal, #id) and @accessValidator.canAwaitRequest(#id)"))
                .requestMatchers("/requests/{id}/accept").access(getAuthManager("hasRole('COMPANY_REQUEST_EDIT') and @accessValidator.isRequestPoolOwner(principal, #id) and @accessValidator.canAcceptRequest(#id)"))
                .requestMatchers("/requests/{id}/reject").access(getAuthManager("hasRole('COMPANY_REQUEST_EDIT') and @accessValidator.isRequestPoolOwner(principal, #id) and @accessValidator.canRejectRequest(#id)"))
                .requestMatchers("/requests/{id}/deliver").access(getAuthManager("hasRole('COMPANY_REQUEST_EDIT') and @accessValidator.isRequestPoolOwner(principal, #id) and @accessValidator.canDeliverRequest(#id)"))

                // Managing reviews
                .requestMatchers("/products/{id}/reviews/create").access(getAuthManager("hasRole('USER_REVIEW_CREATE') and @accessValidator.hasInteractedWithProduct(principal, #id) and @accessValidator.hasNotReviewedProduct(principal, #id)"))
                .requestMatchers("/reviews/{id}/edit").access(getAuthManager("hasRole('USER_REVIEW_EDIT') and @accessValidator.isReviewOwner(principal, #id)"))
                .requestMatchers("/reviews/{id}/delete").access(getAuthManager("hasRole('USER_REVIEW_DELETE') and @accessValidator.isReviewOwner(principal, #id)"))

                // Checking for images
                .requestMatchers("/images/{id}").access(getAuthManager("@accessValidator.isNotReceipt(authentication, #id)"))

                // Item owner views
                .requestMatchers("/my_products").hasRole("COMPANY_PRODUCT_VIEW")
                .requestMatchers("/my_pools").hasRole("COMPANY_POOL_VIEW")
                .requestMatchers("/my_requests").hasRole("USER_REQUEST_VIEW")

                // Public access
                .requestMatchers("/", "/errors/**", "/companies/{id}", "/products", "/products/{id}", "/pools", "/css/**", "/js/**", "/media/**").permitAll()

                // Authentication required
                .requestMatchers("/**").authenticated()
            .and().formLogin()
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/", false)
            .and().rememberMe()
                .rememberMeParameter("rememberme")
                .userDetailsService(userDetailsService)
                .key(getSecretKey())
                .tokenValiditySeconds((int) TimeUnit.DAYS.toSeconds(30))
            .and().logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login")
            .and().csrf().disable();
    }

    private String getSecretKey() throws IOException {
        InputStream in = null;
        try {
            in = SecurityConfig.class.getResourceAsStream("/openssl/secret.key");
        } catch (Exception e) {
            LOGGER.error("Error while reading secret key", e);
        }
        if (in == null)
            throw new IOException("Secret key not found");
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }

    private WebExpressionAuthorizationManager getAuthManager(final String expression) {
        final DefaultHttpSecurityExpressionHandler expressionHandler = new DefaultHttpSecurityExpressionHandler();
        expressionHandler.setApplicationContext(applicationContext);
        final WebExpressionAuthorizationManager authorizationManager = new WebExpressionAuthorizationManager(expression);
        authorizationManager.setExpressionHandler(expressionHandler);
        return authorizationManager;
    }

}
