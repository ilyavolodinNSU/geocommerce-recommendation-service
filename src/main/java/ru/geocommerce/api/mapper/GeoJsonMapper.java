package ru.geocommerce.api.mapper;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.springframework.stereotype.Component;

@Component
public class GeoJsonMapper {
    private final GeoJsonWriter geoJsonWriter;

    public GeoJsonMapper() {
        this.geoJsonWriter = new GeoJsonWriter();
        this.geoJsonWriter.setEncodeCRS(false);
    }

    public String geometryToGeoJson(Geometry geom) {
        return geom==null ? null : geoJsonWriter.write(geom);
    }
}
