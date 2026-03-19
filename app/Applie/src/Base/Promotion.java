package Base;

import java.time.LocalDate;
import java.util.ArrayList;

import com.google.gson.annotations.SerializedName;

public class Promotion {
//////// Attributs 
   @SerializedName("NumPromo")
    private int numPromo;
   @SerializedName("NomPromo")
   String NomPromo ="";
   @SerializedName("NumSemestre")
    private Semestre numSemestre;
   @SerializedName("Numdate ")
    private int annee ;
    public static ArrayList<Promotion> ListPromo = new  ArrayList<Promotion>();

//////// Constructeur avec paramètres 
    public Promotion(int numPromo, Semestre numSemestre, int annee) {
        this.numPromo = numPromo;
        this.numSemestre = numSemestre;
        this.annee = annee;
        ListPromo.add(this);
    }
    public Promotion(int numPromo) {
        this.numPromo = numPromo;
    }
    

//////// Getter / Setter 
    @Override
    public String toString() {
        return this.getNomPromo();
    }


public String getNomPromo() {
	return "promotion ";
}
public Semestre getnumSemestre() {
	return numSemestre;
}
public int getnumPromo() {
	return numPromo;
}


public void setNomPromo(String nomP) {
	this.NomPromo = nomP;
	
}

//////// Fonction 

}
