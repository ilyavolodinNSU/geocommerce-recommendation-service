package ru.geocommerce.entity;

import org.locationtech.jts.geom.Point;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@MappedSuperclass
public abstract class RentPointEntity {
    @Id
    private Long id;
    private Point geom;
    private String url;
    private Integer square;
    private Integer price;
    private Boolean recommend;
}
