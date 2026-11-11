package app.racetime.qrtiming.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.DynamicTest;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Every messages_*.properties file is a complete, well-formed translation of messages.properties.
 */
class TranslationsTest {

    /** Texts that go through java.text.MessageFormat: the ones with arguments, and the validation messages. */
    private static boolean usesMessageFormat(String key) {
        return key.equals("checkpoint.numbered") || Stream.of("NotBlank.", "Pattern.", "Size.").anyMatch(key::startsWith);
    }

    @Test
    void thereIsAFileForEverySupportedLanguage() throws IOException {
        Set<String> expected = LanguageResolver.SUPPORTED.stream()
                .filter(locale -> !locale.equals(LanguageResolver.DEFAULT))
                .map(TranslationsTest::bundleSuffix)
                .collect(Collectors.toSet());

        assertThat(translations().keySet()).isEqualTo(expected);
    }

    @TestFactory
    Stream<DynamicTest> everyFileHasTheSameTexts() throws IOException {
        Properties english = load(new PathMatchingResourcePatternResolver().getResource("classpath:messages.properties"));
        return translations().entrySet().stream().map(entry -> DynamicTest.dynamicTest(entry.getKey(), () -> {
            Properties translated = load(entry.getValue());
            assertThat(translated.stringPropertyNames()).isEqualTo(english.stringPropertyNames());
            for (String key : english.stringPropertyNames()) {
                String text = translated.getProperty(key);
                assertThat(text).as(key).isNotBlank();
                if (english.getProperty(key).contains("{0}")) {
                    assertThat(text).as(key).contains("{0}");
                }
                if (usesMessageFormat(key)) {
                    // A single ' starts a quoted section in MessageFormat and would vanish from the page.
                    assertThat(text.replace("''", "")).as(key + ": write '' for an apostrophe").doesNotContain("'");
                }
            }
        }));
    }

    /** messages_<suffix>.properties for each translation, by suffix ("de", "pt_BR", "zh_Hant"). */
    private static Map<String, Resource> translations() throws IOException {
        Resource[] files = new PathMatchingResourcePatternResolver().getResources("classpath*:messages_*.properties");
        return Arrays.stream(files).collect(Collectors.toMap(
                file -> file.getFilename().replaceFirst("^messages_(.+)\\.properties$", "$1"),
                file -> file,
                (a, b) -> a,
                TreeMap::new));
    }

    /** The suffix ResourceBundle looks for: language, then script or country, joined by "_". */
    private static String bundleSuffix(Locale locale) {
        return Stream.of(locale.getLanguage(), locale.getScript(), locale.getCountry())
                .filter(part -> !part.isEmpty())
                .collect(Collectors.joining("_"));
    }

    private static Properties load(Resource file) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }
}
