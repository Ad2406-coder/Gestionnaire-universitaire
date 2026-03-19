<?php
include_once("modele.php");

class Bac extends Modele {
    // On définit la table et la clé primaire pour que le Modele sache où chercher
    protected static $objet = "bac";
    protected static $cle = "NumBac";

    // Les attributs doivent correspondre EXACTEMENT aux colonnes SQL
    // (Et aux @SerializedName que tu as mis en Java)
    protected int $NumBac;
    protected string $Nombac;

    // Pas besoin de plus, le Modele de base gère généralement le chargement
}
?>