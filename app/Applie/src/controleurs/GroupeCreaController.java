package controleurs;

import Base.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import tree.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import Appli.main;

public class GroupeCreaController {

    @FXML private ComboBox<Promotion> comboPromo;
    @FXML private Label lblTotalEtu, lblTotalRedoublants, lblTotalApprentis, lblInfoGroupes, lblInfoGroupes2;
    @FXML private Spinner<Integer> spinCible;
    @FXML private Slider sliderImportance;
    @FXML private ComboBox<String> comboGloutons;
    @FXML private ListView<IGroup> listGroupes; 
    @FXML private DatePicker datePublication;
    @FXML private Spinner<Integer> spinTaille,spinTaille2;
    @FXML private RadioButton rbTD, rbTP, rbTP2, rbTD2;
    @FXML private CheckBox chkMixiteBac, chkParite, chkEcartType, chkParcours, chkAlternants;
    @FXML private CheckBox chkBac, chkGenre, chkCovoit, chkNotes, chkAlternance;
    @FXML private Slider sldBac, sldGenre, sldCovoit, sldNotes, sldAlternance;
    @FXML private NavBarController navBarController;
    @FXML private ComboBox<String> comboCiblePublication;
    @FXML private Label lblDateActuellePubli;
    @FXML private Button btnExport;
    
    ArrayList<IGroup> ListGroups = new ArrayList<>(); // bas
    ArrayList<IGroup> filteredGroups = new ArrayList<>(); // filtre groupe
    public List<Etudiant> ListFiltreEtu = new List<>(); // filtre
    public List<Etudiant> ListEtu = new List<>(); // base
    private ArrayList<Commentaire> ListCommentaire = new ArrayList<>();

    @FXML
    public void initialize() {
        comboPromo.setItems(FXCollections.observableArrayList(Promotion.ListPromo));
        
        comboGloutons.setItems(FXCollections.observableArrayList(
                "G1: Diversité Bac + Remplissage",
                "G2: Parité Genre + Mixité Parcours",
                "G3: Priorité Covoiturage + Niveau",
                "G4: Parité Stricte + Lissage Notes",
                "G5: Mixité Parcours + Genre",
                "G6: Écart-type Notes + Mixité Bac",
                "G7: Équilibre Alternants + Quota Bac",
                "G8: Covoiturage + Parité"
            ));
        
        this.ListEtu = Etudiant.ListEtu.copy();
        comboCiblePublication.setItems(FXCollections.observableArrayList(
        	    "Tous les groupes",
        	    "Tous les TD uniquement",
        	    "Tous les TP uniquement"
        	));
        	comboCiblePublication.getSelectionModel().selectFirst();
        	
        	comboCiblePublication.valueProperty().addListener((obs, oldVal, newVal) -> mettreAJourLabelDate());

        if (!Promotion.ListPromo.isEmpty()) {
            comboPromo.getSelectionModel().selectFirst();
            chargerStatsPromo();
        }
        Enseignant currentUser = (Enseignant) main.getCurrentUser();
        if (currentUser != null && "RESPONSABLE SEMESTRE".equals(currentUser.getRole())) {
            btnExport.setVisible(true);
            btnExport.setManaged(true); 
        } else {
            btnExport.setManaged(false);
        }
        
        
        spinTaille.valueProperty().addListener((obs, oldVal, newVal) -> {
            calculerNbGroupes();
        });
        spinTaille2.valueProperty().addListener((obs, oldVal, newVal) -> {
            calculerNbGroupes();
        });
        

        navBarController.updateNav(4);
    }
    

