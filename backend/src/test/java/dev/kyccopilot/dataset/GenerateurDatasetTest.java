package dev.kyccopilot.dataset;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.kyccopilot.dataset.GenerateurDataset.DossierGenere;

class GenerateurDatasetTest {

    private static final LocalDate DATE_REVUE = LocalDate.of(2026, 12, 1);
    private final GenerateurDataset generateur = new GenerateurDataset();

    @Test
    void memeGraineMemesDossiers() {
        assertThat(generateur.generer(20, 42, DATE_REVUE)).isEqualTo(generateur.generer(20, 42, DATE_REVUE));
    }

    @Test
    void chaqueTypeDAnomalieEstPresentAuMoinsUneFois() {
        var presentes = EnumSet.noneOf(Anomalie.class);
        generateur.generer(20, 42, DATE_REVUE).forEach(g -> presentes.addAll(g.verite().anomalies()));
        assertThat(presentes).containsExactlyInAnyOrder(Anomalie.values());
    }

    @Test
    void lesDossiersSainsSontVraimentCoherents() {
        List<DossierGenere> sains = generateur.generer(50, 7, DATE_REVUE).stream()
                .filter(g -> g.verite().estSain())
                .toList();

        assertThat(sains).isNotEmpty().allSatisfy(g -> {
            var f = g.dossier().formulaire();
            var p = g.dossier().pieceIdentite();
            var j = g.dossier().justificatifDomicile();
            assertThat(p.nom()).isEqualTo(f.nom());
            assertThat(p.dateNaissance()).isEqualTo(f.dateNaissance());
            assertThat(p.dateExpiration()).isAfter(DATE_REVUE);
            assertThat(j.titulaire()).isEqualTo(f.prenom() + " " + f.nom());
            assertThat(j.adresse()).isEqualTo(f.adresse());
            assertThat(j.dateEmission()).isAfter(DATE_REVUE.minusMonths(3));
        });
    }
}
