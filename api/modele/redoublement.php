<?php
    require_once("modele.php");

    class redoublement extends Modele 
    {
        protected static $objet = "redoublement"; 
        protected static $cle = "Numredoublement"; 

        protected $Numredoublement;
        protected $NumPromo;
        protected $Numetu;
    }
?>