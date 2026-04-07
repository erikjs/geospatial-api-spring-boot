package com.sccon.geospatialtest.mapper;

import com.sccon.geospatialtest.dto.request.PersonCreateRequestDTO;
import com.sccon.geospatialtest.dto.response.PersonResponseDTO;
import com.sccon.geospatialtest.entity.Person;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PersonMapper {

    PersonResponseDTO toResponseDTO(final Person person);

    Person toEntity(final PersonCreateRequestDTO personCreateRequestDTO);
}