package ru.geocommerce.jobs.rent.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ru.geocommerce.jobs.rent.entity.RentPointTmp;

@Repository
public interface RentPointsTmpRepository extends JpaRepository<RentPointTmp, Long> {
    @Query(
        value = """
            UPDATE rent_points_tmp rent_p
            SET rent_p.recommend = FALSE
            FROM retail_points retail_p
            WHERE retail_p.isochrone && rent_p.geom
                AND retail_p.category = :category
        """,
        nativeQuery = true)
    @Modifying
    public void updateRecommendByCategory(@Param("category") String category);
}
