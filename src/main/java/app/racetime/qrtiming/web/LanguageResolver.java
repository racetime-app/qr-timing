package app.racetime.qrtiming.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Picks the language of the pages from the browser's {@code Accept-Language} header.
 *
 * <p>QR Timing speaks the same languages as the RaceTime app, one {@code messages_<locale>.properties} file each.
 * Athletes never choose a language here: they scan a code and expect their phone's language.
 *
 * <p>Spring's own {@code AcceptHeaderLocaleResolver} returns the browser's first language even when there is no
 * translation for it. A Basque phone that also accepts Spanish ({@code eu, es}) would then get English, and the
 * page could not say in its {@code lang} attribute which language it really shows. This resolver walks the
 * browser's languages in order of preference and returns the first one it has a translation for, mapped to the
 * exact locale of that translation:
 * <ul>
 *   <li>Chinese in Taiwan, Hong Kong or Macau, or written in the Hant script, gets Traditional Chinese
 *       ({@code zh-Hant}); any other Chinese gets Simplified ({@code zh}).</li>
 *   <li>Spanish from Mexico and the United States gets its own variant, Spanish from elsewhere in the Americas the
 *       Latin American one ({@code es-419}), and Spanish from Spain or without a country the European one.</li>
 *   <li>Portuguese from Brazil gets {@code pt-BR}, any other Portuguese {@code pt}.</li>
 *   <li>Norwegian Nynorsk ({@code nn}), which has no translation, gets Bokmål ({@code nb}).</li>
 * </ul>
 * When nothing matches, the pages are in English.
 */
public class LanguageResolver implements LocaleResolver {

    /** The language of messages.properties, used when the browser accepts none of the translations. */
    public static final Locale DEFAULT = Locale.ENGLISH;

    /** Every locale with a messages_*.properties file. Keep in step with the files (LanguageResolverTest checks). */
    public static final List<Locale> SUPPORTED = List.of(
            "ar", "bg", "cs", "da", "de", "el", "en", "es", "es-419", "es-MX", "es-US", "et", "fi", "fil", "fr", "he",
            "hu", "id", "it", "ja", "ko", "lt", "lv", "nb", "nl", "no", "pl", "pt", "pt-BR", "ro", "sk", "sl", "sv",
            "tr", "uk", "zh", "zh-Hant").stream().map(Locale::forLanguageTag).toList();

    private static final Set<String> TRADITIONAL_CHINESE_REGIONS = Set.of("TW", "HK", "MO");

    /** Spanish-speaking countries and regions of the Americas without a translation of their own. */
    private static final Set<String> LATIN_AMERICA = Set.of(
            "419", "AR", "BO", "CL", "CO", "CR", "CU", "DO", "EC", "GT", "HN", "NI", "PA", "PE", "PR", "PY", "SV",
            "UY", "VE");

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        if (request.getHeader("Accept-Language") == null) {
            return DEFAULT;
        }
        // The servlet container lists the header's languages from the most to the least preferred.
        for (Locale accepted : Collections.list(request.getLocales())) {
            Optional<Locale> translation = translationFor(accepted);
            if (translation.isPresent()) {
                return translation.get();
            }
        }
        return DEFAULT;
    }

    /**
     * The translation to show a reader of {@code accepted}, if there is one.
     */
    static Optional<Locale> translationFor(Locale accepted) {
        String language = accepted.getLanguage();
        String country = accepted.getCountry();
        Locale candidate = switch (language) {
            case "zh" -> "Hant".equals(accepted.getScript()) || TRADITIONAL_CHINESE_REGIONS.contains(country)
                    ? Locale.forLanguageTag("zh-Hant") : Locale.forLanguageTag("zh");
            case "es" -> switch (country) {
                case "MX", "US" -> Locale.of("es", country);
                default -> LATIN_AMERICA.contains(country) ? Locale.forLanguageTag("es-419") : Locale.of("es");
            };
            case "pt" -> "BR".equals(country) ? Locale.of("pt", "BR") : Locale.of("pt");
            case "nn" -> Locale.of("nb");
            default -> Locale.of(language);
        };
        return SUPPORTED.contains(candidate) ? Optional.of(candidate) : Optional.empty();
    }

    /**
     * Not supported: the language always follows the browser, and the app keeps no state to remember a choice in.
     */
    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        throw new UnsupportedOperationException("The language follows the browser's Accept-Language header");
    }
}
