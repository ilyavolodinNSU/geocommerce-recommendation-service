package ru.geocommerce.entity;

import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@MappedSuperclass
public abstract class RetailPointEntity {
    @Id
    private Long id;

    @Column(name="name")
    private String name;

    @Column(name="category", nullable=false)
    private String category;

    @Column(name="location")
    private Point location;

    @Column(name="building")
    private Polygon building;

    @Column(name="isochrone")
    private Polygon isochrone;
}
