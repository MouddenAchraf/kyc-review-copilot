package dev.kyccopilot.dataset;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.kyccopilot.dossier.DossierKyc;

class InjecteurAnomaliesTest {

    private static final LocalDate DATE_REVUE = LocalDate.of(2026, 12, 1);

    private InjecteurAnomalies injecteur;
    private DossierKyc sain;

    @BeforeEach
    void preparer() {
        var fabrique = new FabriqueDossier(new Random(1), DATE_REVUE);
        injecteur = new InjecteurAnomalies(fabrique, DATE_REVUE);
        sain = fabrique.dossierSain("T001");
    }

    @Test
    void pieceExpiree() {
        var d = injecteur.injecter(sain, Anomalie.PIECE_EXPIREE);
        assertThat(d.pieceIdentite().dateExpiration()).isBefore(DATE_REVUE);
    }

    @Test
    void nomDifferentSurJustificatif() {
        var d = injecteur.injecter(sain, Anomalie.NOM_DIFFERENT_SUR_JUSTIFICATIF);
        assertThat(d.justificatifDomicile().titulaire())
                .isNotEqualTo(sain.formulaire().prenom() + " " + sain.formulaire().nom());
    }

    @Test
    void adresseDifferente() {
        var d = injecteur.injecter(sain, Anomalie.ADRESSE_DIFFERENTE);
        assertThat(d.justificatifDomicile().adresse()).isNotEqualTo(sain.formulaire().adresse());
    }

    @Test
    void justificatifTropAncien() {
        var d = injecteur.injecter(sain, Anomalie.JUSTIFICATIF_TROP_ANCIEN);
        assertThat(d.justificatifDomicile().dateEmission()).isBefore(DATE_REVUE.minusMonths(3));
    }

    @Test
    void dateNaissanceIncoherente() {
        var d = injecteur.injecter(sain, Anomalie.DATE_NAISSANCE_INCOHERENTE);
        assertThat(d.pieceIdentite().dateNaissance()).isNotEqualTo(d.formulaire().dateNaissance());
    }

    @Test
    void revenusIncoherents() {
        var d = injecteur.injecter(sain, Anomalie.REVENUS_INCOHERENTS);
        assertThat(d.formulaire().profession()).isEqualTo("Étudiant");
        assertThat(d.formulaire().revenusAnnuelsEuros()).isGreaterThanOrEqualTo(250_000);
    }
}