    @FXML
    private void chargerStatsPromo() {
        Promotion selected = comboPromo.getValue();
        if (selected == null) return;
        ListFiltreEtu = new List<>();
        
        int total = 0;
        int redoublants = 0;
        int apprentis = 0;

        for (int i = 0; i < ListEtu.length()-1; i++) {
            Etudiant e = ListEtu.get(i);
            if (e.getPromotion() != null && e.getPromotion().equals(selected)) {
            	ListFiltreEtu.add(-1, e);
            }
            if (e.getPromotion() != null && e.getPromotion().equals(selected)) {
                total++;
                if (e.estRedoublant()) redoublants++;
            }
            if (e.getPromotion() != null && e.getPromotion().equals(selected)) {
                if (e.getApprentissage()) apprentis++;
            }
        }

        lblTotalEtu.setText(String.valueOf(total));
        lblTotalRedoublants.setText(String.valueOf(redoublants));
        lblTotalApprentis.setText(String.valueOf(apprentis));
        
        SpinnerValueFactory.IntegerSpinnerValueFactory valueFactory = 
        (SpinnerValueFactory.IntegerSpinnerValueFactory) spinTaille.getValueFactory();
        SpinnerValueFactory.IntegerSpinnerValueFactory valueFactory2 = 
        (SpinnerValueFactory.IntegerSpinnerValueFactory) spinTaille2.getValueFactory();
        valueFactory.setMax(total);
        valueFactory2.setMax(total);
        actualiserListeGroupes();
    }
    @FXML
    private void calculerNbGroupes() {
        try {
            int totalEtu = Integer.parseInt(lblTotalEtu.getText());
            int tailleVisee = spinTaille.getValue();
            
            if (tailleVisee > 0 && totalEtu > 0) {
                int nbGroupes = (int) Math.ceil((double) totalEtu / tailleVisee);
                lblInfoGroupes.setText("Estimation : " + nbGroupes + " groupes");
            }
        } catch (Exception e) {
            lblInfoGroupes.setText("Erreur de calcul");
        }
        try {
            int totalEtu = Integer.parseInt(lblTotalEtu.getText());
            int tailleVisee = spinTaille2.getValue();
            
            if (tailleVisee > 0 && totalEtu > 0) {
                int nbGroupes = (int) Math.ceil((double) totalEtu / tailleVisee);
                lblInfoGroupes2.setText("Estimation : " + nbGroupes + " groupes");
            }
        } catch (Exception e) {
            lblInfoGroupes.setText("Erreur de calcul");
        }
    }
    
    

    private void actualiserListeGroupes() {
        Promotion selected = comboPromo.getValue();
        filteredGroups.clear();
        	System.out.println(""+ListGroups.size());
        for (int i = 0; i<ListEtu.length()-1;i++) {
        	Etudiant etu = ListEtu.get(i);
        	if(etu.getGroup().getPromo().getNomPromo().equals(selected.getNomPromo())) {
	        	if(etu.getGroup().issetGroupTD() && !filteredGroups.contains(etu.getGroup().getGroupTD())) {filteredGroups.add(etu.getGroup().getGroupTD());System.out.println("IN2");}
	        	if(etu.getGroup().issetGroupTP()&& !filteredGroups.contains(etu.getGroup().getGroupTP())) {filteredGroups.add(etu.getGroup().getGroupTP());System.out.println("IN1");}
        	}
        }
        filteredGroups.sort((g1, g2) -> g1.toString().compareTo(g2.toString()));
        listGroupes.setItems(FXCollections.observableArrayList(filteredGroups));
    }

