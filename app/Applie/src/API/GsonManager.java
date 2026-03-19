package API;

import com.google.gson.*;
import Base.*;
import tree.List;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.lang.reflect.Type;
import java.sql.Date;
import java.util.ArrayList;
import com.google.gson.reflect.TypeToken;

import Appli.main;

public class GsonManager {
    private static ArrayList<Bac> ListBac = new ArrayList<>();
    private static ArrayList<Semestre> ListSemestre = new ArrayList<>();
    public static ArrayList<Sondage> listSondages = new ArrayList<>();
    public static ArrayList<Question> listQuestions = new ArrayList<>();
    public static ArrayList<Repond> listReponses = new ArrayList<>();
    public static ArrayList<Promotion> listPromos = new ArrayList<>();
    public static ArrayList<Matiere> listMatiere = new ArrayList<>();
    public static List<Etudiant> listEtu = new List<>();
    
    
    public static void clearAllData() {
    	listSondages.clear();
        listQuestions.clear();
        listReponses.clear();
        listPromos.clear();
        listEtu = new List<>();

    }

     
    public static Gson createSondagePageGson() {
        return new GsonBuilder()
        		.registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> 
        LocalDate.parse(json.getAsJsonPrimitive().getAsString()))
    .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, type, ctx) -> 
        new JsonPrimitive(src.toString()))
            .registerTypeAdapter(Etudiant.class, (JsonDeserializer<Etudiant>) (json, type, ctx) -> {
                
                clearAllData();
                JsonArray rows = json.getAsJsonArray();
                if (rows.size() == 0) return null;

                // --- 1. Extraction des infos Étudiant (Ligne 0) ---
                JsonObject first = rows.get(0).getAsJsonObject();
                
                Promotion promo = new Promotion(
                    first.get("NumPromo").getAsInt(), 
                    null, 0    
                );
                // Sécurité pour le NomPromo qui est null dans ton JSON
                String nomP = (first.has("NomPromo") && !first.get("NomPromo").isJsonNull()) 
                              ? first.get("NomPromo").getAsString() : "Promotion Inconnue";
                promo.setNomPromo(nomP);
                listPromos.add(promo);

                Etudiant etu = new Etudiant(
                    first.get("Numetu").getAsInt(),
                    first.get("Nometu").getAsString(),
                    first.get("Prenometu").getAsString(),
                    first.get("GenreEtu").getAsString(),
                    first.get("MailProEtu").getAsString(),
                    // Utilisation de .isJsonNull() pour éviter le crash sur les mails/adresse
                    (first.has("MailPersoEtu") && !first.get("MailPersoEtu").isJsonNull()) ? first.get("MailPersoEtu").getAsString() : "",
                    (first.has("AddrEtu") && !first.get("AddrEtu").isJsonNull()) ? first.get("AddrEtu").getAsString() : "",
                    null, promo
                );

                // --- 2. Boucle sur toutes les lignes du JSON ---
                for (JsonElement rowElement : rows) {
                    JsonObject row = rowElement.getAsJsonObject();
                    
                    // A. GESTION DU SONDAGE (Vérifie si on l'a déjà créé)
                    int idS = row.get("Numsondage").getAsInt();
                    Sondage s = findSondageById(idS);
                    
                 // Dans GsonManager.java, lors de la création du Sondage
                    if (s == null) {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        Date debut = null;
                        Date fin = null;
                        try {
                            if (row.has("DateDebutSondage") && !row.get("DateDebutSondage").isJsonNull()) 
                                debut = (Date) sdf.parse(row.get("DateDebutSondage").getAsString());
                            if (row.has("DateFinSondage") && !row.get("DateFinSondage").isJsonNull()) 
                                fin = (Date) sdf.parse(row.get("DateFinSondage").getAsString());
                        } catch (Exception e) { e.printStackTrace(); }

                        s = new Sondage(
                            row.get("Numsondage").getAsInt(),
                            row.get("nomsondage").getAsString(),
                            row.get("typesondage").getAsInt() == 1,
                            promo, 
                            debut, fin
                        );
                        listSondages.add(s);
                    }

                    // B. GESTION DE LA QUESTION
                    Question q = new Question(
                        row.get("Numquestion").getAsInt(),
                        row.get("TextQuestion").getAsString()
                    );
                    s.addQuestion(q);
                    listQuestions.add(q);

                    // C. GESTION DE LA RÉPONSE (le "texteReponse" de ta vue)
                    if (row.has("texteReponse") && !row.get("texteReponse").isJsonNull()) {
                        String txt = row.get("texteReponse").getAsString();
                        Repond r = new Repond(etu, s, q, txt);
                        listReponses.add(r);
                    }
                }
                return etu;
            })
            .create();
    }

    private static Sondage findSondageById(int id) {
        for (Sondage s : listSondages) {
            if (s.getNumSondage() == id) return s;
        }
        return null;
}
    
    public static Gson GsonLogin() {
        return new GsonBuilder()
            .registerTypeAdapter(Etudiant.class, (JsonDeserializer<Etudiant>) (json, type, ctx) -> {
                // Ici, on reçoit un JsonObject, pas un JsonArray
                JsonObject obj = json.getAsJsonObject();

                // Création simple pour la session
                return new Etudiant(
                    obj.get("Numetu").getAsInt(),
                    obj.get("Nometu").getAsString(),
                    obj.get("Prenometu").getAsString(),
                    obj.get("numPromo").getAsInt()
                );
            })
            .create();
    }
    
    
    
    public static Gson createNotesGson() {
        return new GsonBuilder()
            .registerTypeAdapter(new TypeToken<ArrayList<Note>>(){}.getType(), (JsonDeserializer<ArrayList<Note>>) (json, typeOfT, context) -> {
                
                ArrayList<Note> listResultat = new ArrayList<>();
                JsonArray array = json.getAsJsonArray();
                clearAllData();
  

                for (JsonElement element : array) {
                    JsonObject obj = element.getAsJsonObject();

                    // 1. Extraction des données brutes du JSON
                    int numEtu = obj.get("numEtu").getAsInt();
                    String nomSem = obj.get("nomSemestre").getAsString();
                    String nomMat = obj.get("nomMatiere").getAsString();
                    float val = obj.get("valeur").getAsFloat();
                    float valMax = obj.get("valeurMax").getAsFloat();                  

                    Matiere matiereExistante = null;
                    for (Matiere m : listMatiere) {
                        if (m.getNomMatiere().equalsIgnoreCase(nomMat)) {
                            matiereExistante = m;
                            break;
                        }
                    }

                    if (matiereExistante == null) {
                        matiereExistante = new Matiere(-1, nomMat);
                        listMatiere.add(matiereExistante);
                    }

                    // 3. On fait pareil pour le Semestre pour éviter les doublons dans ta ComboBox
                    Semestre semestreExistant = null;
                    for (Semestre s : ListSemestre) {
                        if (s.getNomSemestre().equalsIgnoreCase(nomSem)) {
                            semestreExistant = s;
                            break;
                        }
                    }

                    if (semestreExistant == null) {
                        semestreExistant = new Semestre(-1, nomSem);
                        ListSemestre.add(semestreExistant);
                    }
                    
                    
                    
                    Note n = new Note(-1, val, valMax, (Etudiant)main.getCurrentUser(), semestreExistant, matiereExistante);
                    
                    listResultat.add(n);
                }
                return listResultat;
            })
            .create();
    }
    
    
    
    
    
    
	public static Gson createGroupPageGson() {
	    java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<Etudiant>>(){}.getType();
	
	    return new GsonBuilder()
	    	.registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, ctx) -> 
	            LocalDate.parse(json.getAsJsonPrimitive().getAsString()))
	        .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, type, ctx) -> 
	            new JsonPrimitive(src.toString()))
	        .registerTypeAdapter(listType, (JsonDeserializer<List<Etudiant>>) (json, typeOfT, context) -> {
	            
	        	List<Etudiant> listResultat = new List<>();
	            JsonArray array = json.getAsJsonArray();
	            clearAllData();
	            ArrayList<GroupTP> ListGroupTP = new ArrayList<GroupTP>();
	            ArrayList<GroupTD> ListGroupTD = new ArrayList<GroupTD>();
	
	            for (JsonElement element : array) {
	                JsonObject obj = element.getAsJsonObject();
	
	               
	                Bac bacObj = null;
	                if (obj.has("nomBac") && !obj.get("nomBac").isJsonNull()) {
	                    bacObj = new Bac(-1, obj.get("nomBac").getAsString());
	                    ListBac.add(bacObj);
	                }
	
	                // 2. Reconstruction des Groupes (TD et TP)
	                GroupTD td = null;
	                if (obj.has("nomGroupTD") && !obj.get("nomGroupTD").isJsonNull()) {
	                    td = new GroupTD(obj.get("NumGroupTD").getAsInt(), obj.get("nomGroupTD").getAsString());
	                    ListGroupTD.add(td);
	                }
	
	                GroupTP tp = null;
	                if (obj.has("nomGroupTP") && !obj.get("nomGroupTP").isJsonNull()) {
	                    tp = new GroupTP(obj.get("NumGroupTP").getAsInt(), obj.get("nomGroupTP").getAsString());
	                    ListGroupTP.add(tp);
	                }
	
	                // Objet Group qui fait le lien
	                Group groupeComplet = null;
	                if (obj.has("NumGroup") && !obj.get("NumGroup").isJsonNull()) {
	                    groupeComplet = new Group(obj.get("NumGroup").getAsInt(), td, tp);
	                }
	
	                // 3. Création de l'Etudiant avec ton constructeur
	                Etudiant etu = new Etudiant(
	                    obj.get("numEtu").getAsInt(),
	                    obj.get("nomEtu").getAsString(),
	                    obj.get("prenomEtu").getAsString(),
	                    obj.get("genreEtu").getAsString(),
	                    obj.get("mailProEtu").getAsString(),
	                    null, 
	                    null, 
	                    bacObj,
	                    null,
	                    groupeComplet
	                );
	                
	                
	                listResultat.add(-1,etu);
	                
	            }
	            return listResultat;
	        })
	        .create();
	}
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}