package dev.kyccopilot.dataset;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import dev.kyccopilot.dossier.Adresse;
import dev.kyccopilot.dossier.DossierKyc;
import dev.kyccopilot.dossier.FormulaireClient;
import dev.kyccopilot.dossier.JustificatifDomicile;
import dev.kyccopilot.dossier.PieceIdentite;
import dev.kyccopilot.dossier.TypePiece;
import net.datafaker.Faker;

/**
 * Fabrique des dossiers KYC fictifs et parfaitement cohérents.
 * Les anomalies sont ajoutées ensuite par {@link InjecteurAnomalies}.
 *
 * <p>Tout dépend d'une graine ({@code Random}) : avec la même graine, on obtient
 * exactement les mêmes dossiers. C'est indispensable pour des tests reproductibles.
 */
public class FabriqueDossier {

    private static final List<String> EMETTEURS = List.of(
            "Électricité Horizon (société fictive)",
            "FibraNet Télécom (société fictive)",
            "Eau Claire Services (société fictive)");

    // Listes maîtrisées plutôt que 100 % aléatoires : noms courants, codes postaux cohérents avec la ville.
    private static final List<String> NOMS = List.of(
            "MARTIN", "BERNARD", "DUBOIS", "THOMAS", "ROBERT", "RICHARD", "PETIT", "DURAND", "LEROY", "MOREAU",
            "SIMON", "LAURENT", "LEFEBVRE", "MICHEL", "GARCIA", "DAVID", "BERTRAND", "ROUX", "VINCENT", "FOURNIER",
            "MOREL", "GIRARD", "ANDRE", "MERCIER", "BLANC", "GUERIN", "BOYER", "GARNIER", "CHEVALIER", "FRANCOIS",
            "BENALI", "NGUYEN", "DIALLO", "FERREIRA", "ROSSI", "EL AMRANI", "HADDAD", "LOPEZ", "MULLER", "PEREIRA");

    private static final List<String> PRENOMS = List.of(
            "Camille", "Léa", "Manon", "Chloé", "Inès", "Sarah", "Julie", "Emma", "Yasmine", "Clara",
            "Lucas", "Hugo", "Thomas", "Nathan", "Karim", "Antoine", "Julien", "Mehdi", "Louis", "Paul",
            "Nicolas", "Sophie", "Isabelle", "Pierre", "Amine", "Fatima", "Jean", "Marie", "Alexandre", "Laura");

    private record Ville(String nom, String codePostal) {
    }

    private static final List<Ville> VILLES = List.of(
            new Ville("Paris", "75011"), new Ville("Paris", "75018"), new Ville("Lyon", "69003"),
            new Ville("Marseille", "13006"), new Ville("Toulouse", "31000"), new Ville("Nantes", "44000"),
            new Ville("Bordeaux", "33000"), new Ville("Lille", "59000"), new Ville("Strasbourg", "67000"),
            new Ville("Montpellier", "34000"), new Ville("Rennes", "35000"), new Ville("Grenoble", "38000"),
            new Ville("Nice", "06000"), new Ville("Dijon", "21000"), new Ville("Angers", "49000"));

    private static final List<String> NATIONALITES = List.of(
            "Française", "Française", "Française", "Française", "Belge", "Italienne", "Marocaine", "Portugaise");

    private static final List<String> ORIGINES_FONDS = List.of(
            "Salaires", "Épargne personnelle", "Pension de retraite", "Vente d'un bien immobilier");

    private final Random random;
    private final Faker faker;
    private final LocalDate dateRevue;

    public FabriqueDossier(Random random, LocalDate dateRevue) {
        this.random = random;
        this.faker = new Faker(Locale.FRANCE, random);
        this.dateRevue = dateRevue;
    }

    public DossierKyc dossierSain(String id) {
        String nom = choisir(NOMS);
        String prenom = choisir(PRENOMS);
        Profession profession = Profession.values()[random.nextInt(Profession.values().length)];
        LocalDate dateNaissance = dateNaissancePour(profession);
        String nationalite = choisir(NATIONALITES);
        Adresse adresse = nouvelleAdresse();

        var formulaire = new FormulaireClient(
                nom, prenom, dateNaissance, nationalite, adresse,
                profession.libelle,
                entre(profession.revenuMin, profession.revenuMax) / 100 * 100,
                profession == Profession.RETRAITE ? "Pension de retraite" : choisir(ORIGINES_FONDS),
                random.nextInt(20) == 0); // environ 1 client sur 20 est une PPE (facteur de risque, pas une anomalie)

        LocalDate delivrance = dateRevue.minusDays(entre(30, 9 * 365));
        var piece = new PieceIdentite(
                random.nextBoolean() ? TypePiece.CARTE_IDENTITE : TypePiece.PASSEPORT,
                numeroDePiece(),
                nom, prenom, dateNaissance, nationalite,
                delivrance, delivrance.plusYears(10));

        var justificatif = new JustificatifDomicile(
                choisir(EMETTEURS),
                prenom + " " + nom,
                adresse,
                dateRevue.minusDays(entre(3, 75)),
                String.format(Locale.FRANCE, "%.2f €", entre(2_500, 18_000) / 100.0));

        return new DossierKyc(id, formulaire, piece, justificatif);
    }

    Adresse nouvelleAdresse() {
        Ville ville = choisir(VILLES);
        // Datafaker fournit des noms de rue français réalistes.
        return new Adresse(entre(1, 180) + " " + faker.address().streetName(), ville.codePostal(), ville.nom(), "France");
    }

    String nomComplet() {
        return choisir(PRENOMS) + " " + choisir(NOMS);
    }

    int entre(int minInclus, int maxInclus) {
        return minInclus + random.nextInt(maxInclus - minInclus + 1);
    }

    private LocalDate dateNaissancePour(Profession profession) {
        int ageMin = switch (profession) {
            case ETUDIANT -> 18;
            case RETRAITE -> 63;
            default -> 24;
        };
        int ageMax = switch (profession) {
            case ETUDIANT -> 25;
            case RETRAITE -> 85;
            default -> 62;
        };
        return dateRevue.minusYears(entre(ageMin, ageMax)).minusDays(entre(0, 364));
    }

    private String numeroDePiece() {
        String alphabet = "ABCDEFGHJKLMNPRSTUVWXYZ0123456789";
        var sb = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    private <T> T choisir(List<T> valeurs) {
        return valeurs.get(random.nextInt(valeurs.size()));
    }
}
