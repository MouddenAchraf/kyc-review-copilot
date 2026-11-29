package dev.kyccopilot.extraction;

import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.beta.messages.BetaOutputConfig;

@Configuration
public class ConfigurationClaude {

    /**
     * Le client est créé au premier appel seulement : l'application démarre même sans clé API
     * (utile pour la CI et pour développer le front).
     */
    @Bean
    public ExtracteurDocuments extracteurDocuments(
            @Value("${kyc.extraction.mode}") String mode,
            @Value("${kyc.claude.modele}") String modele,
            @Value("${kyc.claude.effort}") String effort,
            @Value("${kyc.dataset.chemin}") String dataset) {
        if ("demo".equalsIgnoreCase(mode)) {
            return new ExtracteurVeriteTerrain(Path.of(dataset));
        }
        return new ExtracteurClaude(clientParesseux(), modele,
                BetaOutputConfig.Effort.of(effort.toLowerCase(Locale.ROOT)));
    }

    /** Pour que le front sache s'il affiche une lecture par l'IA ou le mode démo. */
    @Bean
    public ModeExtraction modeExtraction(@Value("${kyc.extraction.mode}") String mode,
            @Value("${kyc.claude.modele}") String modele) {
        return "demo".equalsIgnoreCase(mode) ? new ModeExtraction("demo", "vérité terrain (sans IA)")
                : new ModeExtraction("claude", modele);
    }

    public record ModeExtraction(String mode, String description) {
    }

    static Supplier<AnthropicClient> clientParesseux() {
        return new Supplier<>() {
            private AnthropicClient client;

            @Override
            public synchronized AnthropicClient get() {
                if (client == null) {
                    client = AnthropicOkHttpClient.fromEnv(); // lit ANTHROPIC_API_KEY
                }
                return client;
            }
        };
    }
}
