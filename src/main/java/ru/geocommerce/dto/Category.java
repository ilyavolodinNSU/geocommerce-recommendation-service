package ru.geocommerce.dto;

import java.util.List;

public record Category(String name, List<CategoryTag> tags) {}
