package controleurs;

import Base.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class GestionEnseignantController {

    @FXML private ComboBox<Promotion> comboPromo;
    @FXML private ComboBox<IGroup> comboGroupe;
    @FXML private TableView<Enseignant> tableEnseignants;
    @FXML private TableColumn<Enseignant, String> colNom, colPrenom, colGenre, colMatiere, colRole;
    @FXML private NavBarController navBarController;

    private ObservableList<Enseignant> allEnseignants = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configuration des colonnes de base
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genre"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        
        // Logique dynamique pour la colonne Matière
        colMatiere.setCellFactory(column -> new TableCell<Enseignant, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    Enseignant ens = getTableRow().getItem();
                    IGroup gSel = comboGroupe.getValue();
                    
                    if (gSel != null) {
                        // Affiche la matière spécifique au groupe choisi
                        setText(ens.getMatierePourGroupe(gSel));
                    } else {
                        // Affiche toutes les matières si aucun groupe n'est filtré
                        setText(String.join(", ", ens.getToutesLesMatieres()));
                    }
                }
            }
        });

        // Chargement des données initiales
        comboPromo.setItems(FXCollections.observableArrayList(Promotion.ListPromo));
        
        // Simulation de récupération (à remplacer par ton DAO)
        // allEnseignants.setAll(DAOEnseignant.getList());
        tableEnseignants.setItems(allEnseignants);
        
            navBarController.updateNav(5); 
    }

    @FXML
    private void handlePromoSelection() {
        Promotion selected = comboPromo.getValue();
        if (selected == null) return;

        // On remplit le comboGroupe avec les TD et TP de la promo
        ArrayList<IGroup> groupes = new ArrayList<>();
        // Note : Adapte selon comment tu stockes tes groupes dans Promotion
        // groupes.addAll(selected.getGroupes()); 
        
        comboGroupe.setItems(FXCollections.observableArrayList(groupes));
        appliquerFiltres();
    }

    @FXML
    private void handleGroupeSelection() {
        appliquerFiltres();
    }
    @FXML
    private void resetFiltres() {
    	
    	
    }
    
    
    private void appliquerFiltres() {
    	/*
        Promotion p = comboPromo.getValue();
        IGroup g = comboGroupe.getValue();

        ObservableList<Enseignant> filtered = allEnseignants.stream()
       
            .collect(Collectors.toCollection(FXCollections::observableArrayList));

        tableEnseignants.setItems(filtered);
        tableEnseignants.refresh(); // Important pour recalculer la colonne matière*/
    }
}