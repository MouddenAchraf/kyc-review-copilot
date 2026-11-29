package dev.kyccopilot.controle;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dev.kyccopilot.dossier.FormulaireClient;
import dev.kyccopilot.extraction.JustificatifExtrait;
import dev.kyccopilot.extraction.PieceIdentiteExtraite;

/**
 * Les contrôles de cohérence d'un dossier KYC.
 *
 * <p>Point clé : ce code est 100 % déterministe. L'IA lit les documents (étape 2),
 * mais c'est du Java classique, testable et auditable, qui décide s'il y a une incohérence.
 * Un régulateur peut relire ces règles ; il ne peut pas relire les poids d'un modèle.
 */
public class ControlesCoherence {

    /** Ancienneté maximale d'un justificatif de domicile. */
    static final int MOIS_MAX_JUSTIFICATIF = 3;

    /**
     * Revenus annuels au-delà desquels la profession déclarée devient peu plausible.
     * Référentiel volontairement simple pour la démo.
     */
    static final Map<String, Integer> PLAFOND_REVENUS_PAR_PROFESSION = Map.of(
            "ETUDIANT", 30_000,
            "RETRAITE", 150_000);
    static final int PLAFOND_REVENUS_PAR_DEFAUT = 300_000;

    public List<Alerte> controler(FormulaireClient formulaire, PieceIdentiteExtraite piece,
            JustificatifExtrait justificatif, LocalDate dateRevue) {
        List<Alerte> alertes = new ArrayList<>();
        controlerLisibilite(piece, justificatif, alertes);
        controlerPiece(formulaire, piece, dateRevue, alertes);
        controlerJustificatif(formulaire, justificatif, dateRevue, alertes);
        controlerRevenus(formulaire, alertes);
        return alertes;
    }

    private void controlerLisibilite(PieceIdentiteExtraite p, JustificatifExtrait j, List<Alerte> alertes) {
        List<String> manquants = new ArrayList<>();
        if (Texte.estVide(p.nom())) manquants.add("nom (pièce)");
        if (date(p.dateNaissance()) == null) manquants.add("date de naissance (pièce)");
        if (date(p.dateExpiration()) == null) manquants.add("date d'expiration (pièce)");
        if (Texte.estVide(j.titulaire())) manquants.add("titulaire (justificatif)");
        if (date(j.dateEmission()) == null) manquants.add("date d'émission (justificatif)");
        if (!manquants.isEmpty()) {
            alertes.add(Alerte.de(CodeAlerte.CHAMP_ILLISIBLE,
                    "Certaines informations n'ont pas pu être lues sur les documents.",
                    String.join(", ", manquants)));
        }
    }

    private void controlerPiece(FormulaireClient f, PieceIdentiteExtraite p, LocalDate dateRevue,
            List<Alerte> alertes) {
        LocalDate expiration = date(p.dateExpiration());
        if (expiration != null && expiration.isBefore(dateRevue)) {
            alertes.add(Alerte.de(CodeAlerte.PIECE_EXPIREE,
                    "La pièce d'identité est expirée.",
                    "Expirée le " + expiration + ", revue le " + dateRevue));
        }
        if (!Texte.estVide(p.nom())
                && !(Texte.memeTexte(p.nom(), f.nom()) && Texte.contientTousLesMots(p.prenom(), f.prenom()))) {
            alertes.add(Alerte.de(CodeAlerte.NOM_DIFFERENT_SUR_PIECE,
                    "L'identité sur la pièce ne correspond pas au formulaire.",
                    "Pièce : " + p.prenom() + " " + p.nom() + " / Formulaire : " + f.prenom() + " " + f.nom()));
        }
        LocalDate naissance = date(p.dateNaissance());
        if (naissance != null && !naissance.equals(f.dateNaissance())) {
            alertes.add(Alerte.de(CodeAlerte.DATE_NAISSANCE_INCOHERENTE,
                    "La date de naissance de la pièce diffère de celle déclarée.",
                    "Pièce : " + naissance + " / Formulaire : " + f.dateNaissance()));
        }
    }

    private void controlerJustificatif(FormulaireClient f, JustificatifExtrait j, LocalDate dateRevue,
            List<Alerte> alertes) {
        if (!Texte.estVide(j.titulaire()) && !Texte.contientTousLesMots(j.titulaire(), f.prenom(), f.nom())) {
            alertes.add(Alerte.de(CodeAlerte.NOM_DIFFERENT_SUR_JUSTIFICATIF,
                    "Le titulaire du justificatif n'est pas le client.",
                    "Justificatif : " + j.titulaire() + " / Client : " + f.prenom() + " " + f.nom()));
        }
        boolean memeAdresse = Texte.memeTexte(j.rue(), f.adresse().rue())
                && Texte.memeTexte(j.codePostal(), f.adresse().codePostal())
                && Texte.memeTexte(j.ville(), f.adresse().ville());
        if (!memeAdresse) {
            alertes.add(Alerte.de(CodeAlerte.ADRESSE_DIFFERENTE,
                    "L'adresse du justificatif ne correspond pas à l'adresse déclarée.",
                    "Justificatif : " + j.rue() + ", " + j.codePostal() + " " + j.ville()
                            + " / Formulaire : " + f.adresse().surUneLigne()));
        }
        LocalDate emission = date(j.dateEmission());
        if (emission != null && emission.isBefore(dateRevue.minusMonths(MOIS_MAX_JUSTIFICATIF))) {
            alertes.add(Alerte.de(CodeAlerte.JUSTIFICATIF_TROP_ANCIEN,
                    "Le justificatif de domicile a plus de " + MOIS_MAX_JUSTIFICATIF + " mois.",
                    "Émis le " + emission + ", revue le " + dateRevue));
        }
    }

    private void controlerRevenus(FormulaireClient f, List<Alerte> alertes) {
        int plafond = PLAFOND_REVENUS_PAR_PROFESSION.getOrDefault(Texte.normaliser(f.profession()),
                PLAFOND_REVENUS_PAR_DEFAUT);
        if (f.revenusAnnuelsEuros() > plafond) {
            alertes.add(Alerte.de(CodeAlerte.REVENUS_INCOHERENTS,
                    "Les revenus déclarés sont peu plausibles pour la profession.",
                    f.revenusAnnuelsEuros() + " € par an pour « " + f.profession() + " » (plafond " + plafond
                            + " €), origine des fonds : " + f.origineDesFonds()));
        }
    }

    /** Une date absente ou mal formée donne null : c'est le contrôle de lisibilité qui le signale. */
    private static LocalDate date(String valeur) {
        if (Texte.estVide(valeur)) {
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