    @FXML
    private void genererGloutonManuel() {
        ArrayList<Number> ListCritere = new ArrayList<>();
        ArrayList<Number> Listcoef = new ArrayList<>();

        int taille = spinTaille.getValue();
        boolean isTD = rbTD.isSelected();
        
        // 1. Vérifications de sécurité
        if (!isTD && GroupTPisSet()) {
            System.out.println("il existe deja des group TP"); return;
        }
        if (isTD && GroupTDisSet()) {
            System.out.println("il existe deja des group TD"); return;
        }

        int type = isTD ? 1 : 10;
        int totalEtu = Integer.parseInt(lblTotalEtu.getText());
        int nbGroupes = (int) Math.ceil((double) totalEtu / taille);

        Promotion p = comboPromo.getValue();
        if (p == null) return;

        // 2. CORRECTION : Générer les objets groupes localement d'abord
        if (isTD) {
            genererGroupesLocaux(nbGroupes, taille, 0, 0);
        } else {
            genererGroupesLocaux(0, 0, nbGroupes, taille);
        }

        // 3. Préparation des poids
        double pBac = chkBac.isSelected() ? sldBac.getValue() : 0;
        double pGenre = chkGenre.isSelected() ? sldGenre.getValue() : 0;
        double pCovoit = chkCovoit.isSelected() ? sldCovoit.getValue() : 0;
        double pNotes = chkNotes.isSelected() ? sldNotes.getValue() : 0;
        double pAlternance = chkAlternance.isSelected() ? sldAlternance.getValue() : 0;

        if (pBac == 0 && pGenre == 0 && pCovoit == 0 && pNotes == 0 && pAlternance == 0) {
            System.out.println("Erreur : Aucun critère sélectionné");
            return;
        }

        // 4. CORRECTION : Récupérer les groupes créés dans ListGroups (et non filteredGroups)
        ArrayList<IGroup> ListGroupCible = new ArrayList<>();
        for (IGroup g : ListGroups) {
            if (g instanceof GroupTD && type == 1) ListGroupCible.add(g);
            else if (g instanceof GroupTP && type == 10) ListGroupCible.add(g);
        }

        // 5. Remplissage des listes de critères pour l'algo custom
        if (pBac > 0) { ListCritere.add(0); Listcoef.add((float) pBac); }
        if (pGenre > 0) { ListCritere.add(1); Listcoef.add((float) pGenre); }
        if (pCovoit > 0) { ListCritere.add(2); Listcoef.add((float) pCovoit); }
        if (pNotes > 0) { ListCritere.add(3); Listcoef.add((float) pNotes); }
        if (pAlternance > 0) { ListCritere.add(4); Listcoef.add((float) pAlternance); }

        // 6. Lancement de l'algorithme
        mainAlgo.gloutonCustom(ListFiltreEtu, type, ListCritere, Listcoef, ListGroupCible);

        // 7. Actualisation finale de l'affichage
        actualiserListeGroupes();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Génération manuelle terminée !");
        alert.showAndWait();
    }

    @FXML
    private void genererGloutonListe() {
    	int index = comboGloutons.getSelectionModel().getSelectedIndex();
        if (index == -1) return;


        int taille = spinTaille2.getValue();
        boolean isTD = rbTD2.isSelected();
        if (!isTD) {
        	if(GroupTPisSet()) {
        		System.out.println("il existe deja des group TP");return;
        	}
        }
        if (isTD) {
        	if(GroupTDisSet()) {
        		System.out.println("il existe deja des group TD");return;
        	}
        }
        int type = 10;
        if(isTD) {type =1;}

            int totalEtu = Integer.parseInt(lblTotalEtu.getText());
            int tailleVisee = spinTaille2.getValue();
            int nbGroupes = 0 ;
            if (tailleVisee > 0 && totalEtu > 0) { 
            	nbGroupes = (int) Math.ceil((double) totalEtu / tailleVisee);
            }
            
        
            
        Promotion p = comboPromo.getValue();
        if (p == null) return;
        
        // 2. Générer les nouveaux groupes
        if(isTD) {
        	genererGroupesLocaux(nbGroupes, taille, 0, 0);
        } else {
        	genererGroupesLocaux(0, 0, nbGroupes, taille);
        }
        
        // prendre que les 
        ArrayList<IGroup> ListGroup = new ArrayList<>();
        for(IGroup g : ListGroups) {
            if(g instanceof GroupTD && type == 1) ListGroup.add(g);
            else if (g instanceof GroupTP && type == 10) ListGroup.add(g);
        }
        
        
        
        System.out.println("size : " + ListFiltreEtu.length());
        switch (index) {
            case 0: 
                mainAlgo.glouton1(ListFiltreEtu,type,ListGroup); 
                break;
            case 1: 
                mainAlgo.glouton2(ListFiltreEtu, type,ListGroup);
                break;
            case 2: 
                mainAlgo.glouton3(ListFiltreEtu, type,ListGroup);
                break;
            case 3: 
                mainAlgo.glouton4(ListFiltreEtu, type,ListGroup);
                break;
            case 4: 
                mainAlgo.glouton5(ListFiltreEtu, type,ListGroup);
                break;
            case 5: 
                mainAlgo.glouton6(ListFiltreEtu, type,ListGroup);
                break;
            case 6: 
                mainAlgo.glouton7(ListFiltreEtu, type,ListGroup);
                break;
            case 7: 
                mainAlgo.glouton8(ListFiltreEtu, type,ListGroup);
                break;
        }

        actualiserListeGroupes();
        
        // Notification visuelle
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Génération terminée");
        alert.setHeaderText(null);
        alert.setContentText("Les groupes ont été générés avec l'algorithme : " + comboGloutons.getValue());
        alert.showAndWait();
    }

