package ru.geocommerce.jobs.retail.batch.processor;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import de.topobyte.osm4j.core.model.iface.EntityContainer;
import de.topobyte.osm4j.core.model.iface.EntityType;
import de.topobyte.osm4j.core.model.iface.OsmEntity;
import de.topobyte.osm4j.core.model.iface.OsmNode;
import de.topobyte.osm4j.core.model.iface.OsmWay;
import de.topobyte.osm4j.core.model.util.OsmModelUtil;
import lombok.RequiredArgsConstructor;
import ru.geocommerce.jobs.retail.batch.entity.Node;

@RequiredArgsConstructor
@Component
@StepScope
public class OsmNodeProcessor implements ItemProcessor<EntityContainer, Node> {
    private final GeometryFactory geomFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @Override
    public Node process(EntityContainer ec) {
        if (ec.getType() != EntityType.Node) return null;
        OsmNode node = (OsmNode)ec.getEntity();

		Node nodeEntity = new Node();
		nodeEntity.setId(node.getId());
		nodeEntity.setGeom(
			geomFactory.createPoint(
				new Coordinate(
					node.getLongitude(), 
					node.getLatitude()
				)
			)
		);

        return nodeEntity;
    }
}
