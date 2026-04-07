package com.sccon.geospatialtest.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sccon.geospatialtest.entity.Person;
import com.sccon.geospatialtest.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.util.List;

@Log4j2
@RequiredArgsConstructor
@Configuration
public class DataLoader {

    private final ObjectMapper objectMapper;

    private static final String PEOPLE_FILE_NAME = "people.json";

    @Bean
    public ApplicationRunner loadData(final PersonRepository personRepository) {
        return args -> {
            log.info("Starting initial data load...");
            personRepository.saveAll(this.loadPeopleFromJson());
            log.info("Initial data loaded successfully. Size: {}", personRepository.findAll().size());
        };
    }

    private List<Person> loadPeopleFromJson() {
        try {
            final InputStream inputStream = new ClassPathResource(PEOPLE_FILE_NAME).getInputStream();
            return objectMapper.readValue(inputStream, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Error loading initial data JSON", e);
            throw new RuntimeException("Failed to load file", e);
        }
    }
}
