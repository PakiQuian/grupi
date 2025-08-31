package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.BasicAuthenticationFilter;
import ar.edu.itba.paw.webapp.auth.BearerAuthenticationFilter;
import ar.edu.itba.paw.webapp.errors.ProblemDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

@EnableWebSecurity
@ComponentScan("ar.edu.itba.paw.webapp.auth")
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private UserDetailsService userDetails;

    @Autowired
    private BasicAuthenticationFilter basicAuthenticationFilter;

    @Autowired
    private BearerAuthenticationFilter bearerAuthenticationFilter;

    @Qualifier("corsBasePath")
    private final String corsBasePath;

    @Autowired
    public SecurityConfig(final String corsBasePath) {
        this.corsBasePath = corsBasePath;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetails).passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and().authorizeRequests()

                // USERS
                .antMatchers(HttpMethod.GET, "/api/users/{userId:\\d+}").authenticated()
                .antMatchers(HttpMethod.PATCH, "/api/users/{userId:\\d+}").authenticated()
                .antMatchers(HttpMethod.POST, "/api/users").permitAll()

                .antMatchers("/**").permitAll()

                .and().exceptionHandling()
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
                .and().headers().cacheControl().disable()
                .and()
                .addFilterBefore(basicAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(bearerAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .cors().and().csrf().disable();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, exception) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/problem+json");

            ProblemDetails problemDetails = new ProblemDetails(
                    "about:blank",
                    "Unauthorized",
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Authentication is required to access this resource.",
                    request.getRequestURI()
            );

            String json = String.format(
                    "{ \"type\": \"%s\", \"status\": %d, \"detail\": \"%s\", \"instance\": \"%s\" }",
                    problemDetails.getType(),
                    problemDetails.getStatus(),
                    problemDetails.getDetail(),
                    problemDetails.getInstance()
            );

            response.getWriter().write(json);
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, exception) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/problem+json");

            String json = String.format(
                    "{ \"type\": \"%s\", \"title\": \"%s\", \"status\": %d, \"detail\": \"%s\", \"instance\": \"%s\" }",
                    "about:blank",
                    "Forbidden",
                    HttpStatus.FORBIDDEN.value(),
                    "You do not have permission to access this resource.",
                    request.getRequestURI()
            );

            response.getWriter().write(json);
        };
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.addAllowedOrigin(corsBasePath);
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");

        configuration.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Grupi-Access-Token",
                "X-Grupi-Refresh-Token",
                "Content-Disposition",
                "Content-Language",
                "Location",
                "ETag",
                "Last-Modified",
                "WWW-Authenticate"
        ));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}