    private boolean GroupTPisSet() {
        Promotion selected = comboPromo.getValue();
        for (int i = 0;i <ListEtu.length()-1;i++) {
        	Etudiant etu = ListEtu.get(i);
        	if(etu.getGroup().getPromo().getNomPromo().equals(selected.getNomPromo())) {
	        	if(etu.getGroup().issetGroupTP()) {return true;}
        	}
        }

    	return false ;
    }
    
    private boolean GroupTDisSet() {

        Promotion selected = comboPromo.getValue();
        for (int i = 0;i <ListEtu.length()-1;i++) {
        	Etudiant etu = ListEtu.get(i);
        	if(etu.getGroup().getPromo().getNomPromo().equals(selected.getNomPromo())) {
	        	if(etu.getGroup().issetGroupTD()) {return true;}
        	}
        }
    	return false ;
    }
    
    
    @FXML
    private void voirMembres() {
        IGroup g = listGroupes.getSelectionModel().getSelectedItem();
        if (g == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Gestion du groupe : " + g.toString());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
        dialog.getDialogPane().setMinWidth(500);

        VBox mainBox = new VBox(15);
        mainBox.setPadding(new javafx.geometry.Insets(15));

        // STATISTIQUES
        VBox statsBox = new VBox(5);
        statsBox.setStyle("-fx-background-color: #f4f4f4; -fx-padding: 10; -fx-border-color: #ddd;");
        
        ArrayList<Etudiant> membres = g.GetEtudiant();
        int nbMembres = membres.size();
        long nbFemmes = membres.stream().filter(e -> "Femme".equalsIgnoreCase(e.getGenre())).count();
        long nbRedoublants = membres.stream().filter(Etudiant::estRedoublant).count();
        long nbAlternants = membres.stream().filter(e -> e.getApprentissage() != null && e.getApprentissage()).count();

        // Calcul parité simple
        String parite = nbMembres == 0 ? "N/A" : (nbFemmes * 100 / nbMembres) + "% F / " + ((nbMembres - nbFemmes) * 100 / nbMembres) + "% H";

        statsBox.getChildren().addAll(
            new Label("Membres : " + nbMembres + " / " + g.getTailleMax()),
            new Label("Parité : " + parite),
            new Label("Redoublants : " + nbRedoublants + " | Alternants : " + nbAlternants)
        );

        // --- LISTE DES MEMBRES AVEC BOUTON SUPPRIMER ---
        Label lblMembres = new Label("Membres actuels :");
        lblMembres.setStyle("-fx-font-weight: bold;");
        
        ListView<Etudiant> membersListView = new ListView<>(FXCollections.observableArrayList(membres));
        membersListView.setPrefHeight(150);
        
        Button btnRetirer = new Button("Retirer l'étudiant sélectionné");
        btnRetirer.setMaxWidth(Double.MAX_VALUE);
        btnRetirer.setOnAction(e -> {
            Etudiant selected = membersListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (g instanceof GroupTD) selected.getGroup().setGroupTD(null);
                else if (g instanceof GroupTP) selected.getGroup().setGroupTP(null);
                dialog.close();
                voirMembres();
            }
        });

        // 
        Separator sep = new Separator();
        Label lblAjout = new Label("Ajouter un étudiant de la promo :");
        lblAjout.setStyle("-fx-font-weight: bold;");
        
        ComboBox<Etudiant> comboDispo = new ComboBox<>();
        // On ne propose que les étudiants de la promo qui n'ont pas encore de groupe de ce type
        for(int i=0; i < ListFiltreEtu.length()-1; i++) {
            Etudiant e = ListFiltreEtu.get(i);
            boolean aDejaGroupe = (g instanceof GroupTD) ? e.getGroup().issetGroupTD() : e.getGroup().issetGroupTP();
            if(!aDejaGroupe) comboDispo.getItems().add(e);
        }
        
        Button btnAjouter = new Button("Ajouter au groupe");
        btnAjouter.setMaxWidth(Double.MAX_VALUE);
        btnAjouter.setOnAction(e -> {
            Etudiant aAjouter = comboDispo.getValue();
            if (aAjouter != null && membres.size() < g.getTailleMax()) {
                if (g instanceof GroupTD) aAjouter.getGroup().setGroupTD((GroupTD) g);
                else if (g instanceof GroupTP) aAjouter.getGroup().setGroupTP((GroupTP) g);
                dialog.close();
                voirMembres();
            } else if (membres.size() >= g.getTailleMax()) {
                new Alert(Alert.AlertType.WARNING, "Le groupe est plein !").show();
            }
        });

        mainBox.getChildren().addAll(statsBox, lblMembres, membersListView, btnRetirer, sep, lblAjout, comboDispo, btnAjouter);
        dialog.getDialogPane().setContent(mainBox);
        dialog.showAndWait();
        actualiserListeGroupes(); // Rafraîchir la vue principale à la fermeture
    }

