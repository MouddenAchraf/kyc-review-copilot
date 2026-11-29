package dev.kyccopilot.dataset;

import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Point d'entrée en ligne de commande.
 *
 * <pre>
 * cd backend
 * ./mvnw compile exec:java                                       # 20 dossiers dans ../dataset
 * ./mvnw compile exec:java -Dexec.args="../dataset 50 7"          # 50 dossiers, graine 7
 * </pre>
 */
public final class GenerateurDatasetCli {

    /** Date de revue fixe : le lot est identique quel que soit le jour où on le génère. */
    static final LocalDate DATE_REVUE = LocalDate.of(2026, 12, 1);

    private GenerateurDatasetCli() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Path sortie = Path.of(args.length > 0 ? args[0] : "../dataset");
        int nombre = args.length > 1 ? Integer.parseInt(args[1]) : 20;
        long graine = args.length > 2 ? Long.parseLong(args[2]) : 42L;

        var lot = new GenerateurDataset().generer(nombre, graine, DATE_REVUE);
        new EcrivainDataset().ecrire(lot, sortie);

        long avecAnomalie = lot.stream().filter(g -> !g.verite().estSain()).count();
        System.out.printf("%d dossiers générés dans %s (%d avec anomalie), date de revue %s%n",
                nombre, sortie.toAbsolutePath().normalize(), avecAnomalie, DATE_REVUE);
    }
}
