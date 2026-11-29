package dev.kyccopilot.extraction;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/extraction")
public class ExtractionController {

    private final ExtracteurDocuments extracteur;

    public ExtractionController(ExtracteurDocuments extracteur) {
        this.extracteur = extracteur;
    }

    @PostMapping(value = "/piece-identite", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PieceIdentiteExtraite pieceIdentite(@RequestParam("fichier") MultipartFile fichier) throws IOException {
        return extracteur.lirePieceIdentite(fichier.getBytes());
    }

    @PostMapping(value = "/justificatif", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public JustificatifExtrait justificatif(@RequestParam("fichier") MultipartFile fichier) throws IOException {
        return extracteur.lireJustificatif(fichier.getBytes());
    }

    @ExceptionHandler(ExtractionImpossibleException.class)
    public ProblemDetail extractionImpossible(ExtractionImpossibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }
}
