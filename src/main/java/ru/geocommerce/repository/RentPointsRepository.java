package ru.geocommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ru.geocommerce.entity.RentPoint;

@Repository
public interface RentPointsRepository extends JpaRepository<RentPoint, Long> {
    @Query(
        value = """
            UPDATE rent_points rent_p
            SET recommend = FALSE
            FROM retail_points retail_p
            WHERE retail_p.isochrone && rent_p.geom
                AND retail_p.category = :category
        """,
        nativeQuery = true)
    @Modifying
    public void updateRecommendByCategory(@Param("category") String category);

    @Query(value = """
        SELECT *
        FROM rent_points rp
        WHERE rp.geom && ST_MakeEnvelope(:minLon, :minLat, :maxLon, :maxLat, 4326);
        """, nativeQuery = true)
    public List<RentPoint> findAllInBox(
        @Param("minLon") double minLon, 
        @Param("minLat") double minLat, 
        @Param("maxLon") double maxLon, 
        @Param("maxLat") double maxLat
    );
}
