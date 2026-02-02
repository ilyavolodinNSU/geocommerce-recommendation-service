package ru.geocommerce.jobs.retail.batch.processor;

import java.util.Map;
import java.util.Set;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import de.topobyte.osm4j.core.model.iface.EntityContainer;
import de.topobyte.osm4j.core.model.iface.EntityType;
import de.topobyte.osm4j.core.model.iface.OsmNode;
import de.topobyte.osm4j.core.model.iface.OsmTag;
import lombok.RequiredArgsConstructor;
import ru.geocommerce.jobs.retail.batch.entity.RetailPointTmp;
import ru.geocommerce.jobs.retail.batch.isochrone.IsochroneService;

@StepScope
@Component
@RequiredArgsConstructor
public class OsmRetailPointProcessor implements ItemProcessor<EntityContainer, RetailPointTmp> {
 	private final Map<String, String> tagToCategory;
    private final IsochroneService isochroneService;
    private final GeometryFactory geomFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @Override
    public RetailPointTmp process(EntityContainer ec) {
        if (ec.getType() != EntityType.Node) return null;

        OsmNode node = (OsmNode) ec.getEntity();
        String name = null;

        for (int i = 0; i < node.getNumberOfTags(); ++i) {
            OsmTag tag = node.getTag(i);

            if ("name".equals(tag.getKey())) {
                name = tag.getValue();
                continue;
            }

            String osmTagKey = tag.getKey() + "=" + tag.getValue();
            String category = tagToCategory.get(osmTagKey);

            if (category == null) continue;

            RetailPointTmp rp = new RetailPointTmp();
            rp.setId(node.getId());
            rp.setName(name);
            rp.setCategory(category);
            rp.setLocation(
                geomFactory.createPoint(
                    new Coordinate(node.getLongitude(), node.getLatitude())
                )
            );
            rp.setIsochrone(
                isochroneService.calcIsochronePolygon(
                    node.getLatitude(), node.getLongitude()
                )
            );

            return rp;
        }

        return null;
    }

}
