package Base;

import java.util.ArrayList;

import com.google.gson.annotations.SerializedName;

public class Semestre {
//////// Attributs 

@SerializedName("NumSemestre")
    private int NumSemestre;
    @SerializedName("Nomsemestre")
    String NomSemestre;
    public static ArrayList<Semestre> ListSemestre = new ArrayList<Semestre>();

//////// Constructeur avec paramètres 
    public Semestre(int NumSemestre, String NomSemestre) {
        this.NumSemestre = NumSemestre;
        this.NomSemestre = NomSemestre;
        ListSemestre.add(this);
    }

    @Override
    public String toString() {
        return this.getNomSemestre();
    }
//////// Getter / Setter
///
    public String getNomSemestre() {
    	return NomSemestre;
    }
    public int getNumSemestre() {
    	return NumSemestre;
    }
//////// Fonction 
}
