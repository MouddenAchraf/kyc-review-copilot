package dev.kyccopilot.analyse;

import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.kyccopilot.controle.Recommandation;
import dev.kyccopilot.extraction.ConfigurationClaude.ModeExtraction;
import dev.kyccopilot.extraction.ExtractionImpossibleException;

@RestController
@RequestMapping("/api/dossiers")
public class AnalyseController {

    private final ServiceAnalyse service;
    private final JournalDecisions journal;
    private final ModeExtraction mode;

    public AnalyseController(ServiceAnalyse service, JournalDecisions journal, ModeExtraction mode) {
        this.service = service;
        this.journal = journal;
        this.mode = mode;
    }

    @GetMapping
    public List<String> lister() {
        return service.listerDossiers();
    }

    /** POST et non GET : chaque analyse appelle l'API Claude (ça coûte, ce n'est pas une simple lecture). */
    @PostMapping("/{id}/analyse")
    public AnalyseDossier analyser(@PathVariable String id) {
        return service.analyser(id);
    }

    @GetMapping("/{id}/documents/piece-identite")
    public ResponseEntity<byte[]> pieceIdentite(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(service.document(id, ServiceAnalyse.Document.PIECE_IDENTITE));
    }

    @GetMapping("/{id}/documents/justificatif-domicile")
    public ResponseEntity<byte[]> justificatif(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .body(service.document(id, ServiceAnalyse.Document.JUSTIFICATIF_DOMICILE));
    }

    public record DemandeDecision(@NotNull Recommandation decision, @Size(max = 2000) String commentaire,
            Recommandation recommandationOutil) {
    }

    @PostMapping("/{id}/decision")
    public Decision decider(@PathVariable String id, @Valid @RequestBody DemandeDecision demande) {
        service.listerDossiers().stream().filter(id::equals).findFirst()
                .orElseThrow(() -> new DossierInconnuException(id));
        return journal.enregistrer(new Decision(id, demande.decision(), demande.commentaire(),
                demande.recommandationOutil(), Instant.now()));
    }

    @GetMapping("/{id}/decisions")
    public List<Decision> decisions(@PathVariable String id) {
        return journal.historique(id);
    }

    @GetMapping("/mode-extraction")
    public ModeExtraction modeExtraction() {
        return mode;
    }

    @ExceptionHandler(DossierInconnuException.class)
    public ProblemDetail dossierInconnu(DossierInconnuException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ExtractionImpossibleException.class)
    public ProblemDetail extractionImpossible(ExtractionImpossibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }
}
