package ru.geocommerce.jobs.retail.batch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ru.geocommerce.jobs.retail.batch.entity.Building;

@Repository
public interface BuildingsRepository extends JpaRepository<Building, Long> {
}
