package dev.kyccopilot.dossier;

public record Adresse(String rue, String codePostal, String ville, String pays) {

    /** Adresse sur une ligne, telle qu'elle apparaît sur un document. */
    public String surUneLigne() {
        return rue + ", " + codePostal + " " + ville;
    }
}
