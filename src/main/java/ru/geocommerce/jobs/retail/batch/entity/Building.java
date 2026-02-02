package ru.geocommerce.jobs.retail.batch.entity;

import org.locationtech.jts.geom.Polygon;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@Table(name="buildings")
public class Building {
    @Id
    private Long id;

    @Column(name="geom")
    private Polygon geom;
}
