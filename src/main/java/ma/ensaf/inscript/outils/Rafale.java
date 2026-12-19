package ma.ensaf.inscript.outils;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Trois étudiants tentent simultanément une inscription REST. */
public class Rafale {
    public static void main(String[] args) {
        String code = args.length == 0 ? "M299" : args[0];
        String[][] comptes = {{"D130000101","salma2026"},{"D130000103","youssef2026"},{"D130000104","hajar2026"}};
        HttpClient client = HttpClient.newHttpClient();
        List<CompletableFuture<HttpResponse<String>>> appels = new ArrayList<>();
        for (String[] compte : comptes) {
            String identifiants = Base64.getEncoder().encodeToString((compte[0]+":"+compte[1]).getBytes(StandardCharsets.UTF_8));
            String json = "{\"cne\":\""+compte[0]+"\",\"code\":\""+code+"\"}";
            HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:8080/inscript/api/inscriptions"))
                    .header("Content-Type","application/json").header("Authorization","Basic "+identifiants)
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build();
            appels.add(client.sendAsync(req,HttpResponse.BodyHandlers.ofString()));
        }
        for (var appel : appels) {
            var rep = appel.join();
            System.out.println(rep.statusCode()+" "+rep.body());
        }
    }
}
