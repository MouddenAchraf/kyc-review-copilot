package dev.kyccopilot.analyse;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.kyccopilot.extraction.ExtractionImpossibleException;

@RestController
@RequestMapping("/api/dossiers")
public class AnalyseController {

    private final ServiceAnalyse service;

    public AnalyseController(ServiceAnalyse service) {
        this.service = service;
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

    @ExceptionHandler(DossierInconnuException.class)
    public ProblemDetail dossierInconnu(DossierInconnuException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ExtractionImpossibleException.class)
    public ProblemDetail extractionImpossible(ExtractionImpossibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }
}
