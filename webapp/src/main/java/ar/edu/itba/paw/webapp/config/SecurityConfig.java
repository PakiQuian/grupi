package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.AccessValidator;
import ar.edu.itba.paw.webapp.auth.UserDetailsServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@EnableWebSecurity
@ComponentScan("ar.edu.itba.paw.webapp.auth")
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecurityConfig.class);

    private final AccessValidator accessValidator;
    private final UserDetailsServiceImpl userDetailsService;

    @Autowired
    public SecurityConfig(final AccessValidator accessValidator, final UserDetailsServiceImpl userDetailsService) {
        this.accessValidator = accessValidator;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.sessionManagement()
                .invalidSessionUrl("/login")
            .and().authorizeRequests()
                .antMatchers("/login", "/register").anonymous()
                .antMatchers("/products/create").hasRole("COMPANY_PRODUCT_CREATE")
                .antMatchers("/products/{id}/edit").access("hasRole('COMPANY_PRODUCT_EDIT') and @accessValidator.isProductOwner(principal, #id)")
                .antMatchers("/products/{id}/delete").access("hasRole('COMPANY_PRODUCT_DELETE') and @accessValidator.isProductOwner(principal, #id)")
                .antMatchers("/pools/create").hasRole("COMPANY_POOL_CREATE")
                .antMatchers("/pools/{id}/edit").access("hasRole('COMPANY_POOL_EDIT') and @accessValidator.isPoolOwner(principal, #id)")
                .antMatchers("/pools/{id}/delete").access("hasRole('COMPANY_POOL_DELETE') and @accessValidator.isPoolOwner(principal, #id)")
                .antMatchers("/pools/{id}/requests/create").hasRole("USER_REQUEST_CREATE")
                .antMatchers("/requests/{id}/edit").access("hasRole('USER_REQUEST_EDIT') and @accessValidator.isRequestOwner(principal, #id)")
                .antMatchers("/requests/{id}/delete").access("hasRole('USER_REQUEST_DELETE') and @accessValidator.isRequestOwner(principal, #id)")
                .antMatchers("/**").authenticated()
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
        web.ignoring().antMatchers("/css/**", "/js/**", "/media/**");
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

}
