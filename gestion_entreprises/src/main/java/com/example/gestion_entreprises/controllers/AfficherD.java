package com.example.gestion_entreprises.controllers;

import com.example.gestion_entreprises.entities.Document;
import com.example.gestion_entreprises.entities.Entreprise;
import com.example.gestion_entreprises.services.DocumentService;
import com.example.gestion_entreprises.services.EntrepriseService;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.TreeItem;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class AfficherD implements Initializable {

    @FXML
    private TreeTableView<Object> treeTable;

    @FXML
    private TreeTableColumn<Object, String> colNom;

    @FXML
    private TreeTableColumn<Object, String> colType;

    @FXML
    private TreeTableColumn<Object, String> colStatut;

    @FXML
    private TreeTableColumn<Object, String> colDate;

    @FXML
    private TextField txtSearch;

    private final EntrepriseService entrepriseService = new EntrepriseService();
    private final DocumentService documentService = new DocumentService();

    private TreeItem<Object> root;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        colNom.setCellValueFactory(param -> {
            Object value = param.getValue().getValue();
            if (value instanceof Entreprise e)
                return e.nomProperty();
            if (value instanceof Document d)
                return d.nomFichierProperty();
            return null;
        });

        colType.setCellValueFactory(param -> {
            Object value = param.getValue().getValue();
            if (value instanceof Document d)
                return d.typeDocumentProperty().asString();
            return null;
        });

        colStatut.setCellValueFactory(param -> {
            Object value = param.getValue().getValue();
            if (value instanceof Document d)
                return d.statutProperty().asString();
            return null;
        });

        colDate.setCellValueFactory(param -> {
            Object value = param.getValue().getValue();
            if (value instanceof Document d && d.getDateUpload() != null)
                return d.dateUploadProperty().asString();
            return null;
        });

        loadTree();

        // 🔥 Dynamic search
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> filterTree(newVal));
    }

    // ===================== LOAD TREE =====================
    private void loadTree() {

        root = new TreeItem<>("ROOT");
        root.setExpanded(true);

        try {
            List<Entreprise> entreprises = entrepriseService.afficher();

            for (Entreprise entreprise : entreprises) {

                TreeItem<Object> entrepriseNode = new TreeItem<>(entreprise);
                entrepriseNode.setExpanded(true);

                List<Document> docs =
                        documentService.getByEntreprise(entreprise.getIdEntreprise());

                for (Document doc : docs) {
                    entrepriseNode.getChildren().add(new TreeItem<>(doc));
                }

                root.getChildren().add(entrepriseNode);
            }

            treeTable.setRoot(root);
            treeTable.setShowRoot(false);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===================== FILTER =====================
    private void filterTree(String keyword) {

        if (keyword == null || keyword.isEmpty()) {
            loadTree();
            return;
        }

        String search = keyword.toLowerCase();
        TreeItem<Object> filteredRoot = new TreeItem<>("ROOT");

        for (TreeItem<Object> entNode : root.getChildren()) {

            Entreprise ent = (Entreprise) entNode.getValue();
            TreeItem<Object> newEntNode = new TreeItem<>(ent);

            boolean entMatch = ent.getNom().toLowerCase().contains(search);

            for (TreeItem<Object> docNode : entNode.getChildren()) {
                Document doc = (Document) docNode.getValue();

                if (doc.getNomFichier().toLowerCase().contains(search)
                        || entMatch) {
                    newEntNode.getChildren().add(new TreeItem<>(doc));
                }
            }

            if (!newEntNode.getChildren().isEmpty() || entMatch) {
                newEntNode.setExpanded(true);
                filteredRoot.getChildren().add(newEntNode);
            }
        }

        treeTable.setRoot(filteredRoot);
        treeTable.setShowRoot(false);
    }

    // ===================== REFRESH =====================
    @FXML
    private void refresh() {
        txtSearch.clear();
        loadTree();
    }

    // ===================== RETOUR =====================
    @FXML
    private void retour(javafx.event.ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(
                            getClass().getResource("/com/example/gestion_entreprises/MainMenu.fxml")
                    );
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage =
                    (javafx.stage.Stage) ((javafx.scene.Node) event.getSource())
                            .getScene().getWindow();

            stage.setScene(new javafx.scene.Scene(root));
            stage.setTitle("Menu principal");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
