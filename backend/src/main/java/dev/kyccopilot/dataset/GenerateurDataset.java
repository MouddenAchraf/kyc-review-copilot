package dev.kyccopilot.dataset;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import dev.kyccopilot.dossier.DossierKyc;

/**
 * Génère un lot de dossiers : environ un tiers avec une anomalie,
 * chaque type d'anomalie étant représenté au moins une fois.
 */
public class GenerateurDataset {

    public record DossierGenere(DossierKyc dossier, VeriteTerrain verite) {
    }

    public List<DossierGenere> generer(int nombre, long graine, LocalDate dateRevue) {
        var random = new Random(graine);
        var fabrique = new FabriqueDossier(random, dateRevue);
        var injecteur = new InjecteurAnomalies(fabrique, dateRevue);

        // On décide d'abord quelles anomalies mettre, puis on mélange l'ordre.
        Anomalie[] types = Anomalie.values();
        int nombreAnomalies = Math.max(types.length, nombre / 3);
        List<Anomalie> plan = new ArrayList<>();
        for (int i = 0; i < nombre; i++) {
            plan.add(i < nombreAnomalies ? types[i % types.length] : null);
        }
        Collections.shuffle(plan, random);

        List<DossierGenere> resultat = new ArrayList<>();
        for (int i = 0; i < nombre; i++) {
            String id = String.format("D%03d", i + 1);
            DossierKyc dossier = fabrique.dossierSain(id);
            Anomalie anomalie = plan.get(i);
            List<Anomalie> anomalies = List.of();
            if (anomalie != null) {
                dossier = injecteur.injecter(dossier, anomalie);
                anomalies = List.of(anomalie);
            }
            var verite = new VeriteTerrain(id, anomalies, dossier.pieceIdentite(), dossier.justificatifDomicile());
            resultat.add(new DossierGenere(dossier, verite));
        }
        return resultat;
    }
}
