package ru.geocommerce.jobs.rent.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import ru.geocommerce.entity.RentPointEntity;

@Entity
@Table(name="rent_points_tmp")
public class RentPointTmp extends RentPointEntity {}
