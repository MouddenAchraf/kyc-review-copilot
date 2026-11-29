package dev.kyccopilot.dataset;

import java.time.LocalDate;

import dev.kyccopilot.dossier.Adresse;
import dev.kyccopilot.dossier.DossierKyc;
import dev.kyccopilot.dossier.FormulaireClient;
import dev.kyccopilot.dossier.JustificatifDomicile;
import dev.kyccopilot.dossier.PieceIdentite;

/**
 * Prend un dossier sain et y glisse une anomalie précise.
 * Les records Java sont immuables : on crée donc une copie modifiée.
 */
public class InjecteurAnomalies {

    private final FabriqueDossier fabrique;
    private final LocalDate dateRevue;

    public InjecteurAnomalies(FabriqueDossier fabrique, LocalDate dateRevue) {
        this.fabrique = fabrique;
        this.dateRevue = dateRevue;
    }

    public DossierKyc injecter(DossierKyc dossier, Anomalie anomalie) {
        PieceIdentite p = dossier.pieceIdentite();
        JustificatifDomicile j = dossier.justificatifDomicile();
        FormulaireClient f = dossier.formulaire();

        return switch (anomalie) {
            case PIECE_EXPIREE -> {
                LocalDate expiration = dateRevue.minusDays(fabrique.entre(5, 400));
                var piece = new PieceIdentite(p.type(), p.numero(), p.nom(), p.prenom(), p.dateNaissance(),
                        p.nationalite(), expiration.minusYears(10), expiration);
                yield new DossierKyc(dossier.id(), f, piece, j);
            }
            case NOM_DIFFERENT_SUR_JUSTIFICATIF -> {
                String autreNom;
                do {
                    autreNom = fabrique.nomComplet();
                } while (autreNom.equals(j.titulaire()));
                var justificatif = new JustificatifDomicile(j.emetteur(), autreNom, j.adresse(),
                        j.dateEmission(), j.montantTtc());
                yield new DossierKyc(dossier.id(), f, p, justificatif);
            }
            case ADRESSE_DIFFERENTE -> {
                Adresse autreAdresse;
                do {
                    autreAdresse = fabrique.nouvelleAdresse();
                } while (autreAdresse.equals(j.adresse()));
                var justificatif = new JustificatifDomicile(j.emetteur(), j.titulaire(), autreAdresse,
                        j.dateEmission(), j.montantTtc());
                yield new DossierKyc(dossier.id(), f, p, justificatif);
            }
            case JUSTIFICATIF_TROP_ANCIEN -> {
                var justificatif = new JustificatifDomicile(j.emetteur(), j.titulaire(), j.adresse(),
                        dateRevue.minusDays(fabrique.entre(120, 500)), j.montantTtc());
                yield new DossierKyc(dossier.id(), f, p, justificatif);
            }
            case DATE_NAISSANCE_INCOHERENTE -> {
                LocalDate autreDate = p.dateNaissance().plusYears(fabrique.entre(1, 4)).plusDays(fabrique.entre(1, 200));
                var piece = new PieceIdentite(p.type(), p.numero(), p.nom(), p.prenom(), autreDate,
                        p.nationalite(), p.dateDelivrance(), p.dateExpiration());
                yield new DossierKyc(dossier.id(), f, piece, j);
            }
            case REVENUS_INCOHERENTS -> {
                var formulaire = new FormulaireClient(f.nom(), f.prenom(), f.dateNaissance(), f.nationalite(),
                        f.adresse(), Profession.ETUDIANT.libelle, fabrique.entre(250, 600) * 1_000,
                        "Autre (non précisé)", f.personnePolitiquementExposee());
                yield new DossierKyc(dossier.id(), formulaire, p, j);
            }
        };
    }
}
