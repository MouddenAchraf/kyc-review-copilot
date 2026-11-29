package dev.kyccopilot.extraction;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import dev.kyccopilot.dossier.TypePiece;

class ExtractionControllerTest {

    private final MockMultipartFile fichier = new MockMultipartFile("fichier", "piece.png", "image/png", new byte[] {1});

    @Test
    void renvoieLaPieceExtraiteEnJson() throws Exception {
        var piece = new PieceIdentiteExtraite(TypePiece.CARTE_IDENTITE, "X1", "MARTIN", "Léa", "1990-04-12",
                "Française", "2020-01-01", "2030-01-01");
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ExtractionController(extracteur(piece, null))).build();

        mvc.perform(multipart("/api/extraction/piece-identite").file(fichier))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("MARTIN"))
                .andExpect(jsonPath("$.type").value("CARTE_IDENTITE"));
    }

    @Test
    void renvoie503SiLIANePeutPasLireLeDocument() throws Exception {
        var erreur = new ExtractionImpossibleException("Aucune clé API Claude trouvée");
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ExtractionController(extracteur(null, erreur))).build();

        mvc.perform(multipart("/api/extraction/piece-identite").file(fichier))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("Aucune clé API Claude trouvée"));
    }

    private static ExtracteurDocuments extracteur(PieceIdentiteExtraite piece, RuntimeException erreur) {
        return new ExtracteurDocuments() {
            @Override
            public PieceIdentiteExtraite lirePieceIdentite(byte[] imagePng) {
                if (erreur != null) {
                    throw erreur;
                }
                return piece;
            }

            @Override
            public JustificatifExtrait lireJustificatif(byte[] pdf) {
                throw new UnsupportedOperationException();
            }
        };
    }
}
