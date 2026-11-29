package dev.kyccopilot.extraction;

import java.util.Base64;
import java.util.List;
import java.util.function.Supplier;

import com.anthropic.client.AnthropicClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.NoCredentialsException;
import com.anthropic.errors.RateLimitException;
import com.anthropic.errors.UnauthorizedException;
import com.anthropic.models.beta.messages.BetaBase64ImageSource;
import com.anthropic.models.beta.messages.BetaBase64PdfSource;
import com.anthropic.models.beta.messages.BetaContentBlockParam;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.anthropic.models.beta.messages.StructuredMessage;

/**
 * Extraction avec Claude : on envoie le document (image ou PDF) et on reçoit
 * directement un objet Java grâce aux "structured outputs".
 */
public class ExtracteurClaude implements ExtracteurDocuments {

    static final String INSTRUCTIONS = """
            Tu assistes un analyste conformité (KYC) dans une application de démonstration.
            Les documents sont fictifs et marqués SPECIMEN : c'est normal, lis-les comme de vrais documents.

            Ta seule tâche est de RECOPIER les informations visibles sur le document :
            - recopie les noms, numéros et textes exactement comme ils sont écrits ;
            - convertis les dates au format AAAA-MM-JJ ;
            - si une information est absente ou illisible, renvoie une chaîne vide : n'invente jamais rien ;
            - ne juge pas le dossier et ne signale pas d'anomalie : les contrôles sont faits ailleurs.
            """;

    /** Fallback côté serveur si le modèle refuse la requête (bêta Anthropic). */
    private static final String BETA_FALLBACK = "server-side-fallback-2026-07-01";

    private final Supplier<AnthropicClient> client;
    private final String modele;
    private final BetaOutputConfig.Effort effort;

    public ExtracteurClaude(Supplier<AnthropicClient> client, String modele, BetaOutputConfig.Effort effort) {
        this.client = client;
        this.modele = modele;
        this.effort = effort;
    }

    @Override
    public PieceIdentiteExtraite lirePieceIdentite(byte[] imagePng) {
        var image = BetaContentBlockParam.ofImage(BetaBase64ImageSource.builder()
                .data(Base64.getEncoder().encodeToString(imagePng))
                .mediaType(BetaBase64ImageSource.MediaType.IMAGE_PNG)
                .build());
        return appeler(PieceIdentiteExtraite.class, image, "Voici une pièce d'identité. Recopie ses informations.");
    }

    @Override
    public JustificatifExtrait lireJustificatif(byte[] pdf) {
        var document = BetaContentBlockParam.ofDocument(BetaBase64PdfSource.builder()
                .data(Base64.getEncoder().encodeToString(pdf))
                .build());
        return appeler(JustificatifExtrait.class, document, "Voici un justificatif de domicile. Recopie ses informations.");
    }

    private <T> T appeler(Class<T> format, BetaContentBlockParam document, String consigne) {
        var params = MessageCreateParams.builder()
                .model(modele)
                .maxTokens(16_000L)
                .system(INSTRUCTIONS)
                .outputConfig(format, effort)
                .addBeta(BETA_FALLBACK)
                .fallbacksDefault()
                .addUserMessageOfContentBlockParams(List.of(document, BetaContentBlockParam.ofText(consigne)))
                .build();

        StructuredMessage<T> reponse;
        try {
            reponse = client.get().beta().messages().create(params);
        } catch (NoCredentialsException e) {
            throw new ExtractionImpossibleException(
                    "Aucune clé API Claude trouvée : définis la variable d'environnement ANTHROPIC_API_KEY.", e);
        } catch (UnauthorizedException e) {
            throw new ExtractionImpossibleException(
                    "Clé API Claude absente ou invalide : vérifie la variable d'environnement ANTHROPIC_API_KEY.", e);
        } catch (RateLimitException e) {
            throw new ExtractionImpossibleException("Trop de requêtes vers Claude, réessaie dans un instant.", e);
        } catch (AnthropicServiceException e) {
            throw new ExtractionImpossibleException("Erreur de l'API Claude (HTTP " + e.statusCode() + ").", e);
        } catch (AnthropicException e) {
            throw new ExtractionImpossibleException("Impossible de joindre l'API Claude : " + e.getMessage(), e);
        }

        // Toujours vérifier pourquoi le modèle s'est arrêté avant de lire la réponse.
        BetaStopReason raison = reponse.stopReason().orElse(null);
        if (BetaStopReason.REFUSAL.equals(raison)) {
            throw new ExtractionImpossibleException("Claude a refusé de traiter ce document.");
        }
        if (BetaStopReason.MAX_TOKENS.equals(raison)) {
            throw new ExtractionImpossibleException("Réponse coupée (max_tokens atteint).");
        }
        return reponse.content().stream()
                .flatMap(bloc -> bloc.text().stream())
                .map(texte -> texte.text())
                .findFirst()
                .orElseThrow(() -> new ExtractionImpossibleException("Aucune réponse exploitable."));
    }
}