    @FXML
    private void ajouterCommentaire() {
        // 1. Vérifier la sélection
        IGroup groupeSelectionne = listGroupes.getSelectionModel().getSelectedItem();
        if (groupeSelectionne == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner un groupe !").show();
            return;
        }

        // 2. Création du dialogue d'historique
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Historique des commentaires - " + groupeSelectionne.toString());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setMinWidth(450);

        VBox layout = new VBox(10);
        layout.setPadding(new javafx.geometry.Insets(15));

        // 3. Liste des commentaires (Filtrage)
        // Ici, on simule une liste. En réalité, tu devrais appeler ta BDD : 
        // ArrayList<Commentaire> tousLesCommentaires = DAOCommentaire.findAll();
        ArrayList<Commentaire> commentairesDuGroupe = filtrerCommentairesParGroupe(groupeSelectionne);

        ListView<Commentaire> lvCommentaires = new ListView<>(FXCollections.observableArrayList(commentairesDuGroupe));
        lvCommentaires.setPrefHeight(250);
        
        // Personnalisation de l'affichage dans la liste
        lvCommentaires.setCellFactory(param -> new ListCell<Commentaire>() {
            @Override
            protected void updateItem(Commentaire item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    
                    setText("[" + item.getDateFormatee() + "] Enseignant #" + item.getNumEnsei().getNomComplet() + " :\n" + item.getContenu());
                    setWrapText(true);
                }
            }
        });

        // 4. Bouton pour ajouter un nouveau commentaire
        Button btnAjouter = new Button("+ Ajouter un commentaire");
        btnAjouter.setMaxWidth(Double.MAX_VALUE);
        btnAjouter.setOnAction(e -> {
            TextInputDialog tid = new TextInputDialog();
            tid.setTitle("Nouveau commentaire");
            tid.setHeaderText("Ajouter une note pour " + groupeSelectionne.toString());
            tid.setContentText("Contenu :");
            
            tid.showAndWait().ifPresent(text -> {
                if (!text.trim().isEmpty()) {
                	
                    GroupTD td = (groupeSelectionne instanceof GroupTD) ? (GroupTD) groupeSelectionne : null;
                    GroupTP tp = (groupeSelectionne instanceof GroupTP) ? (GroupTP) groupeSelectionne : null;
                    MainController mainCtrl = Appli.main.getMainController();
                    Enseignant cUser = (Enseignant)main.getCurrentUser();
                    Commentaire nc = new Commentaire(0,cUser,text, LocalDateTime.now(), td, tp);
                    ListCommentaire.add(nc);
                    
                    // Rafraîchissement visuel immédiat
                    lvCommentaires.getItems().add(nc);
                }
            });
        });

