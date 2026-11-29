package dev.kyccopilot.extraction;

/**
 * Lit les documents d'un dossier.
 * C'est une interface : en production c'est Claude, dans les tests c'est un faux extracteur.
 */
public interface ExtracteurDocuments {

    PieceIdentiteExtraite lirePieceIdentite(byte[] imagePng);

    JustificatifExtrait lireJustificatif(byte[] pdf);
}
