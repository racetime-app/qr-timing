package app.racetime.qrtiming.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Which translation each browser language gets.
 */
class LanguageResolverTest {

    private final LanguageResolver resolver = new LanguageResolver();

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "de, de",
            "de-AT, de",
            "fr-CA, fr",
            "en-GB, en",
            "he-IL, he",
            "zh-CN, zh",
            "zh-SG, zh",
            "zh-Hans, zh",
            "zh-TW, zh-Hant",
            "zh-HK, zh-Hant",
            "zh-Hant-CN, zh-Hant",
            "es, es",
            "es-ES, es",
            "es-MX, es-MX",
            "es-US, es-US",
            "es-AR, es-419",
            "es-419, es-419",
            "pt-PT, pt",
            "pt-BR, pt-BR",
            "nb-NO, nb",
            "no, no",
            "nn, nb",
            "fil-PH, fil",
    })
    void picksTheClosestTranslation(String accepted, String expected) {
        assertThat(LanguageResolver.translationFor(Locale.forLanguageTag(accepted)))
                .contains(Locale.forLanguageTag(expected));
    }

    @Test
    void hasNoTranslationForOtherLanguages() {
        assertThat(LanguageResolver.translationFor(Locale.forLanguageTag("eu"))).isEmpty();
    }

    @Test
    void takesTheFirstAcceptedLanguageWithATranslation() {
        assertThat(resolve("eu, es;q=0.8, en;q=0.5")).isEqualTo(Locale.of("es"));
    }

    @Test
    void fallsBackToEnglish() {
        assertThat(resolve("eu, ca;q=0.8")).isEqualTo(Locale.ENGLISH);
        assertThat(resolve(null)).isEqualTo(Locale.ENGLISH);
    }

    private Locale resolve(String acceptLanguage) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (acceptLanguage != null) {
            request.addHeader("Accept-Language", acceptLanguage);
        }
        return resolver.resolveLocale(request);
    }
}
