package dev.kyccopilot.extraction;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import com.anthropic.models.beta.messages.BetaOutputConfig;

/**
 * Vrai appel à l'API Claude sur le dossier D018 (pièce expirée).
 * Ne tourne que si ANTHROPIC_API_KEY est définie : il est donc ignoré en CI.
 */
@EnabledIfEnvironmentVariable(named = "ANTHROPIC_API_KEY", matches = ".+")
class ExtracteurClaudeLiveTest {

    private final ExtracteurClaude extracteur = new ExtracteurClaude(ConfigurationClaude.clientParesseux(),
            "claude-opus-5-5", BetaOutputConfig.Effort.LOW);
    private final Path d018 = Path.of("../dataset/dossiers/D018");

    @Test
    void litLaPieceDIdentite() throws Exception {
        var piece = extracteur.lirePieceIdentite(Files.readAllBytes(d018.resolve("piece-identite.png")));
        assertThat(piece.nom()).isEqualTo("BOYER");
        assertThat(piece.dateExpiration()).isEqualTo("2026-11-16");
    }

    @Test
    void litLeJustificatif() throws Exception {
        var justificatif = extracteur.lireJustificatif(Files.readAllBytes(d018.resolve("justificatif-domicile.pdf")));
        assertThat(justificatif.titulaire()).isEqualToIgnoringCase("Amine BOYER");
    }
}
