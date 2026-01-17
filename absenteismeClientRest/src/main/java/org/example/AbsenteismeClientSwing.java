package org.example.client;

import org.example.model.Student;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

/**
 * Interface graphique Swing pour le client REST d'absentéisme
 */
public class AbsenteismeClientSwing extends JFrame {

    private static final String BASE_URL = "http://localhost:8080/absenteisme/api/students";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // Composants GUI
    private JTextField txtCNE, txtNom, txtPrenom, txtNiveau, txtHeuresAbsence, txtSeuil;
    private JTable tableStudents;
    private DefaultTableModel tableModel;
    private JTextArea txtLog;

    public AbsenteismeClientSwing() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();

        initializeUI();
        refreshStudentsList();
    }

    private void initializeUI() {
        setTitle("Client REST - Gestion d'Absentéisme");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Panel principal avec onglets
        JTabbedPane tabbedPane = new JTabbedPane();

        // Onglet 1: Gestion des étudiants
        tabbedPane.addTab("📝 Gestion Étudiants", createGestionPanel());

        // Onglet 2: Liste noire
        tabbedPane.addTab("⚠️ Liste Noire", createBlackListPanel());

        // Onglet 3: Consultation
        tabbedPane.addTab("🔍 Consultation", createConsultationPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Panel de log en bas
        add(createLogPanel(), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
    }

    /**
     * Panel de gestion CRUD des étudiants
     */
    private JPanel createGestionPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Formulaire en haut
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Formulaire Étudiant"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // CNE
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("CNE:"), gbc);
        gbc.gridx = 1;
        txtCNE = new JTextField(15);
        formPanel.add(txtCNE, gbc);

        // Nom
        gbc.gridx = 2; gbc.gridy = 0;
        formPanel.add(new JLabel("Nom:"), gbc);
        gbc.gridx = 3;
        txtNom = new JTextField(15);
        formPanel.add(txtNom, gbc);

        // Prénom
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Prénom:"), gbc);
        gbc.gridx = 1;
        txtPrenom = new JTextField(15);
        formPanel.add(txtPrenom, gbc);

        // Niveau
        gbc.gridx = 2; gbc.gridy = 1;
        formPanel.add(new JLabel("Niveau:"), gbc);
        gbc.gridx = 3;
        txtNiveau = new JTextField(15);
        formPanel.add(txtNiveau, gbc);

        // Heures d'absence
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Heures Absence:"), gbc);
        gbc.gridx = 1;
        txtHeuresAbsence = new JTextField(15);
        formPanel.add(txtHeuresAbsence, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        // Boutons d'action
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnAdd = new JButton("➕ Ajouter");
        btnAdd.addActionListener(e -> addStudent());
        btnPanel.add(btnAdd);

        JButton btnUpdate = new JButton("✏️ Modifier");
        btnUpdate.addActionListener(e -> updateStudent());
        btnPanel.add(btnUpdate);

        JButton btnDelete = new JButton("🗑️ Supprimer");
        btnDelete.addActionListener(e -> deleteStudent());
        btnPanel.add(btnDelete);

        JButton btnClear = new JButton("🔄 Effacer");
        btnClear.addActionListener(e -> clearForm());
        btnPanel.add(btnClear);

        JButton btnRefresh = new JButton("🔃 Actualiser");
        btnRefresh.addActionListener(e -> refreshStudentsList());
        btnPanel.add(btnRefresh);

        panel.add(btnPanel, BorderLayout.CENTER);

        // Table des étudiants
        String[] columns = {"CNE", "Nom", "Prénom", "Niveau", "Heures Absence", "Taux Absence (%)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableStudents = new JTable(tableModel);
        tableStudents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableStudents.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableStudents);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Étudiants"));
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Panel de liste noire
     */
    private JPanel createBlackListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de seuil
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("Seuil d'absence (%):"));
        txtSeuil = new JTextField("50", 10);
        topPanel.add(txtSeuil);

        JButton btnGenerateBlacklist = new JButton("🚫 Générer Liste Noire");
        btnGenerateBlacklist.addActionListener(e -> generateBlackList());
        topPanel.add(btnGenerateBlacklist);

        panel.add(topPanel, BorderLayout.NORTH);

        // Table de la liste noire
        String[] columns = {"CNE", "Nom", "Prénom", "Niveau", "Heures Absence", "Taux Absence (%)"};
        DefaultTableModel blacklistModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tableBlacklist = new JTable(blacklistModel);

        JScrollPane scrollPane = new JScrollPane(tableBlacklist);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Étudiants en Liste Noire (triés par heures d'absence)"));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Stocker la référence pour l'utiliser dans generateBlackList
        panel.putClientProperty("blacklistTable", tableBlacklist);
        panel.putClientProperty("blacklistModel", blacklistModel);

        return panel;
    }

    /**
     * Panel de consultation
     */
    private JPanel createConsultationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("CNE de l'étudiant:"));
        JTextField txtConsultCNE = new JTextField(15);
        topPanel.add(txtConsultCNE);

        JButton btnConsult = new JButton("🔍 Consulter Taux");
        btnConsult.addActionListener(e -> consultTauxAbsence(txtConsultCNE.getText()));
        topPanel.add(btnConsult);

        panel.add(topPanel, BorderLayout.NORTH);

        JTextArea txtResult = new JTextArea(20, 50);
        txtResult.setEditable(false);
        txtResult.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtResult);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Résultat de la Consultation"));
        panel.add(scrollPane, BorderLayout.CENTER);

        panel.putClientProperty("resultArea", txtResult);

        return panel;
    }

    /**
     * Panel de log
     */
    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("📋 Log"));

        txtLog = new JTextArea(5, 50);
        txtLog.setEditable(false);
        txtLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(txtLog);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== Méthodes REST ====================

    /**
     * Ajouter un étudiant
     */
    private void addStudent() {
        try {
            String cne = txtCNE.getText().trim();
            String nom = txtNom.getText().trim();
            String prenom = txtPrenom.getText().trim();
            String niveau = txtNiveau.getText().trim();
            String heuresStr = txtHeuresAbsence.getText().trim();

            if (cne.isEmpty() || nom.isEmpty() || prenom.isEmpty()) {
                showError("Veuillez remplir tous les champs obligatoires");
                return;
            }

            double heures = Double.parseDouble(heuresStr);

            String url = BASE_URL + "/add?cne=" + cne + "&nom=" + nom + "&prenom=" + prenom +
                        "&niveau=" + niveau + "&heuresAbsence=" + heures;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                log("✓ Étudiant ajouté avec succès");
                clearForm();
                refreshStudentsList();
            } else {
                showError("Erreur: " + response.body());
            }

        } catch (NumberFormatException e) {
            showError("Heures d'absence invalide");
        } catch (Exception e) {
            showError("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Modifier un étudiant
     */
    private void updateStudent() {
        try {
            String cne = txtCNE.getText().trim();
            if (cne.isEmpty()) {
                showError("Veuillez sélectionner un étudiant");
                return;
            }

            String url = BASE_URL + "/update/" + cne + "?";

            if (!txtNom.getText().trim().isEmpty()) {
                url += "nom=" + txtNom.getText().trim() + "&";
            }
            if (!txtPrenom.getText().trim().isEmpty()) {
                url += "prenom=" + txtPrenom.getText().trim() + "&";
            }
            if (!txtNiveau.getText().trim().isEmpty()) {
                url += "niveau=" + txtNiveau.getText().trim() + "&";
            }
            if (!txtHeuresAbsence.getText().trim().isEmpty()) {
                url += "heuresAbsence=" + txtHeuresAbsence.getText().trim();
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                log("✓ Étudiant modifié avec succès");
                clearForm();
                refreshStudentsList();
            } else {
                showError("Erreur: " + response.body());
            }

        } catch (Exception e) {
            showError("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Supprimer un étudiant
     */
    private void deleteStudent() {
        try {
            String cne = txtCNE.getText().trim();
            if (cne.isEmpty()) {
                showError("Veuillez sélectionner un étudiant");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Êtes-vous sûr de vouloir supprimer cet étudiant ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/delete/" + cne))
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                log("✓ Étudiant supprimé avec succès");
                clearForm();
                refreshStudentsList();
            } else {
                showError("Erreur: " + response.body());
            }

        } catch (Exception e) {
            showError("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Rafraîchir la liste des étudiants
     */
    private void refreshStudentsList() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Map<String, Object> result = objectMapper.readValue(response.body(), new TypeReference<>() {});
                List<Map<String, Object>> students = (List<Map<String, Object>>) result.get("students");

                tableModel.setRowCount(0);
                for (Map<String, Object> student : students) {
                    tableModel.addRow(new Object[]{
                            student.get("cne"),
                            student.get("nom"),
                            student.get("prenom"),
                            student.get("niveau"),
                            student.get("heuresAbsence"),
                            String.format("%.2f", student.get("tauxAbsence"))
                    });
                }

                log("✓ Liste actualisée: " + students.size() + " étudiant(s)");
            }

        } catch (Exception e) {
            showError("Erreur de rafraîchissement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Générer la liste noire
     */
    private void generateBlackList() {
        try {
            double seuil = Double.parseDouble(txtSeuil.getText().trim());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/blacklist?seuil=" + seuil))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Map<String, Object> result = objectMapper.readValue(response.body(), new TypeReference<>() {});
                List<Map<String, Object>> students = (List<Map<String, Object>>) result.get("students");

                // Récupérer les composants du panel
                Component[] tabs = ((JTabbedPane) getContentPane().getComponent(0)).getComponents();
                for (Component tab : tabs) {
                    if (tab instanceof JPanel) {
                        JPanel panel = (JPanel) tab;
                        DefaultTableModel model = (DefaultTableModel) panel.getClientProperty("blacklistModel");
                        if (model != null) {
                            model.setRowCount(0);
                            for (Map<String, Object> student : students) {
                                model.addRow(new Object[]{
                                        student.get("cne"),
                                        student.get("nom"),
                                        student.get("prenom"),
                                        student.get("niveau"),
                                        student.get("heuresAbsence"),
                                        String.format("%.2f", student.get("tauxAbsence"))
                                });
                            }
                            break;
                        }
                    }
                }

                log("✓ Liste noire générée: " + students.size() + " étudiant(s) avec taux >= " + seuil + "%");
            }

        } catch (NumberFormatException e) {
            showError("Seuil invalide");
        } catch (Exception e) {
            showError("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Consulter le taux d'absence
     */
    private void consultTauxAbsence(String cne) {
        try {
            if (cne.trim().isEmpty()) {
                showError("Veuillez entrer un CNE");
                return;
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/taux/" + cne))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Récupérer la zone de texte du résultat
            Component[] tabs = ((JTabbedPane) getContentPane().getComponent(0)).getComponents();
            for (Component tab : tabs) {
                if (tab instanceof JPanel) {
                    JPanel panel = (JPanel) tab;
                    JTextArea resultArea = (JTextArea) panel.getClientProperty("resultArea");
                    if (resultArea != null) {
                        if (response.statusCode() == 200) {
                            Map<String, Object> result = objectMapper.readValue(response.body(), new TypeReference<>() {});

                            StringBuilder sb = new StringBuilder();
                            sb.append("═══════════════════════════════════════\n");
                            sb.append("  CONSULTATION TAUX D'ABSENCE\n");
                            sb.append("═══════════════════════════════════════\n\n");
                            sb.append("CNE: ").append(result.get("cne")).append("\n");
                            sb.append("Heures d'absence: ").append(result.get("heuresAbsence")).append(" h\n");
                            sb.append("Taux d'absence: ").append(String.format("%.2f", result.get("tauxAbsence"))).append(" %\n");
                            sb.append("\n═══════════════════════════════════════\n");

                            resultArea.setText(sb.toString());
                            log("✓ Consultation réussie pour " + cne);
                        } else {
                            resultArea.setText("❌ Étudiant non trouvé: " + cne);
                        }
                        break;
                    }
                }
            }

        } catch (Exception e) {
            showError("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Charger l'étudiant sélectionné dans le formulaire
     */
    private void loadSelectedStudent() {
        int selectedRow = tableStudents.getSelectedRow();
        if (selectedRow >= 0) {
            txtCNE.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtNom.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtPrenom.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtNiveau.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtHeuresAbsence.setText(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    /**
     * Effacer le formulaire
     */
    private void clearForm() {
        txtCNE.setText("");
        txtNom.setText("");
        txtPrenom.setText("");
        txtNiveau.setText("");
        txtHeuresAbsence.setText("");
        tableStudents.clearSelection();
    }

    /**
     * Afficher un message d'erreur
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
        log("✗ " + message);
    }

    /**
     * Logger un message
     */
    private void log(String message) {
        txtLog.append("[" + new java.util.Date() + "] " + message + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }

    /**
     * Point d'entrée principal
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            AbsenteismeClientSwing client = new AbsenteismeClientSwing();
            client.setVisible(true);
        });
    }
}

