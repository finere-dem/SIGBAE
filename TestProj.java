import org.locationtech.proj4j.CRSFactory;
import org.locationtech.proj4j.CoordinateReferenceSystem;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;

public class TestProj {
    public static void main(String[] args) {
        try {
            CRSFactory crsFactory = new CRSFactory();
            CoordinateReferenceSystem utm29n = crsFactory.createFromName("EPSG:32629");
            CoordinateReferenceSystem wgs84 = crsFactory.createFromName("EPSG:4326");
            CoordinateTransform transform = new CoordinateTransformFactory().createTransform(utm29n, wgs84);

            double easting = 617877.0;
            double northing = 1400663.0;

            ProjCoordinate result = new ProjCoordinate();
            transform.transform(new ProjCoordinate(easting, northing), result);

            System.out.println("Result: x(lng)=" + result.x + ", y(lat)=" + result.y);
            
            // Testing the replacement logic
            String utmE = "617877.0";
            String cleanE = utmE.replaceAll("[^0-9]", "");
            System.out.println("CleanE of '617877.0' = '" + cleanE + "' (parsed as " + Double.parseDouble(cleanE) + ")");
            
            String truecleanE = utmE.replaceFirst("\\.0$", "").replaceAll("[^0-9]", "");
            System.out.println("True CleanE of '617877.0' = '" + truecleanE + "' (parsed as " + Double.parseDouble(truecleanE) + ")");
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
