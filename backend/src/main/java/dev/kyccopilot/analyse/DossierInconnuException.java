package dev.kyccopilot.analyse;

public class DossierInconnuException extends RuntimeException {

    public DossierInconnuException(String dossierId) {
        super("Dossier inconnu : " + dossierId);
    }
}
