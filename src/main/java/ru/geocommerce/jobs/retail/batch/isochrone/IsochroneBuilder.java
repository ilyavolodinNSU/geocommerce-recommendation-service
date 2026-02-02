package ru.geocommerce.jobs.retail.batch.isochrone;

import com.graphhopper.GraphHopper;
import com.graphhopper.config.Profile;
import com.graphhopper.isochrone.algorithm.*;
import com.graphhopper.routing.RouterConfig;
import com.graphhopper.routing.ev.BooleanEncodedValue;
import com.graphhopper.routing.ev.Subnetwork;
import com.graphhopper.routing.querygraph.QueryGraph;
import com.graphhopper.routing.util.DefaultSnapFilter;
import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.routing.util.TraversalMode;
import com.graphhopper.routing.weighting.Weighting;
import com.graphhopper.storage.index.LocationIndex;
import com.graphhopper.storage.index.Snap;
import com.graphhopper.util.PMap;
import org.locationtech.jts.geom.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

public class IsochroneBuilder {
    private final GraphHopper hopper;
    private final Triangulator triangulator;

    public IsochroneBuilder(GraphHopper hopper) {
        this.hopper = hopper;
        this.triangulator = new JTSTriangulator(new RouterConfig());
    }

    public List<Geometry> calculateIsochrones(double lat, double lon, String profileName, 
                                            int nBuckets, boolean reverseFlow, 
                                            long timeLimitInSeconds, 
                                            boolean fullGeometry, 
                                            double toleranceInMeter) {
        
        Profile profile = hopper.getProfile(profileName);
        if (profile == null) {
            throw new IllegalArgumentException("Profile not found: " + profileName);
        }

        LocationIndex locationIndex = hopper.getLocationIndex();
        Weighting weighting = hopper.createWeighting(profile, new PMap());
        EncodingManager encodingManager = hopper.getEncodingManager();
        BooleanEncodedValue inSubnetworkEnc = encodingManager.getBooleanEncodedValue(Subnetwork.key(profileName));
        
        Snap snap = locationIndex.findClosest(lat, lon, new DefaultSnapFilter(weighting, inSubnetworkEnc));
        if (!snap.isValid()) {
            throw new IllegalArgumentException("Point not found: " + lat + "," + lon);
        }

        QueryGraph queryGraph = QueryGraph.create(hopper.getBaseGraph(), snap);
        TraversalMode traversalMode = profile.hasTurnCosts() ? TraversalMode.EDGE_BASED : TraversalMode.NODE_BASED;
        
        // Создаем новый экземпляр ShortestPathTree для каждого вызова
        ShortestPathTree shortestPathTree = new ShortestPathTree(queryGraph, 
            queryGraph.wrapWeighting(weighting), reverseFlow, traversalMode);

        double timeLimitInMillis = timeLimitInSeconds * 1000.0;
        shortestPathTree.setTimeLimit(timeLimitInMillis + Math.max(timeLimitInMillis * 0.14, 200_000));
        
        ToDoubleFunction<ShortestPathTree.IsoLabel> timeFunction = label -> label.time;

        // Calculate interval values for each bucket
        List<Double> zs = new ArrayList<>();
        double delta = timeLimitInMillis / nBuckets;
        for (int i = 0; i < nBuckets; i++) {
            zs.add((i + 1) * delta);
        }

        try {
            // Perform triangulation
            Triangulator.Result triangulationResult = triangulator.triangulate(
                snap, queryGraph, shortestPathTree, timeFunction, 
                degreesFromMeters(toleranceInMeter));

            // Build contours for each time interval
            ContourBuilder contourBuilder = new ContourBuilder(triangulationResult.triangulation);
            List<Geometry> isochrones = new ArrayList<>();

            for (Double z : zs) {
                MultiPolygon isochrone = contourBuilder.computeIsoline(z, triangulationResult.seedEdges);
                
                if (fullGeometry) {
                    isochrones.add(isochrone);
                } else {
                    // Extract only the outer ring (simplified geometry)
                    GeometryFactory factory = isochrone.getFactory();
                    Point centerPoint = factory.createPoint(new Coordinate(lon, lat));
                    
                    Polygon mainPolygon = findMainConnectedComponent(isochrone, centerPoint);
                    if (mainPolygon != null) {
                        LinearRing exteriorRing = (LinearRing) mainPolygon.getExteriorRing();
                        isochrones.add(factory.createPolygon(exteriorRing));
                    } else {
                        isochrones.add(factory.createPolygon()); // Empty polygon if no match found
                    }
                }
            }

            return isochrones;
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Too few points found")) {
                // Возвращаем фоллбэк полигоны
                return createFallbackIsochrone(lat, lon, timeLimitInSeconds, nBuckets, fullGeometry);
            } else {
                throw e; // Перебрасываем другие ошибки
            }
        }
    }

    /**
     * Создает фоллбэк изохрону в виде круга вокруг точки, если нормальная изохрона не может быть рассчитана
     */
    private List<Geometry> createFallbackIsochrone(double lat, double lon, long timeLimitInSeconds, 
                                                  int nBuckets, boolean fullGeometry) {
        List<Geometry> fallbackIsochrones = new ArrayList<>();
        GeometryFactory factory = new GeometryFactory();
        
        // Рассчитываем радиус в метрах (приблизительно, средняя скорость пешком ~5 км/ч = ~1.4 м/с)
        double walkingSpeed = 1.4; // м/с
        double distanceInMeters = walkingSpeed * timeLimitInSeconds;
        
        for (int i = 0; i < nBuckets; i++) {
            // Радиус для текущего уровня
            double levelRadiusMeters = distanceInMeters * (i + 1) / nBuckets;
            
            // Преобразуем радиус в градусы (приблизительно)
            double radiusDegrees = levelRadiusMeters / 111320.0; // приблизительно
            
            // Создаем круговой полигон
            Coordinate center = new Coordinate(lon, lat);
            Geometry circle = createCircle(factory, center, radiusDegrees);
            
            if (!fullGeometry && circle instanceof Polygon) {
                // Возвращаем только внешнее кольцо
                Polygon poly = (Polygon) circle;
                circle = factory.createPolygon((LinearRing) poly.getExteriorRing());
            }
            
            fallbackIsochrones.add(circle);
        }
        
        return fallbackIsochrones;
    }
    
    /**
     * Создает круговой полигон вокруг центральной точки
     */
    private Geometry createCircle(GeometryFactory factory, Coordinate center, double radius) {
        Coordinate[] coords = new Coordinate[37]; // 360/10 + 1 = 37 точек (каждые 10 градусов)
        
        for (int i = 0; i <= 36; i++) {
            double angle = Math.toRadians(i * 10);
            double x = center.x + radius * Math.cos(angle);
            double y = center.y + radius * Math.sin(angle);
            coords[i] = new Coordinate(x, y);
        }
        
        LinearRing ring = factory.createLinearRing(coords);
        return factory.createPolygon(ring);
    }

    /**
     * Find the main connected component that contains the center point,
     * or the largest component if the center is not contained in any
     */
    private Polygon findMainConnectedComponent(MultiPolygon multiPolygon, Point centerPoint) {
        int maxPoints = 0;
        Polygon maxPolygon = null;
        
        for (int j = 0; j < multiPolygon.getNumGeometries(); j++) {
            Polygon polygon = (Polygon) multiPolygon.getGeometryN(j);
            if (polygon.contains(centerPoint)) {
                return polygon; // Return the polygon containing the center point
            }
            if (polygon.getNumPoints() > maxPoints) {
                maxPoints = polygon.getNumPoints();
                maxPolygon = polygon;
            }
        }
        return maxPolygon; // Return the largest polygon if none contains the center
    }

    /**
     * Convert distance in meters to approximate distance in degrees
     */
    private static double degreesFromMeters(double distanceInMeters) {
        return distanceInMeters / 111320.0; // Approximate conversion factor
    }
}