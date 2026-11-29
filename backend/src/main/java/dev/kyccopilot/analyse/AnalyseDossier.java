package dev.kyccopilot.analyse;

import java.time.LocalDate;
import java.util.List;

import dev.kyccopilot.controle.Alerte;
import dev.kyccopilot.controle.ScoreRisque;
import dev.kyccopilot.dossier.FormulaireClient;
import dev.kyccopilot.extraction.JustificatifExtrait;
import dev.kyccopilot.extraction.PieceIdentiteExtraite;

/** Tout ce que l'analyste a besoin de voir pour décider. */
public record AnalyseDossier(
        String dossierId,
        LocalDate dateRevue,
        FormulaireClient formulaire,
        PieceIdentiteExtraite pieceIdentite,
        JustificatifExtrait justificatifDomicile,
        List<Alerte> alertes,
        ScoreRisque score) {
}
