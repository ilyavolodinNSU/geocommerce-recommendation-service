package ru.geocommerce.api.mapper;

import org.mapstruct.Mapper;

import ru.geocommerce.api.dto.RentPointDto;
import ru.geocommerce.entity.RentPointEntity;

@Mapper(componentModel = "spring", uses = GeoJsonMapper.class)
public interface RentPointsMapper {
    public RentPointDto toDto(RentPointEntity entity);
}
