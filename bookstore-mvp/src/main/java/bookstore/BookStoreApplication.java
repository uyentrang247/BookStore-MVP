package bookstore;

import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableSalespoint
public class BookStoreApplication {

    private static final String LOGIN_ROUTE = "/login";

    public static void main(String[] args) {
        SpringApplication.run(BookStoreApplication.class, args);
    }

    @Configuration
    static class BookStoreWebConfiguration implements WebMvcConfigurer {
        @Override
        public void addViewControllers(ViewControllerRegistry registry) {
            registry.addViewController(LOGIN_ROUTE).setViewName("login");
        }
    }

    @Configuration
    @ConditionalOnWebApplication
    static class WebSecurityConfiguration {
        @Bean
        SecurityFilterChain bookStoreSecurity(HttpSecurity http) throws Exception {
            return http
                    .headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
                    .csrf(AbstractHttpConfigurer::disable)
                    .formLogin(login -> login
                            .loginPage(LOGIN_ROUTE)
                            .loginProcessingUrl(LOGIN_ROUTE)
                            .defaultSuccessUrl("/books", true))
                    .logout(logout -> logout
                            .logoutUrl("/logout")
                            .logoutSuccessUrl("/books"))
                    .build();
        }
    }
}
