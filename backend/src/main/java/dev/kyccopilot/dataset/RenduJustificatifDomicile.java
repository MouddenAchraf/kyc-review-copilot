package dev.kyccopilot.dataset;

import java.io.IOException;
import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import dev.kyccopilot.dossier.JustificatifDomicile;

/** Génère une facture FICTIVE en PDF avec PDFBox. */
public class RenduJustificatifDomicile {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRANCE);

    private final PDType1Font normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private final PDType1Font gras = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    public void ecrire(JustificatifDomicile j, OutputStream sortie) throws IOException {
        try (var document = new PDDocument()) {
            var page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            float haut = page.getMediaBox().getHeight();

            try (var c = new PDPageContentStream(document, page)) {
                texte(c, gras, 18, 50, haut - 70, j.emetteur());
                texte(c, normal, 10, 50, haut - 88, "Document de démonstration - sans aucune valeur");

                texte(c, gras, 11, 330, haut - 150, j.titulaire());
                texte(c, normal, 11, 330, haut - 166, j.adresse().rue());
                texte(c, normal, 11, 330, haut - 182, j.adresse().codePostal() + " " + j.adresse().ville());

                texte(c, gras, 16, 50, haut - 250, "FACTURE");
                texte(c, normal, 11, 50, haut - 272, "Date d'émission : " + FORMAT.format(j.dateEmission()));
                texte(c, normal, 11, 50, haut - 288, "Titulaire du contrat : " + j.titulaire());
                texte(c, normal, 11, 50, haut - 304, "Adresse de consommation : " + j.adresse().surUneLigne());

                c.setLineWidth(0.8f);
                c.moveTo(50, haut - 330);
                c.lineTo(545, haut - 330);
                c.stroke();
                texte(c, normal, 11, 50, haut - 352, "Abonnement et consommation de la période");
                texte(c, gras, 12, 50, haut - 380, "Montant total TTC : " + j.montantTtc());

                c.setNonStrokingColor(0.85f, 0.85f, 0.85f);
                texte(c, gras, 60, 120, haut - 600, "SPECIMEN");
            }
            document.save(sortie);
        }
    }

    private void texte(PDPageContentStream c, PDType1Font police, float taille, float x, float y, String valeur)
            throws IOException {
        c.beginText();
        c.setFont(police, taille);
        c.newLineAtOffset(x, y);
        c.showText(compatible(police, valeur));
        c.endText();
    }

    /** Les polices standard PDF ne connaissent pas tous les caractères : on remplace ceux qui manquent. */
    private static String compatible(PDType1Font police, String valeur) {
        var sb = new StringBuilder();
        valeur.codePoints().forEach(cp -> {
            String ch = new String(Character.toChars(cp));
            try {
                police.encode(ch);
                sb.append(ch);
            } catch (IOException | IllegalArgumentException e) {
                sb.append('?');
            }
        });
        return sb.toString();
    }
}
