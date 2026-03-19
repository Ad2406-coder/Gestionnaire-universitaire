package Base;

import com.google.gson.annotations.SerializedName;

public class Bac {
//////// Attributs 
@SerializedName("NumBac")
    private int numBac;
@SerializedName("Nombac")
    private String nomBac;

/////// Constructeur 
    public Bac(int numBac, String nomBac) {
        this.numBac = numBac;
        this.nomBac = nomBac;
        }

//////Getter / Setter
    public int getNumBac() { return numBac; }


    public void setNumBac(int numBac) { this.numBac = numBac; }


    public String getNomBac() { return nomBac; }


    public void setNomBac(String nomBac) { this.nomBac = nomBac; }
    
/////// FONCTION STATIQUE 

 
/////// FONCTION 
}
