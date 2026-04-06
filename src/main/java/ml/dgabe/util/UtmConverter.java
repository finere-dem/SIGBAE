package ml.dgabe.util;

import org.locationtech.proj4j.CRSFactory;
import org.locationtech.proj4j.CoordinateReferenceSystem;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;

public class UtmConverter {

    private static final CRSFactory crsFactory = new CRSFactory();
    private static final CoordinateReferenceSystem utm29n = crsFactory.createFromName("EPSG:32629");
    private static final CoordinateReferenceSystem wgs84 = crsFactory.createFromName("EPSG:4326");
    private static final CoordinateTransform transform = new CoordinateTransformFactory().createTransform(utm29n, wgs84);

    /**
     * Convertit les coordonnées UTM Zone 29N vers WGS84
     * @param utmE coordonnée Easting (ex: "E00617877")
     * @param utmN coordonnée Northing (ex: "N01400663")
     * @return un tableau {lat, lng} ou null si la conversion échoue
     */
    public static Double[] convertToWgs84(String utmE, String utmN) {
        if (utmE == null || utmN == null || utmE.trim().isEmpty() || utmN.trim().isEmpty()) {
            return null;
        }

        try {
            // Nettoyage et extraction : on conserve uniquement les chiffres et le point
            // Cela gère le cas où la cellule Excel renvoie "617877.0" ou "E00617877"
            String cleanE = utmE.replaceAll("[^0-9\\.]", "");
            String cleanN = utmN.replaceAll("[^0-9\\.]", "");

            double easting = Double.parseDouble(cleanE);
            double northing = Double.parseDouble(cleanN);

            ProjCoordinate result = new ProjCoordinate();
            transform.transform(new ProjCoordinate(easting, northing), result);

            double lng = result.x;
            double lat = result.y;

            // RG-08 : Validation obligatoire après conversion lat dans [10, 25] et lng dans [-18, 5]
            if (lat >= 10 && lat <= 25 && lng >= -18 && lng <= 5) {
                return new Double[]{lat, lng};
            } else {
                System.err.println("Warning: Coordonnées converties hors des bornes du Mali : lat=" + lat + ", lng=" + lng);
                return null;
            }
        } catch (Exception e) {
            System.err.println("Warning: Erreur lors de la conversion UTM: " + e.getMessage());
            return null;
        }
    }
}
