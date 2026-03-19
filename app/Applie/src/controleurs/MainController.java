package controleurs;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import java.io.IOException;

public class MainController {

	@FXML private BorderPane mainContainer;
    @FXML private Label userRoleLabel;
    @FXML private Button logoutButton;
    private String Role; //role actuel

// Méthode pour afficher ou masquer le bouton
    public void setLogoutButtonVisible(boolean visible) {
        if (logoutButton != null) {
            logoutButton.setVisible(visible);
            userRoleLabel.setVisible(visible);
            //Pour que le bouton ne prenne plus de place du tout dans la barre/inutile avec region 
            logoutButton.setManaged(visible); 
            userRoleLabel.setManaged(visible); 
        }
    }

// Méthode pour changer le role afficher
    public void setRole(String role) {
    	this.Role = role;
        if (userRoleLabel != null) {
            userRoleLabel.setText("Connecté en tant que : " + role);
        }
    }
// Méthode pour changer la page afficher
    public void chargerPage(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Vue/" + fxmlFile));
            Parent view = loader.load();
            mainContainer.setCenter(view); 
        } catch (IOException e) {
            System.err.println("Erreur de chargement de la page : " + fxmlFile);
            e.printStackTrace();
        }
    }
 // getter CurrentRole
    public String getCurrentRole() {
        return Role;
    }
    
 // Méthode Deconnexion
    @FXML
    private void handleLogout() {
        chargerPage("Login.fxml");
        setLogoutButtonVisible(false);
        System.out.println("Utilisateur déconnecté.");
    }
}