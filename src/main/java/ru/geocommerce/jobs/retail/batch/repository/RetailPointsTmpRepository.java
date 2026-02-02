package ru.geocommerce.jobs.retail.batch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ru.geocommerce.jobs.retail.batch.entity.RetailPointTmp;


@Repository
public interface RetailPointsTmpRepository extends JpaRepository<RetailPointTmp, Long> {
    @Query(
        value = """
            UPDATE retail_points_tmp rp
            SET building = b.geom
            FROM buildings b
            WHERE b.geom && rp.location;
        """,
        nativeQuery = true
    )
    @Modifying
    public void updateBuildings();
}
