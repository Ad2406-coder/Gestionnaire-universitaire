package API;

import java.net.URI;
import Base.*;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.google.gson.Gson;

import java.util.ArrayList;

public class APIClient {
    // 1. URL propre (on s'arrête avant le ?)
    private static final String BASE_URL = "https://webdev.iut-orsay.fr/~adaly1/SAE/api/index.php";
    
    // 2. Auth SERVEUR (adaly1)
    private static final String IUT_USER = "adaly1"; 
    private static final String IUT_PASS = "VilgéIUT24$";

    
    
    

    // Méthode utilitaire pour ajouter l'Auth Basic à n'importe quelle requête
    private HttpRequest.Builder baseRequest(String url) {
        String auth = IUT_USER + ":" + IUT_PASS;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Basic " + encodedAuth); // On franchit le serveur
    }

    public String authentifier(String userLogin, String userPass) throws Exception {
        // Auth APPLICATIVE (les paramètres user et pass pour ta BDD)
        String loginEnc = URLEncoder.encode(userLogin, StandardCharsets.UTF_8);
        String passEnc = URLEncoder.encode(userPass, StandardCharsets.UTF_8);
        
        // Construction de l'URL correcte : index.php?action=login&user=...&pass=...
        String finalUrl = BASE_URL + "?action=login&user=" + loginEnc + "&pass=" + passEnc;
        
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = baseRequest(finalUrl).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
 // Utilisé pour charger TOUTES les données de la vue (Sondages, Promo, etc.)
    public String getRawJson(String action, String id) throws Exception {
        String finalUrl = BASE_URL + "?action=" + action + "&id=" + id;
        
        HttpClient client = HttpClient.newHttpClient();
        return client.send(baseRequest(finalUrl).GET().build(), HttpResponse.BodyHandlers.ofString()).body();
    }
    
    
    
    
    
    
    
    

    
    
    
    
    
    
    
    
    
    
    
    
}