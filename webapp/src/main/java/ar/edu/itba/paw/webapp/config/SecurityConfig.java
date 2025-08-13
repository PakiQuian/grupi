package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.JwtAuthenticationFilter;
import ar.edu.itba.paw.webapp.auth.JwtAuthorizationFilter;
import ar.edu.itba.paw.webapp.auth.RestAccessDeniedHandler;
import ar.edu.itba.paw.webapp.auth.RestAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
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
import org.springframework.http.HttpMethod;

import java.util.Arrays;

@EnableWebSecurity
@ComponentScan("ar.edu.itba.paw.webapp.auth")
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private UserDetailsService userDetails;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthorizationFilter jwtAuthorizationFilter;

//    @Autowired
//    private AccessControl accessControl;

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
                .cors()
                .and()
                .csrf().disable()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                .antMatchers(HttpMethod.GET, "/api/users/{id}").authenticated()

                // USERS ENDPOINTS
//                .antMatchers(HttpMethod.POST, URIUtils.USERS_BASE_URI).permitAll()
//                .antMatchers(HttpMethod.GET, URIUtils.USERS_ID_URI).authenticated()
//                .antMatchers(HttpMethod.PATCH, URIUtils.USERS_ID_URI).access("@accessControl.canManipulateUser(#userId)")
//
//                // ROOMS ENDPOINTS
//                .antMatchers(HttpMethod.GET, URIUtils.ROOMS_BASE_URI).permitAll()
//                .antMatchers(HttpMethod.POST, URIUtils.ROOMS_BASE_URI).hasRole("OWNER")
//
//                .antMatchers(HttpMethod.GET, URIUtils.ROOMS_ID_URI).permitAll()
//                .antMatchers(HttpMethod.PATCH, URIUtils.ROOMS_ID_URI).access("@accessControl.checkCanManipulateRoom(#roomId)")
//
//                .antMatchers(HttpMethod.GET, URIUtils.ROOMS_ID_CONTRACTS_URI).permitAll()
//                .antMatchers(HttpMethod.POST, URIUtils.ROOMS_ID_CONTRACTS_URI).access("@accessControl.checkCanManipulateRoom(#roomId)")
//
//                // REVIEWS ENDPOINTS
//                .antMatchers(HttpMethod.GET, URIUtils.REVIEWS_BASE_URI).permitAll() // @PreAuthorize
//                .antMatchers(HttpMethod.POST, URIUtils.REVIEWS_BASE_URI).hasRole("TENANT") //@PreAuthorize
//                .antMatchers(HttpMethod.PATCH, URIUtils.REVIEWS_ID_URI).hasRole("TENANT") //@PreAuthorize
//                .antMatchers(HttpMethod.GET, URIUtils.REVIEWS_ID_URI).permitAll()
//
//                // COUNTRIES ENDPOINTS
//                .antMatchers(HttpMethod.GET, URIUtils.COUNTRIES_BASE_URI).permitAll()
//                .antMatchers(HttpMethod.GET, URIUtils.COUNTRIES_ID_PROVINCES_URI).permitAll()
//                .antMatchers(HttpMethod.GET, URIUtils.COUNTRIES_ID_PROVINCES_ID_CITIES_URI).permitAll()
//
//                // FEATURES ENDPOINTS
//                .antMatchers(HttpMethod.GET, URIUtils.FEATURES_BASE_URI).permitAll()
//
//                // IMAGES ENDPOINTS
//                .antMatchers(HttpMethod.GET, URIUtils.IMAGES_BASE_URI).permitAll()
//                .antMatchers(HttpMethod.POST, URIUtils.IMAGES_BASE_URI).hasRole("OWNER")
//                .antMatchers(HttpMethod.GET, URIUtils.IMAGES_ID_URI).permitAll()
//                .antMatchers(HttpMethod.DELETE, URIUtils.IMAGES_ID_URI).access("@accessControl.canDeleteImage(#imageId)")
//
//                //  RENTALS ENDPOINTS
//                .antMatchers(HttpMethod.GET, URIUtils.RENTALS_BASE_URI).authenticated()
//                .antMatchers(HttpMethod.POST, URIUtils.RENTALS_BASE_URI).hasRole("TENANT")
//                .antMatchers(HttpMethod.GET, URIUtils.RENTALS_ID_URI).authenticated()
//                .antMatchers(HttpMethod.PATCH, URIUtils.RENTALS_ID_URI).authenticated()
//                .antMatchers(HttpMethod.GET, URIUtils.RENTALS_ID_CONTRACTS_URI).authenticated()

                .antMatchers("/**").permitAll()
                .and().exceptionHandling().authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
                .and().headers().cacheControl().disable()
                .and()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(jwtAuthorizationFilter, JwtAuthenticationFilter.class);
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring().antMatchers("/assets/**", "/favicon.ico", "/static/**");
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new RestAuthenticationEntryPoint();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler(){
        return new RestAccessDeniedHandler();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Basic CORS configuration
        configuration.addAllowedOrigin("http://pawserver.it.itba.edu.ar");
        configuration.addAllowedOrigin("http://localhost:5173");
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        // Allow all methods and headers
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");

        // Expose authentication headers
        configuration.setExposedHeaders(Arrays.asList(
                "authorization",
                "access-token",
                "refresh-token",
                "link",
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
