<?php
include_once("modele.php");

class ReponseSondage extends Modele {
    protected static $objet = "vue_reponses_etudiants_promo";
    protected static $cle = "Numetu";

    protected int $Numetu;
    protected string $Prenometu;
    protected string $Nometu;
    protected string $MailProEtu;
    protected string $NomPromo; 
    protected string $nomsondage;
    protected string $TextQuestion;
    protected string $LibelleReponse;
}