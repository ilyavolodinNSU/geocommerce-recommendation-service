package ru.geocommerce.service;

import lombok.RequiredArgsConstructor;

import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.geocommerce.api.dto.RetailPointDto;
import ru.geocommerce.api.mapper.RetailPointsMapper;
import ru.geocommerce.entity.RetailPoint;
import ru.geocommerce.repository.RetailPointsRepository;

import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class RetailPointsService {
    private final RetailPointsRepository retailPointsRepository;
    private final RetailPointsMapper mapper;

    @Transactional
    public List<RetailPointDto> findRetailPointsInBoundaryBoxByCategory(double minLon, double minLat, double maxLon, double maxLat, String category) {
        List<RetailPoint> entities = this.retailPointsRepository.findAllInBoxByCategory(minLon, minLat, maxLon, maxLat, category);
        List<RetailPointDto> dtos = new ArrayList<>(entities.size());

        for (RetailPoint rp : entities) dtos.add(mapper.toDto(rp));

        return dtos;
    }
}
