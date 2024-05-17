package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.UserDetailsServiceImpl;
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
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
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

    private final UserDetailsServiceImpl userDetailsService;
    private final ApplicationContext applicationContext;

    @Autowired
    public SecurityConfig(final UserDetailsServiceImpl userDetailsService, final ApplicationContext applicationContext) {
        this.userDetailsService = userDetailsService;
        this.applicationContext = applicationContext;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Bean
    public AuthenticationSuccessHandler successHandler() {
        SimpleUrlAuthenticationSuccessHandler handler = new SimpleUrlAuthenticationSuccessHandler();
        handler.setUseReferer(true);
        return handler;
    }

    //TODO: Agregar que se rechazen todas las requests pending al marcar una pool como delivered
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.sessionManagement()
                .invalidSessionUrl("/login")
                .and().authorizeHttpRequests()
                .requestMatchers("/login", "/register/**").anonymous()
                .requestMatchers("/", "/errors/**", "/companies/{id}", "/products", "/products/{id}", "/pools", "/pools/{id}", "/images/**").permitAll()
                .requestMatchers("/products/create").hasRole("COMPANY_PRODUCT_CREATE")
                .requestMatchers("/products/{id}/edit").access(getAuthManager("hasRole('COMPANY_PRODUCT_EDIT') and @accessValidator.isProductOwner(principal, #id)"))
                .requestMatchers("/products/{id}/delete").access(getAuthManager("hasRole('COMPANY_PRODUCT_DELETE') and @accessValidator.isProductOwner(principal, #id)"))
                .requestMatchers("/pools/create").hasRole("COMPANY_POOL_CREATE")
                .requestMatchers("/pools/{id}/edit").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.canEditPool(#id)"))
                .requestMatchers("/pools/{id}/cancel").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id)"))
                .requestMatchers("/pools/{id}/copy").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id)"))
                .requestMatchers("/pools/{id}/finish").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id) and @accessValidator.isPoolDelivered(#id)"))
                .requestMatchers("/pools/{id}/delete").access(getAuthManager("hasRole('COMPANY_POOL_DELETE') and @accessValidator.isPoolOwner(principal, #id)"))
                .requestMatchers("/pools/{id}/requests/create").hasRole("USER_REQUEST_CREATE")
                .requestMatchers("/requests/{id}/edit").access(getAuthManager("hasRole('USER_REQUEST_EDIT') and @accessValidator.isRequestOwner(principal, #id)"))
                .requestMatchers("/requests/{id}/toggle").access(getAuthManager("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isRequestPoolOwner(principal, #id)"))
                .requestMatchers("/requests/{id}/delete").access(getAuthManager("hasRole('USER_REQUEST_DELETE') and @accessValidator.isRequestOwner(principal, #id)"))
                .requestMatchers("/my_products").hasRole("COMPANY_PRODUCT_VIEW")
                .requestMatchers("/my_pools").hasRole("COMPANY_POOL_VIEW")
                .requestMatchers("/my_requests").hasRole("USER_REQUEST_VIEW")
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
                .and().exceptionHandling()
                .accessDeniedPage("/errors/403")
                .and().csrf().disable();
    }

    @Override
    public void configure(WebSecurity web) {
        web.ignoring().requestMatchers("/css/**", "/js/**", "/media/**");
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    private String getSecretKey() throws IOException {
        InputStream in = null;
        try {
            in = SecurityConfig.class.getResourceAsStream("/openssl/secret.key");
        } catch (Exception e) {
            LOGGER.error("Error while reading secret key", e);
        }
        if (in == null) {
            throw new IOException("Secret key not found");
        }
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
