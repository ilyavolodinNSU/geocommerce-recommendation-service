package ru.geocommerce.api.mapper;

import org.mapstruct.Mapper;

import ru.geocommerce.api.dto.RetailPointDto;
import ru.geocommerce.entity.RetailPointEntity;

@Mapper(componentModel = "spring", uses = GeoJsonMapper.class)
public interface RetailPointsMapper {
    public RetailPointDto toDto(RetailPointEntity entity);
}
