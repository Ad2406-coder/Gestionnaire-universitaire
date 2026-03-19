package controleurs;

import Appli.main;
import Base.Etudiant;
import Base.Note;
import Base.Question;
import Base.Repond;
import Base.Sondage;
import API.APIClient;
import API.GsonManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class infoEtudiantController {

    @FXML private Label numEtuLabel;
    @FXML private Label nomEtuLabel;
    @FXML private Label prenomEtuLabel;
    @FXML private Label genreEtuLabel;
    @FXML private Label mailProEtuLabel;
    @FXML private Label mailPersoEtuLabel;
    @FXML private Label addrEtuLabel;
    @FXML private Label promoLabel;
    @FXML private TableView<Note> tableNotes;
    @FXML private TableColumn<Note, String> colSemestre;
    @FXML private TableColumn<Note, String> colMatiere;
    @FXML private TableColumn<Note, Double> colNote;
    @FXML private TableColumn<Note, Double> colNoteMax;
    
    @FXML private VBox containerSondages; // La VBox critique pour tes liens
    @FXML private NavBarController navBarController;

    private APIClient apiClient = new APIClient();

    @FXML
    public void initialize() {
        try {
            // 1. Récupérer l'utilisateur de la session (celui du login)
            Etudiant sessionUser = (Etudiant) main.getCurrentUser();
            
            // 2. Charger les données complètes via la Vue SQL
            String fullData = apiClient.getRawJson("VueEtu1", String.valueOf(sessionUser.getnum()));
            
            // 3. Parser avec le Gson dédié (remplit les listes dans GsonManager)
            Etudiant etuComplet = GsonManager.createSondagePageGson().fromJson(fullData, Etudiant.class);

            // 4. Mise à jour de l'affichage avec l'objet complet
            if (etuComplet != null) {
                numEtuLabel.setText(String.valueOf(etuComplet.getnum()));
                nomEtuLabel.setText(etuComplet.getNom());
                prenomEtuLabel.setText(etuComplet.getPrenom());
                genreEtuLabel.setText(etuComplet.getGenre());
                mailProEtuLabel.setText(etuComplet.getmailpro());
                mailPersoEtuLabel.setText(etuComplet.getmailperso() != null ? etuComplet.getmailperso() : "Non renseigné");
                addrEtuLabel.setText(etuComplet.getaddr() != null ? etuComplet.getaddr() : "Non renseignée");

                if (etuComplet.getPromotion() != null) {
                    promoLabel.setText(etuComplet.getPromotion().getNomPromo());
                }
            }
            updateSondagesList();
            // 5. Affichage de la liste des sondages

            if (navBarController != null) {
                navBarController.updateNav(0);
            }
            
            
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation des infos étudiant");
            e.printStackTrace();
        }
    }
    private void ouvrirSondage(Sondage s) {
        // 1. Création du Dialog
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Sondage : " + s.getNomSondage());
        dialog.setHeaderText("Répondre aux questions");

        // 2. Ajout des boutons Envoyer et Annuler
        ButtonType boutonEnvoyer = new ButtonType("Envoyer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(boutonEnvoyer, ButtonType.CANCEL);

        // 3. Conteneur principal des questions
        VBox content = new VBox(15);
        content.setPrefWidth(500);
        content.setPadding(new javafx.geometry.Insets(20));

        // Map pour stocker les TextField associés à l'ID de chaque question
        java.util.Map<Integer, TextField> mapReponses = new java.util.HashMap<>();

        // 4. Boucle sur les questions du sondage
        for (Question q : s.getQuestions()) {
            VBox questionBox = new VBox(5);
            
            Label lblQuestion = new Label(q.getTextQuestion());
            lblQuestion.setStyle("-fx-font-weight: bold; -fx-text-fill: #333333;");
            
            TextField txtReponse = new TextField();
            txtReponse.setPromptText("Saisissez votre réponse ici...");

            // Vérification si une réponse existe déjà dans le GsonManager
            for (Repond r : GsonManager.listReponses) {
                // On vérifie que la réponse correspond à ce sondage ET cette question
                if (r.getSondage().getNumSondage() == s.getNumSondage() && 
                    r.getQuestion().getNumQuestion() == q.getNumQuestion()) {
                    txtReponse.setText(r.getreponseDonnee());
                }
            }

            mapReponses.put(q.getNumQuestion(), txtReponse);
            questionBox.getChildren().addAll(lblQuestion, txtReponse);
            content.getChildren().add(questionBox);
        }

        // Ajout d'un ScrollPane pour gérer les longs formulaires
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(400);
        scroll.setStyle("-fx-background-color:transparent;");
        
        dialog.getDialogPane().setContent(scroll);

        // 5. Action lors du clic sur Envoyer
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == boutonEnvoyer) {
                System.out.println("--- Validation du Sondage " + s.getNumSondage() + " ---");
                
                mapReponses.forEach((idQuestion, field) -> {
                    String texte = field.getText().trim();
                    if (!texte.isEmpty()) {
                        System.out.println("Question ID: " + idQuestion + " | Réponse: " + texte);
                        // C'est ici que tu appelleras ton API pour sauvegarder
                    }
                });
                
                // On rafraîchit l'affichage pour mettre à jour les statuts
                updateSondagesList();
            }
            return null;
        });

        dialog.showAndWait();
    }
    private void updateSondagesList() {
        if (containerSondages == null) return;
        containerSondages.getChildren().clear();

        for (Sondage s : GsonManager.listSondages) {
            HBox row = new HBox();
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.setSpacing(15);
            row.setPadding(new javafx.geometry.Insets(10, 15, 10, 15));
            row.setStyle("-fx-background-color: white; -fx-border-color: #eeeeee; -fx-border-width: 0 0 1 0;");

            Label name = new Label(s.getNomSondage());
            name.setPrefWidth(300);
            name.setStyle("-fx-font-weight: bold;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnAction = new Button();
            btnAction.setPrefWidth(100);

            // Détection du statut pour le texte du bouton
            boolean repondu = aDejaRepondu(s.getNumSondage());
            
            if (s.estTerminer()) {
                btnAction.setText("Terminé");
                btnAction.setDisable(true);
            } else {
                btnAction.setText(repondu ? "Modifier" : "Répondre");
                btnAction.setStyle(repondu ? "" : "-fx-background-color: #a50044; -fx-text-fill: white;");
                // C'est ici qu'on lie le clic à l'ouverture du Dialog
                btnAction.setOnAction(e -> ouvrirSondage(s));
            }

            row.getChildren().addAll(name, spacer, btnAction);
            containerSondages.getChildren().add(row);
        }
    }

    private boolean aDejaRepondu(int idSondage) {
        for (Repond r : GsonManager.listReponses) {
            if (r.getSondage().getNumSondage() == idSondage) return true;
        }
        return false;
    }
    
    


}