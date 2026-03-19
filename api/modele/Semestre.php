<?php
include_once("modele.php");

class Semestre extends Modele {
    protected static $objet = "Semestre";
    protected static $cle = "NumSemestre";

    protected int $NumSemestre;
    protected string $Nomsemestre; 

    public function afficher() {
    }
}
?>