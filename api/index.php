<?php

// On se connecte à la bdd
require_once("config/connexion.php");
Connexion::connect();

// Inclusion du contrôleur qui gère la logique
require_once("ControleurAPI.php");

// Configuration des headers pour le JSON
header("Content-Type: application/json");

// Récupération des informations de la requête
$methode = $_SERVER['REQUEST_METHOD'];
$action = $_GET['action'] ?? null;
$classe = $_GET['classe'] ?? '';

try {
    switch ($action) {
        // --- ROUTES ÉTUDIANTS ---
        case 'etudiants':
            if ($methode === 'GET') {
                $nom = $_GET['nom'] ?? null;
                ControleurAPI::getEtudiants($nom);
            }
            break;
        case 'login':
            $user = $_GET['user'] ?? null;
            $pass = $_GET['pass'] ?? null;
            ControleurAPI::login($user, $pass);
            break;
        case 'bacs':
            $listeBacs = Bac::getAll(); 
            ControleurAPI::envoyer($listeBacs);
            break;
        case 'get_all': 
                if (class_exists($classe)) {
                    $donnees = $classe::getAll(); 
                    // S'assurer que ControleurAPI::envoyer fait bien un json_encode de la LISTE
                    ControleurAPI::envoyer($donnees); 
                } else {
                    ControleurAPI::envoyer(["error" => "La classe $classe n'existe pas"]);
                }
                break;


        case 'getobjects':
                $nomClasse = $_GET['Class']; 
                $idValeur = $_GET['id']; 
                
                
                if (class_exists($nomClasse)) {
                    $resultat = $nomClasse::getObjectByid($idValeur); 
                    ControleurAPI::envoyer($resultat);
                } else {
                    ControleurAPI::envoyer(["error" => "Classe $nomClasse introuvable"]);
                }
            break;


            case 'VueEtu1':
                $id = $_GET['id']; 
                $resultat = ControleurAPI::ViewEtudiant($id);
                ControleurAPI::envoyer($resultat);
                break;

        case 'VueNotesEtu':
            $id = $_GET['id']; 
            $resultat = ControleurAPI::ViewNotesEtudiant($id);
            ControleurAPI::envoyer($resultat);
            break;

            case 'VueGroupes':
                if (isset($_GET['id'])) {
                    $numPromo = $_GET['id']; 
                    $resultat = ControleurAPI::ViewGroupesEtudiant($numPromo);
                    ControleurAPI::envoyer($resultat);
                } else {
                    ControleurAPI::envoyer(["error" => "numPromo manquant"]);
                }
                break;   

        case 'stats-etudiants':
            if ($methode === 'GET') {
                ControleurAPI::getStatsEtudiants();
            }
            break;

        // --- ROUTES SONDAGES ---
        case 'sondages':
            if ($methode === 'GET') {
                $id = $_GET['id'] ?? null;
                ControleurAPI::getSondages($id);
            } elseif ($methode === 'POST') {
                $donnees = json_decode(file_get_contents("php://input"), true);
                ControleurAPI::creerSondage($donnees);
            }
            break;
        
        case 'stats-sondages':
            if ($methode === 'GET') {
                ControleurAPI::getStatsSondages();
            }
            break;

        // --- ROUTES ENSEIGNANTS / PROMO / GROUPES ---
        case 'enseignants':
            ControleurAPI::getEnseignants();
            break;

        case 'groupes':
            if ($methode === 'GET') {
                ControleurAPI::getGroupes();
            } elseif ($methode === 'POST') {
                $donnees = json_decode(file_get_contents("php://input"), true);
                ControleurAPI::creerGroupe($donnees);
            }
            break;

        case 'affecter-etudiant':
            if ($methode === 'POST' || $methode === 'PUT') {
                $idEtu = $_GET['idEtudiant'] ?? null;
                $idGrp = $_GET['idGroupe'] ?? null;
                ControleurAPI::ajouterEtudiantGroupe($idEtu, $idGrp);
            }
            break;

        default:
            http_response_code(404);
            $actionSaisie = $action ?? 'aucune';
            echo json_encode([
                "erreur" => "Requête inconnue", 
                "action_demandee" => $actionSaisie,
                "message" => "Veuillez vérifier l'orthographe de l'action dans l'URL."
            ], JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
            break;
    }
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["erreur" => "Erreur serveur", "details" => $e->getMessage()]);
}