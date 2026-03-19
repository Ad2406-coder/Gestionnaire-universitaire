package Base;
import java.util.ArrayList;
import java.util.Date;

public class Sondage {
    private int numSondage;
    private String nomSondage;
    private boolean typeSondage; // 0 ou 1
    private Promotion promo;
    private Date dateDebut;
    private Date dateFin;
    private ArrayList<Question> questions = new ArrayList<>();
    public static ArrayList<Sondage> Sondages = new ArrayList<>();
    

    public Sondage(int num, String nom, boolean type, Promotion p, Date debut, Date fin) {
        this.numSondage = num;
        this.nomSondage = nom;
        this.typeSondage = type;
        this.promo = p;
        this.dateDebut = debut;
        this.dateFin = fin;
        Sondages.add(this);
    }

    public void addQuestion(Question q) { this.questions.add(q); }
    public ArrayList<Question> getQuestions() { return questions; }
    public String getNomSondage() {return nomSondage;}
    public Promotion getPromo() {return this.promo;}
    public Date getdateDebut() {return dateDebut;}
    
    public boolean estEnCours() {
        Date aujourdhui = new Date();
        // En cours si : après le début ET avant la fin
        return (dateDebut == null || aujourdhui.after(dateDebut)) && (dateFin == null || aujourdhui.before(dateFin));
    }

    public boolean estPasEncoreCommence() {
        Date aujourdhui = new Date();
        return dateDebut != null && aujourdhui.before(dateDebut);
    }

    public boolean estTerminer() {
        Date aujourdhui = new Date();
        return dateFin != null && aujourdhui.after(dateFin);
    }

	public int getNumSondage() {
		
		return this.numSondage;
	}

	public Date getDateFin() {
		return dateFin;
	}
	public Date getDateDebut() {
		return dateDebut;
	}
    
    
}



