package ru.geocommerce.jobs.retail.batch.isochrone;

import java.util.List;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.stereotype.Service;

import com.graphhopper.GraphHopper;
import com.graphhopper.util.GHUtility;

import com.graphhopper.config.Profile;

@Service
@StepScope
public class IsochroneService {
    private final GraphHopper hopper = new GraphHopper();
    private final IsochroneBuilder isochroneBuilder;

    public IsochroneService() {
        hopper.setOSMFile("novosibirsk_oblast-latest.osm.pbf");
        hopper.setGraphHopperLocation("target/isochrone-graph-cache");
        hopper.setEncodedValuesString("foot_access, hike_rating, foot_priority, country, road_class, foot_road_access, mtb_rating, foot_average_speed");
        hopper.setProfiles(new Profile("foot").setCustomModel(GHUtility.loadCustomModelFromJar("foot.json")));
        hopper.importOrLoad();
        this.isochroneBuilder = new IsochroneBuilder(hopper);
    }

    public Polygon calcIsochronePolygon(double lat, double lon) {
        List<Geometry> isochrones = isochroneBuilder.calculateIsochrones(
            lat,
            lon,
            "foot",
            1,
            false,
            300,
            true,
            50.0
        );

        if(isochrones.isEmpty()) return null;
        
        Geometry geom = isochrones.get(0);

        if (geom instanceof Polygon) return (Polygon) geom;
        else if (geom instanceof MultiPolygon) return (Polygon) geom.getGeometryN(0);

        return null;
    }
}
