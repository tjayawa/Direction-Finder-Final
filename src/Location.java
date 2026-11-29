import java.lang.String;
/*
Stores location to move a set of data around with real values
 */
public class Location {

    private double latitude;
    private double longitude;
    private String name;
    private String address;

    public Location(double latitude, double longitude) throws IllegalArgumentException {
        if ((latitude >= -90.0 && latitude <= 90.0) && (longitude >= -180.0 && longitude <= 180.0)) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.name = null;
            this.address = null;
        } else {
            throw new IllegalArgumentException();
        }
    }

    public Location(double latitude, double longitude, String name) {
        this(latitude, longitude);
        this.name = name;
    }

    public Location(double latitude, double longitude, String name, String address) {
        this(latitude, longitude, name);
        this.address = address;
    }

    public double getLatitude() {return this.latitude;}

    public double getLongitude() {return this.longitude;}

    public String getName() {return this.name;}

    public void setName(String name) {this.name = name;}

    public String getAddress() {return this.address;}

    public static boolean isLatitude(String input) {
        try {
            double l = Double.parseDouble(input.trim());
            if (l >= -90.0 && l <= 90.0) {
                return true;
            }
        } catch (NumberFormatException e) {

        }
        return false;
    }

    public static boolean isLongitude(String input) {
        try {
            double l = Double.parseDouble(input.trim());
            if (l >= -180.0 && l <= 180.0) {
                return true;
            }
        } catch (NumberFormatException e) {

        }
        return false;
    }

    //Artifact from MVP
    public static Location parseLocation(String location) throws IllegalArgumentException {
        if (location.matches("\\([+-]?(\\d+\\.\\d+), [+-]?(\\d+\\.\\d+)\\)")) {
            try {
                double latitude = Double.parseDouble(location.substring(location.indexOf("(") + 1, location.indexOf(",")));
                double longitude = Double.parseDouble(location.substring(location.indexOf(" ") + 1, location.indexOf(")")));
                if ((latitude >= -90.0 && latitude <= 90.0) && (longitude >= -180.0 && longitude <= 180.0)) {
                    return new Location(latitude, longitude);
                } else {
                    throw new IllegalArgumentException();
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException();
            }
        } else {
            throw new IllegalArgumentException();
        }
    }

    public static Location parseLocation(String la, String lo) throws IllegalArgumentException {
        try {
            double latitude = Double.parseDouble(la.trim());
            double longitude = Double.parseDouble(lo.trim());
            if ((latitude >= -90.0 && latitude <= 90.0) && (longitude >= -180.0 && longitude <= 180.0)) {
                return new Location(latitude, longitude);
            } else {
                throw new IllegalArgumentException();
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException();
        }
    }

    @Override
    public String toString() {
        return String.format("%f\u00B0 %s, %f\u00B0 %s", latitude, (latitude >= 0.0 ? "N" : "S"),
                longitude, (longitude >= 0.0 ? "E" : "W"));
    }
}
