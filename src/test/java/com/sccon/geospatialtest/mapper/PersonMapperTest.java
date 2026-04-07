package com.sccon.geospatialtest.mapper;

import com.sccon.geospatialtest.dto.request.PersonCreateRequestDTO;
import com.sccon.geospatialtest.dto.response.PersonResponseDTO;
import com.sccon.geospatialtest.entity.Person;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PersonMapperTest {

    private final PersonMapper mapper = Mappers.getMapper(PersonMapper.class);

    @Test
    void testToResponseDTO() {
        final Person person = Person.builder()
                .id(10L)
                .name("Erik Santos")
                .birthDate(LocalDate.of(1992, 5, 12))
                .admissionDate(LocalDate.of(2020, 1, 1))
                .build();

        final PersonResponseDTO dto = mapper.toResponseDTO(person);

        assertNotNull(dto);
        assertEquals(person.getId(), dto.getId());
        assertEquals(person.getName(), dto.getName());
        assertEquals(person.getBirthDate(), dto.getBirthDate());
        assertEquals(person.getAdmissionDate(), dto.getAdmissionDate());
    }

    @Test
    void testToEntity() {
        final PersonCreateRequestDTO request = PersonCreateRequestDTO.builder()
                .name("Ana Silva")
                .birthDate(LocalDate.of(1999, 3, 15))
                .admissionDate(LocalDate.of(2021, 8, 20))
                .build();

        final Person entity = mapper.toEntity(request);

        assertNotNull(entity);

        assertNull(entity.getId());

        assertEquals(request.getName(), entity.getName());
        assertEquals(request.getBirthDate(), entity.getBirthDate());
        assertEquals(request.getAdmissionDate(), entity.getAdmissionDate());
    }

    @Test
    void testToResponseDTONullInput() {
        assertNull(mapper.toResponseDTO(null));
    }

    @Test
    void testToEntityNullInput() {
        assertNull(mapper.toEntity(null));
    }
}