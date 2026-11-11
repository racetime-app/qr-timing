package app.racetime.qrtiming.config;

import app.racetime.qrtiming.web.LanguageResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Shows the pages in the athlete's language, see {@link LanguageResolver}.
 *
 * <p>Spring MVC finds the resolver by its bean name, {@code localeResolver}. Implementing {@link WebMvcConfigurer}
 * also brings this configuration into {@code @WebMvcTest} slices, so tests render the pages as the app does.
 */
@Configuration
public class LanguageConfig implements WebMvcConfigurer {

    @Bean(name = DispatcherServlet.LOCALE_RESOLVER_BEAN_NAME)
    public LocaleResolver localeResolver() {
        return new LanguageResolver();
    }
}
