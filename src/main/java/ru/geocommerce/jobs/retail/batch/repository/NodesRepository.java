package ru.geocommerce.jobs.retail.batch.repository;

import org.locationtech.jts.geom.Polygon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ru.geocommerce.jobs.retail.batch.entity.Node;

@Repository
public interface NodesRepository extends JpaRepository<Node, Long> {
    @Query(
        value = """
            SELECT ST_MakePolygon(ST_MakeLine(geom ORDER BY ord))
            FROM (
                SELECT n.geom, t.ord
                FROM unnest(:ids) WITH ORDINALITY t(id, ord)
                JOIN nodes n ON n.id = t.id
            ) s;
                """,
        nativeQuery = true
    )
    public Polygon buildPolygonByNodes(@Param("ids") long[] ids);
}
