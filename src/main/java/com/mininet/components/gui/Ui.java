package com.mininet.components.gui;

import com.mininet.model.PostType;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Petits outils d'affichage partagés par les onglets. */
final class Ui {

    static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd/MM HH:mm").withZone(ZoneId.systemDefault());
    static final Color MUTED = new Color(0x6B7280);
    static final Color LINE = new Color(0xE5E7EB);

    private Ui() {
    }

    static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
        return label;
    }

    static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    static Border padding(int size) {
        return BorderFactory.createEmptyBorder(size, size, size, size);
    }

    static String label(PostType type) {
        return switch (type) {
            case TEXT -> "Texte";
            case IMAGE -> "Image";
            case LINK -> "Lien";
        };
    }

    /** Les posts sont affichés en HTML : on neutralise les caractères spéciaux. */
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
