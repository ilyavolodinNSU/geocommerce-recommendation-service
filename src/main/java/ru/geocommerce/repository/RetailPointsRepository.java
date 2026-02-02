package ru.geocommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ru.geocommerce.entity.RetailPoint;

@Repository
public interface RetailPointsRepository extends JpaRepository<RetailPoint, Long> {
    @Query(value = """
        SELECT *
        FROM retail_points rp
        WHERE rp.location && ST_MakeEnvelope(:minLon, :minLat, :maxLon, :maxLat, 4326)
            AND rp.category = :category;
        """, nativeQuery = true)
    public List<RetailPoint> findAllInBoxByCategory(
        @Param("minLon") double minLon, 
        @Param("minLat") double minLat, 
        @Param("maxLon") double maxLon, 
        @Param("maxLat") double maxLat, 
        @Param("category") String category
    );
}
