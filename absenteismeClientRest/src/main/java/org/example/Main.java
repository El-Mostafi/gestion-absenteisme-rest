package org.example;

import org.example.AbsenteismeClientSwing;

import javax.swing.*;

/**
 * Point d'entrée principal du client REST d'absentéisme
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("   CLIENT REST - GESTION D'ABSENTÉISME");
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("\n⚠️  Assurez-vous que le serveur REST est démarré sur:");
        System.out.println("   http://localhost:8080/absenteisme/\n");

        // Lancer l'interface Swing
        SwingUtilities.invokeLater(() -> {
            try {
                // Utiliser le look and feel du système
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("⚠️  Impossible de charger le look and feel du système");
            }

            AbsenteismeClientSwing client = new AbsenteismeClientSwing();
            client.setVisible(true);
        });
    }
}

