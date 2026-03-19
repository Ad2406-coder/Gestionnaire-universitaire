package controleurs;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import Appli.main;
import Base.Bac;
import Base.Enseignant;
import Base.Etudiant;
import Base.Matiere;
import Base.Parcour;
import Base.Promotion;
import Base.Question;
import Base.Repond;
import Base.ReponsePossibilite;
import Base.Semestre;
import Base.Sondage;
import Base.User;
import Base.mainAlgo;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
//Imports pour GSON (essentiels pour le TypeAdapter)
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonDeserializationContext;

//Import pour le type Java (utilisé dans la signature de la méthode)
import java.lang.reflect.Type;



import API.APIClient;
import API.GsonManager;

public class LoginController {
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    private ArrayList<Bac> ListBac = new ArrayList<Bac>();
    private ArrayList<Promotion> ListPromo = new ArrayList<Promotion>();
    private APIClient apiClient = new APIClient();
 
    

    @FXML
    private void handleLogin() {
        try {
            // 1. Appel login PHP
            String jsonAuth = apiClient.authentifier(loginField.getText(), passwordField.getText());
            JsonObject authObj = JsonParser.parseString(jsonAuth).getAsJsonObject();

            if (authObj.has("erreur")) {
                errorLabel.setText(authObj.get("erreur").getAsString());
                return;
            }

            String role = authObj.get("role").getAsString();
            User loggedUser;

            if (role.equalsIgnoreCase("etudiant")) {

                loggedUser = GsonManager.GsonLogin().fromJson(jsonAuth, Etudiant.class);
            } else {
                // 3. Si enseignant, chargement standard
                loggedUser = new Gson().fromJson(jsonAuth, Enseignant.class);
            }

            // 4. Finalisation
            main.setCurrentUser(loggedUser);
            MainController mainCtrl = Appli.main.getMainController();
            mainCtrl.setRole(role);
            
            // Redirection vers la bonne page
            if (role.equalsIgnoreCase("etudiant")) {
                mainCtrl.chargerPage("VueEnsembleEtudiant.fxml");
            } else {
                mainCtrl.chargerPage("VueEnsembleEnseignant.fxml");
            }

        } catch (Exception e) {
            errorLabel.setText("Erreur réseau ou identifiants");
            e.printStackTrace();
        }
    }

    
    

	public static User gene() {
		Bac general = new Bac(0, "general") ;
		Bac techno = new Bac(1, "technologique") ;
		Bac pro = new Bac(2, "pro") ;
		


		Semestre s1 = new Semestre(0,"s1");
		Promotion Promotion2025 = new Promotion(0, s1, 2025);
		Promotion Promotion2024 = new Promotion(1, s1, 2024);

		Parcour A = new Parcour(1, "dev");
		Parcour B = new Parcour(2, "reseau");
		Parcour C = new Parcour(3, "DB");

		Matiere maths = new Matiere(0 , "maths");
		Matiere anglais = new Matiere(1 , "anglais");
		Matiere physique = new Matiere(2 , "physique");
		Matiere Francais = new Matiere(3 , "Francais");
		Matiere DevelopementWeb = new Matiere(5 , "Developement web");
		Matiere Cplus = new Matiere(6 , "C");
		Matiere Csharp = new Matiere(7 , "C#");
		Matiere Analyse = new Matiere(8 , "Analyse");
		Matiere coo = new Matiere(9 , "conception orienter objet");
		mainAlgo.CreationGroup(s1, general, techno, pro, Promotion2025, A, B, C, 20, 15, 60);
		mainAlgo.CreationGroup(s1, general, techno, pro, Promotion2024, A, B, C, 20, 15, 60);
		//mainAlgo.glouton1(Etudiant.ListEtu, 0);
		//mainAlgo.glouton2(Etudiant.ListEtu, 1);
		Enseignant Prof = new Enseignant(
			    1,                        
			    "Dupont",                 
			    "Jean",                   
			    "Homme",                  
			    "jean.dupont@univ.fr",    
			    "j.dupont@gmail.com",    
			    "12 rue de la Paix, Paris", "RESPONSABLE SEMESTRE" 
			);
		//Etudiant test = new Etudiant(500, "paul", "pierre", "Homme",
         //      "mail", "mail", "rue",
          //     general, Promotion2025, A);
		
		Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        Date debut = cal.getTime();
        cal.add(Calendar.MONTH, 2);
        Date fin = cal.getTime();
        Sondage sondage1 = new Sondage(1, "Voeux Spécialités", true, Promotion2025, debut, fin);
        Question q1 = new Question(1, "Quelle option choisissez-vous ?");
        ReponsePossibilite rA = new ReponsePossibilite(1, "Développement Mobile");
        ReponsePossibilite rB = new ReponsePossibilite(2, "Cybersécurité");
        q1.addReponsePossibilite(rA);
        q1.addReponsePossibilite(rB);
        sondage1.addQuestion(q1);
       // Repond.ListRepond.add(new Repond(test, sondage1, q1, "Oui"));
        
		
		return Prof;
		
	}
    
    
    
}