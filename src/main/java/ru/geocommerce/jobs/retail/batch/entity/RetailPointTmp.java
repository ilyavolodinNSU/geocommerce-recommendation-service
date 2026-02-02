package ru.geocommerce.jobs.retail.batch.entity;

import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.geocommerce.entity.RetailPointEntity;

@Entity
@Table(name="retail_points_tmp")
public class RetailPointTmp extends RetailPointEntity {}
