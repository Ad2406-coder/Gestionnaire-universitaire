package controleurs;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

import java.util.ArrayList;

import Appli.main;

public class NavBarController {

    @FXML private HBox buttonContainer;
    private ArrayList<Button> Listbutton = new ArrayList<Button>();
    
    // style de base 
    private static final String styleBase = "-fx-background-color: transparent; " +
                       "-fx-text-fill: #555555; " +
                       "-fx-font-size: 15px; " + 
                       "-fx-font-weight: bold; " +
                       "-fx-padding: 12 25; " + 
                       "-fx-cursor: hand; " +
                       "-fx-border-color: transparent; " +
                       "-fx-border-width: 0 0 4 0;"; 

    // style actif/survole
    private static final String styleFocus = "-fx-background-color: rgba(165, 0, 68, 0.05); " + 
                        "-fx-text-fill: #a50044; " +
                        "-fx-border-color: #a50044; " + 
                        "-fx-border-width: 0 0 4 0;";

    @FXML
    public void initialize() {
        String role = main.getMainController().getCurrentRole(); 
        buttonContainer.getChildren().clear();
        System.out.println(role);
        if ("etudiant".equals(role.toLowerCase())) {//cas User = etudiant
            ajouterBouton("Vue d'ensemble", "VueEnsembleEtudiant.fxml");
            ajouterBouton("Mes Notes", "NotesEtudiant.fxml");
            ajouterBouton("Mes Groupes", "Groupes.fxml");
            ajouterBouton("Ma Promotion", "VuePromotion.fxml");
            
        }
        else if ("Enseignant".equals(role.toLowerCase())) { // sans interet
            ajouterBouton("Gestion des Notes", "GestionNotes.fxml");
            ajouterBouton("Mes Cours", "CoursEnseignant.fxml");
        }
        else if ("RESPONSABLE SEMESTRE".equals(role.toUpperCase()) || "RESPONSABLE D’ANNÉE".equals(role.toUpperCase())) {
            ajouterBouton("Vue d'ensemble", "VueEnsembleResponsable.fxml");
            ajouterBouton("Gestion des Notes", "VueEtudiant.fxml");
            ajouterBouton("Mes Cours", "VueEnsembleEnseignant.fxml");
            ajouterBouton("sondages", "GestionSondageView.fxml");
            ajouterBouton("sadasd", "GestionGroupesView.fxml");
            ajouterBouton("sds", "GestionEnseignant.fxml");
           
        }
    }
    
    //methode pour render le bon navbar , c est du bidoullage mais les autres methode que j ai trouver etait trop complexe 
    public void updateNav(int page) { 
	    for (int i = 0; i < Listbutton.size(); i++) {
	        Button boutonEnCours = Listbutton.get(i); 
	        
	        if (i == page) {
	            boutonEnCours.setStyle(styleFocus); 
	        } else {
	            boutonEnCours.setStyle(styleBase); 
	        }
	    }
    }

 // methode pour ajouter les bouton au navBar et bind leur actions
    private void ajouterBouton(String texte, String fxmlCible) {
        Button b = new Button(texte.toUpperCase());
        Listbutton.add(b);

        b.setOnAction(e -> {
            Appli.main.getMainController().chargerPage(fxmlCible);
        });
        
        buttonContainer.getChildren().add(b);
    }
}