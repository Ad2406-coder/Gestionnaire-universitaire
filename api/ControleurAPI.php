<?php
// ControleurAPI.php

// Chargement automatique des modèles depuis le dossier "modele"
spl_autoload_register(function ($classe) {
    $chemin = __DIR__ . "/modele/" . $classe . ".php";
    if (file_exists($chemin)) {
        require_once($chemin);
    }
});

class ControleurAPI {
    // Fonction pour envoyer la réponse JSON
    public static function envoyer($donnees, $code = 200) {
        http_response_code($code);
        echo json_encode($donnees, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
        exit;
    }

    // --- LOGIQUE ÉTUDIANT ---
    public static function getEtudiants($nom = null) {
        if ($nom) {
            $sql = "SELECT * FROM Etudiant WHERE NomEtu = ?";
            $res = Etudiant::executeRequete($sql, [$nom])->fetchAll(PDO::FETCH_ASSOC);
            self::envoyer($res);
        }
        self::envoyer(Etudiant::getAll());
    }
    public static function login($login, $mdp) {
        // 1. On cherche d'abord dans les étudiants
        $sql = "SELECT Numetu, Nometu, Prenometu ,numPromo FROM Etudiant WHERE MailProEtu = ? AND password = ?";
        $user = Etudiant::executeRequete($sql, [$login, $mdp])->fetch(PDO::FETCH_ASSOC);
    
        if ($user) {
            // ICI : On ajoute le rôle manuellement dans le tableau PHP
            $user['role'] = 'etudiant'; 
            self::envoyer($user); // Renverra {"Numetu":..., "role":"etudiant", ...}
            return;
        }
    
        // 2. Si pas d'étudiant, on cherche dans les enseignants
        $sql2 = "SELECT NumEnsei, NomEnsei, PrenomEnsei FROM Enseignant WHERE MailProEnsei = ? AND password = ?";
        $user2 = Enseignant::executeRequete($sql2, [$login, $mdp])->fetch(PDO::FETCH_ASSOC);
    
        if ($user2) {
            // ICI : On ajoute le rôle manuellement
            $user2['role'] = 'enseignant';
            self::envoyer($user2);
            return;
        }
    
        // 3. Si rien n'est trouvé
        self::envoyer(["erreur" => "Identifiants invalides"], 200);
    }


    public static function ViewEtudiant($id) {
        $sql = "SELECT * FROM vue_page_etudiant_sondage WHERE Numetu = ?";
    
        $prepare = Connexion::pdo()->prepare($sql);
        $prepare->execute([$id]);
        return $prepare->fetchAll(PDO::FETCH_ASSOC);

    }
    public static function ViewNotesEtudiant($id) {
        $sql = "SELECT * FROM VueNotesEtudiant WHERE numEtu = ?";
    
        $prepare = Connexion::pdo()->prepare($sql);
        $prepare->execute([$id]);
        return $prepare->fetchAll(PDO::FETCH_ASSOC);
    }
    public static function ViewGroupesEtudiant($numPromo) {
        $sql = "SELECT * FROM VueGroupesEtudiant WHERE numPromo = ?";
    
        $prepare = Connexion::pdo()->prepare($sql);
        $prepare->execute([$numPromo]);
        
        return $prepare->fetchAll(PDO::FETCH_ASSOC);
    }



    public static function getStatsEtudiants() {
        self::envoyer([
            "total" => Etudiant::count(),
            "apprentis" => Etudiant::countApprentis(),
            "redoublants" => redoublement::count()
        ]);
    }

    // --- LOGIQUE SONDAGE ---
    public static function getSondages($id = null) {
        if ($id) {
            $sql = "SELECT * FROM Sondage WHERE Numsondage = ?";
            $res = Sondage::executeRequete($sql, [$id])->fetchAll(PDO::FETCH_ASSOC);
            self::envoyer($res);
        }
        self::envoyer(Sondage::getAll());
    }

    public static function getStatsSondages() {
        self::envoyer([
            "en_cours" => Sondage::countEnCours(),
            "termines" => Sondage::countTermines(),
            "total" => Sondage::count()
        ]);
    }

    public static function creerSondage($donnees) {
        $id = Sondage::save($donnees);
        self::envoyer(["message" => "Sondage créé", "id" => $id], 201);
    }

    // --- LOGIQUE ENSEIGNANT ---
    public static function getEnseignants() {
        self::envoyer([
            "enseignants" => Enseignant::getAll(),
            "responsables" => Enseignant::countResponsables()
        ]);
    }

    // --- LOGIQUE GROUPE ---
    public static function getGroupes() {
        self::envoyer(Groupe::getAll());
    }

    public static function creerGroupe($donnees) {
        $id = Groupe::save($donnees);
        self::envoyer(["message" => "Groupe créé", "id" => $id], 201);
    }

    public static function ajouterEtudiantGroupe($idEtudiant, $idGroupe) {
        $sql = "UPDATE Etudiant SET NumGroup = ? WHERE NumEtu = ?";
        Etudiant::executeRequete($sql, [$idGroupe, $idEtudiant]);
        self::envoyer(["status" => "Succès", "message" => "Étudiant $idEtudiant ajouté au groupe $idGroupe"]);
    }
}