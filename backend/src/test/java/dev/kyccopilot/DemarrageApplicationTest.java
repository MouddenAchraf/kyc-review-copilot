package dev.kyccopilot;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dev.kyccopilot.analyse.ServiceAnalyse;
import dev.kyccopilot.extraction.ExtracteurDocuments;
import dev.kyccopilot.extraction.ExtracteurVeriteTerrain;

/**
 * Vérifie que l'application Spring démarre vraiment avec sa configuration.
 * Les tests unitaires construisent les objets à la main : ils ne voient pas une erreur de câblage
 * (une propriété mal convertie, un bean manquant). Ce test, si.
 */
@SpringBootTest(properties = "kyc.extraction.mode=demo")
class DemarrageApplicationTest {

    @Autowired
    ServiceAnalyse service;

    @Autowired
    ExtracteurDocuments extracteur;

    @Test
    void lApplicationDemarreEtAnalyseUnDossierEnModeDemo() {
        assertThat(extracteur).isInstanceOf(ExtracteurVeriteTerrain.class);
        assertThat(service.listerDossiers()).hasSize(20);
        assertThat(service.analyser("D018").alertes()).isNotEmpty();
    }
}
