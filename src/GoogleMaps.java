import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

public class GoogleMaps {

    public static Location findUser() throws RuntimeException {
        String apiKey = System.getenv("MY_API_KEY");
        if (apiKey == null ) {
            throw new RuntimeException("Need Google API Key, Refer to GitHub");
        }
        String url = "https://www.googleapis.com/geolocation/v1/geolocate?key=" + apiKey;

        String jsonPayLoad = """
                {
                    "considerIp": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayLoad))
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new RuntimeException("Connect to the Internet");
        }

        if (response.statusCode() == 200) {
            JSONObject json = new JSONObject(response.body()).getJSONObject("location");
            return new Location(json.getDouble("lat"), json.getDouble("lng"), "Your Location");
        } else {
            throw new RuntimeException("Status code wasn't 200");
        }
    }

    public static ArrayList<Location> search(String item) throws Exception {
        String apiKey = System.getenv("MY_API_KEY");
        if (apiKey == null ) {
            throw new RuntimeException("Need Google API Key, Refer to GitHub");
        }
        String url = "https://places.googleapis.com/v1/places/:searchText";

        Location user = GoogleMaps.findUser();

        String jsonPayLoad = String.format("""
                {
                    "textQuery": \"%s\",
                    "rankPreference": "RELEVANCE",
                    "maxResultCount": 20,
                    "locationBias": {
                        "circle": {
                            "center": {
                                "latitude": %f,
                                "longitude": %f
                            },
                            "radius": 5000.0
                        }
                    }
                }
                """, item, user.getLatitude(), user.getLongitude());

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .header("Content-Type", "application/json")
                .header("X-Goog-Api-Key", apiKey)
                .header("X-Goog-FieldMask", "places.displayName,places.formattedAddress,places.location")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayLoad))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            try {
                JSONArray places = new JSONObject(response.body()).getJSONArray("places");
                ArrayList<Location> locations = new ArrayList<>();
                for (int i = 0; i < places.length(); i++) {
                    JSONObject place = places.getJSONObject(i);
                    JSONObject name = place.getJSONObject("displayName");
                    JSONObject info = place.getJSONObject("location");
                    Location location = new Location(info.getDouble("latitude"), info.getDouble("longitude"),
                            name.getString("text"), place.getString("formattedAddress"));
                    locations.add(location);
                }
                return locations;
            } catch (Exception e) {
                throw new RuntimeException("No Locations Found");
            }
        } else {
            throw new RuntimeException("Status code wasn't 200");
        }

    }
}