        layout.getChildren().addAll(new Label("Commentaires enregistrés :"), lvCommentaires, btnAjouter);
        dialog.getDialogPane().setContent(layout);
        dialog.showAndWait();
    }
    private ArrayList<Commentaire> filtrerCommentairesParGroupe(IGroup g) {
        ArrayList<Commentaire> result = new ArrayList<>();
        
        for(Commentaire c : ListCommentaire) {
        	if(c.getGroup().equals(g)) {
        		result.add(c);
        	}
        }
        return result;
    }
    
    
    
    private void mettreAJourLabelDate() {
        String cible = comboCiblePublication.getValue();
        if (cible == null || filteredGroups.isEmpty()) {
            lblDateActuellePubli.setText("Aucune");
            return;
        }

        LocalDate datePlusProche = null;

        for (IGroup g : filteredGroups) {
            boolean match = cible.equals("Tous les groupes") ||
                           (cible.contains("TD") && g instanceof GroupTD) ||
                           (cible.contains("TP") && g instanceof GroupTP);

            if (match && g.getDatePublication() != null) {
                if (datePlusProche == null || g.getDatePublication().isBefore(datePlusProche)) {
                    datePlusProche = g.getDatePublication();
                }
            }
        }
        
        lblDateActuellePubli.setText(datePlusProche == null ? "Non définie" : datePlusProche.toString());
    }

    @FXML
    private void modifierDatePublication() {
        LocalDate nouvelleDate = datePublication.getValue();
        String cible = comboCiblePublication.getValue();

        if (nouvelleDate == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez choisir une date dans le calendrier.").show();
            return;
        }

        int count = 0;
        for (IGroup g : filteredGroups) {
            if (cible.equals("Tous les groupes") || 
               (cible.contains("TD") && g instanceof GroupTD) || 
               (cible.contains("TP") && g instanceof GroupTP)) {
                g.setDatePublication(nouvelleDate);
                count++;
            }
        }
        
        mettreAJourLabelDate();
        new Alert(Alert.AlertType.INFORMATION, count + " groupes mis à jour.").show();
    }

    @FXML
    private void publierMaintenant() {
        String cible = comboCiblePublication.getValue();
        LocalDate aujourdhui = LocalDate.now();

        for (IGroup g : filteredGroups) {
            if (cible.equals("Tous les groupes") || 
               (cible.contains("TD") && g instanceof GroupTD) || 
               (cible.contains("TP") && g instanceof GroupTP)) {
                g.setDatePublication(aujourdhui);
                // Ici, vous pouvez ajouter l'appel SQL : DAOGroupe.publier(g);
            }
        }
        
        mettreAJourLabelDate();
        new Alert(Alert.AlertType.INFORMATION, "Publication immédiate effectuée pour : " + cible).show();
    }

    @FXML
    private void supprimerGroupes() {

    	//vid
        for(IGroup g : filteredGroups) {
        	for(int i = 0 ;i < ListEtu.length()-1;i++) {
        		Etudiant etu = ListEtu.get(i);
        		if(etu.getGroup().issetGroupTD()) {
	        		if(etu.getGroup().getGroupTD().equals(g)) {etu.getGroup().setGroupTD(null);}
        		}
        		if(etu.getGroup().issetGroupTP()) {
	        		if(etu.getGroup().getGroupTP().equals(g)) {etu.getGroup().setGroupTP(null);}
        		}
        	}
        }

        
        ListGroups.removeAll(filteredGroups);
            
        filteredGroups.clear(); 
        
        actualiserListeGroupes();
    }

    
    private void genererGroupesLocaux(int nbTD, int tailleTD, int nbTP, int tailleTP) {
    	System.out.println("Génération de " + nbTD + " groupes de TD");
        for (int i = 0; i < nbTD; i++) {
            GroupTD gTD = new GroupTD(i, "GroupTD" + (i + 1), tailleTD);
            ListGroups.add(gTD);
        }

        // 3. Générer les TP
        System.out.println("Génération de " + nbTP + " groupes de TP");
        for (int j = 0; j < nbTP; j++) { 
            GroupTP gTP = new GroupTP(j, "GroupTP" + (j + 1), tailleTP);
            ListGroups.add(gTP);
        }
    
    }
    
    @FXML
    private void exporterTout() {
        // 1. Choisir l'emplacement du fichier
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Enregistrer l'export");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));
        java.io.File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
                // En-tête du CSV
                writer.println("GroupTP;Etudiants");

                for (IGroup g : ListGroups) {
                    // Récupérer les membres
                    StringBuilder membres = new StringBuilder();
                    for (Etudiant e : g.GetEtudiant()) {
                        membres.append(e.getNomComplet()).append(", ");
                    }


                    // Écriture de la ligne
                    writer.println(g.toString() + ";" + membres.toString() + ";" );
                }

                new Alert(Alert.AlertType.INFORMATION, "Exportation réussie !").show();

            } catch (java.io.IOException e) {
                new Alert(Alert.AlertType.ERROR, "Erreur lors de l'export : " + e.getMessage()).show();
            }
        }
    }
}