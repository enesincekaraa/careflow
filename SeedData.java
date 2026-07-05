import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Random;

public class SeedData {

    private static final String[] CITIES = {
            "Istanbul, Turkey",
            "Ankara, Turkey",
            "Izmir, Turkey",
            "Bursa, Turkey",
            "Berlin, Germany"
    };

    private static final String[] FIRST_NAMES = {
            "Ahmet", "Ayse", "Mehmet", "Elif", "Can"
    };

    private static final Random random = new Random();
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final int TOTAL_REQUESTS = 30;

    public static void main(String[] args) throws Exception {
        int successCount = 0;
        int failCount = 0;

        for (int i = 1; i <= TOTAL_REQUESTS; i++) {
            String city = CITIES[random.nextInt(CITIES.length)];
            String name = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String email = "seed" + i + "_" + random.nextInt(100000) + "@example.com";

            String jsonBody = """
                    {
                      "name": "%s",
                      "email": "%s",
                      "address": "%s",
                      "dateOfBirth": "1995-05-10"
                    }
                    """.formatted(name, email, city);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:4000/patients"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                successCount++;
                System.out.println("[" + i + "/" + TOTAL_REQUESTS + "] OK   -> " + name + " | " + city);
            } else {
                failCount++;
                System.out.println("[" + i + "/" + TOTAL_REQUESTS + "] FAIL (HTTP " + response.statusCode() + ")");
            }

            Thread.sleep(200);
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("Tamamlandı. Başarılı: " + successCount + " | Başarısız: " + failCount);
    }
}