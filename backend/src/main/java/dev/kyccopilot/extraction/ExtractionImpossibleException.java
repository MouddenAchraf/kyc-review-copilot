package dev.kyccopilot.extraction;

/** L'IA n'a pas pu lire le document (refus, réponse coupée, clé API absente...). */
public class ExtractionImpossibleException extends RuntimeException {

    public ExtractionImpossibleException(String message) {
        super(message);
    }

    public ExtractionImpossibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
