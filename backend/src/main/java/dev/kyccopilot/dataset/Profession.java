package dev.kyccopilot.dataset;

/** Quelques professions avec une fourchette de revenus annuels réaliste. */
enum Profession {
    INFIRMIER("Infirmier", 26_000, 42_000),
    DEVELOPPEUR("Développeur informatique", 38_000, 75_000),
    ENSEIGNANT("Enseignant", 28_000, 48_000),
    ARTISAN("Artisan boulanger", 22_000, 45_000),
    COMMERCIAL("Commercial", 30_000, 70_000),
    COMPTABLE("Comptable", 32_000, 60_000),
    MEDECIN("Médecin généraliste", 70_000, 140_000),
    RETRAITE("Retraité", 15_000, 40_000),
    ETUDIANT("Étudiant", 0, 12_000);

    final String libelle;
    final int revenuMin;
    final int revenuMax;

    Profession(String libelle, int revenuMin, int revenuMax) {
        this.libelle = libelle;
        this.revenuMin = revenuMin;
        this.revenuMax = revenuMax;
    }
}
