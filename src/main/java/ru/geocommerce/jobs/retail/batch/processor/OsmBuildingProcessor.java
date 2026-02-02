package ru.geocommerce.jobs.retail.batch.processor;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import de.topobyte.osm4j.core.model.iface.EntityContainer;
import de.topobyte.osm4j.core.model.iface.EntityType;
import de.topobyte.osm4j.core.model.iface.OsmWay;
import de.topobyte.osm4j.core.model.util.OsmModelUtil;
import lombok.RequiredArgsConstructor;
import ru.geocommerce.jobs.retail.batch.entity.Building;
import ru.geocommerce.jobs.retail.batch.repository.NodesRepository;

@StepScope
@Component
@RequiredArgsConstructor
public class OsmBuildingProcessor implements ItemProcessor<EntityContainer, Building> {
	private final NodesRepository nodesRepository;

    @Override
    public Building process(EntityContainer ec) {
        if (ec.getType() != EntityType.Way) return null;
        OsmWay way = (OsmWay)ec.getEntity();
		if (!OsmModelUtil.getTagsAsMap(way).containsKey("building") || way.getNumberOfNodes()<4) return null;

		Building building = new Building();
		building.setId(way.getId());
		building.setGeom(
			nodesRepository.buildPolygonByNodes(
				OsmModelUtil.nodesAsList(way).toArray()
			)
		);

		return building;
    }
}
