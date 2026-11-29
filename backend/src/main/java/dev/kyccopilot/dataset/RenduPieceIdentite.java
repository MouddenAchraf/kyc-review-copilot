package dev.kyccopilot.dataset;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.time.format.DateTimeFormatter;

import dev.kyccopilot.dossier.PieceIdentite;
import dev.kyccopilot.dossier.TypePiece;

/**
 * Dessine une pièce d'identité FICTIVE en PNG avec Java2D.
 * Le design est volontairement générique : on n'imite aucun document officiel.
 */
public class RenduPieceIdentite {

    private static final int LARGEUR = 1012;
    private static final int HAUTEUR = 638;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public BufferedImage dessiner(PieceIdentite piece) {
        var image = new BufferedImage(LARGEUR, HAUTEUR, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean passeport = piece.type() == TypePiece.PASSEPORT;
        Color teinte = passeport ? new Color(122, 38, 58) : new Color(36, 84, 140);

        // Fond
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, LARGEUR, HAUTEUR);
        g.setPaint(new GradientPaint(0, 0, new Color(232, 240, 248), LARGEUR, HAUTEUR, new Color(245, 236, 240)));
        g.fill(new RoundRectangle2D.Double(8, 8, LARGEUR - 16, HAUTEUR - 16, 40, 40));

        // Bandeau titre
        g.setColor(teinte);
        g.fillRect(8, 30, LARGEUR - 16, 80);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
        g.drawString(passeport ? "PASSEPORT FICTIF" : "CARTE D'IDENTITÉ FICTIVE", 40, 82);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        g.drawString("République de Démonstration", LARGEUR - 290, 82);

        // Photo : simple silhouette
        g.setColor(new Color(200, 205, 212));
        g.fillRect(40, 140, 230, 290);
        g.setClip(40, 140, 230, 290); // on ne dessine qu'à l'intérieur du cadre photo
        g.setColor(new Color(150, 158, 168));
        g.fill(new Ellipse2D.Double(105, 175, 100, 120));
        g.fill(new Ellipse2D.Double(65, 300, 180, 160));
        g.setClip(null);

        // Champs
        int x = 310;
        int y = 160;
        y = champ(g, "Nom", piece.nom(), x, y);
        y = champ(g, "Prénom(s)", piece.prenom(), x, y);
        y = champ(g, "Date de naissance", FORMAT.format(piece.dateNaissance()), x, y);
        y = champ(g, "Nationalité", piece.nationalite(), x, y);
        champ(g, "N° du document", piece.numero(), x, y);
        champ(g, "Délivré le", FORMAT.format(piece.dateDelivrance()), 700, 160 + 3 * 68);
        champ(g, "Expire le", FORMAT.format(piece.dateExpiration()), 700, 160 + 4 * 68);

        // Bande inférieure
        g.setColor(teinte);
        g.fillRect(8, HAUTEUR - 70, LARGEUR - 16, 6);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 20));
        g.setColor(new Color(60, 60, 60));
        g.drawString("DOCUMENT DE DÉMONSTRATION - SANS AUCUNE VALEUR - KYC REVIEW COPILOT", 40, HAUTEUR - 32);

        // Filigrane SPECIMEN en diagonale
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
        g.setColor(new Color(200, 0, 0));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 150));
        g.rotate(Math.toRadians(-18), LARGEUR / 2.0, HAUTEUR / 2.0);
        g.drawString("SPECIMEN", 120, 400);

        g.dispose();
        return image;
    }

    private int champ(Graphics2D g, String libelle, String valeur, int x, int y) {
        g.setColor(new Color(90, 98, 110));
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        g.drawString(libelle.toUpperCase(), x, y);
        g.setColor(new Color(20, 24, 30));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        g.drawString(valeur, x, y + 32);
        g.setStroke(new BasicStroke(1));
        return y + 68;
    }
}
