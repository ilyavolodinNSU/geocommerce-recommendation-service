package ru.geocommerce.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import ru.geocommerce.dto.Category;
import ru.geocommerce.dto.CategoryTag;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Configuration
public class CategoryConfig {
    @Bean
    public Map<String, Category> categories(ObjectMapper objectMapper) throws Exception {
        InputStream jsonStream = new ClassPathResource("category_config.json").getInputStream();
        return objectMapper.readValue(jsonStream, new TypeReference<Map<String, Category>>() {});
    }

	@Bean
	@Qualifier("tagToCategory")
	public Map<String, String> tagToCategory(Map<String, Category> categories) {
		Map<String, String> map = new HashMap<>();

		for (Map.Entry<String, Category> entry : categories.entrySet()) {
			String categoryKey = entry.getKey();
			Category category = entry.getValue();

			for (CategoryTag tag : category.tags()) {
				for (String value : tag.values()) {
					String osmKey = tag.key() + "=" + value;
					map.put(osmKey, categoryKey);
				}
			}
		}

		return map;
	}

	@Bean
	@Qualifier("tagToName")
	public Map<String, String> tagToName(Map<String, Category> categories) {
		Map<String, String> map = new HashMap<>();

		for (Map.Entry<String, Category> entry : categories.entrySet())
			map.put(entry.getKey(), entry.getValue().name());

		return map;
	}
}