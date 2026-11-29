import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.prefs.Preferences;

public class GoogleMaps {

    //To get Apikey from Computer\HKEY_CURRENT_USER\Software\JavaSoft\Prefs\
    private static final Preferences prefs = Preferences.userNodeForPackage(SecretKeyManager.class);
    private static final String KEY_NAME = "MAP_GOOGLE_API_KEY";

    //Tests apiKey given through GeoLocation Api and Places Api
    public static boolean testKey(String apiKey) throws Exception {
        if (apiKey == null) {
            return false;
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
        HttpResponse<String> response1;
        try {
            response1 = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new RuntimeException("Connect to the Internet");
        }

        jsonPayLoad = """
                {
                    "textQuery": USA
                }
                """;

        HttpRequest.newBuilder()
                .uri(new URI(url))
                .header("Content-Type", "application/json")
                .header("X-Goog-Api-Key", apiKey)
                .header("X-Goog-FieldMask", "places.displayName,places.formattedAddress,places.location")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayLoad))
                .build();

        HttpResponse<String> response2;
        try {
            response2 = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new RuntimeException("Connect to the Internet");
        }

        boolean geolocation = response1.statusCode() == 200;
        boolean places = response2.statusCode() == 200;

        if (response1.statusCode() == 200 && response2.statusCode() == 200) {

            return true;
        } else {
            ArrayList<String> needs = new ArrayList<>();
            if (!geolocation) {needs.add("Need GeoLocation Api");}
            if (!places) {needs.add("Need Places Api");}
            throw new RuntimeException(String.join(" and ", needs));
        }
    }

    public static Location findUser() throws RuntimeException {
        String apiKey = prefs.get(KEY_NAME, null);
        //Final safeguard against no apiKey being present
        if (apiKey == null) {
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

        //Both Api needs internet to function and Both require GeoLocation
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
        String apiKey = prefs.get(KEY_NAME, null);
        //Final safeguard against no apiKey being present
        if (apiKey == null) {
            throw new RuntimeException("Need Google API Key, Refer to GitHub");
        }
        String url = "https://places.googleapis.com/v1/places/:searchText";

        //Would throw an Internet Error before this methods search request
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
