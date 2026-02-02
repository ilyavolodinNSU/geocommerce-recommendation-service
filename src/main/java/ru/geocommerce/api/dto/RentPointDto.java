package ru.geocommerce.api.dto;

import org.locationtech.jts.geom.Point;

import com.fasterxml.jackson.annotation.JsonRawValue;

import lombok.Value;

@Value
public class RentPointDto {
    private Long id;
    @JsonRawValue
    private String geom;
    private String url;
    private Integer square;
    private Integer price;
    private Boolean recommend;
}
