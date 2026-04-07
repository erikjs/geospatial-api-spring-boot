package com.sccon.geospatialtest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sccon.geospatialtest.dto.request.PersonPatchDTO;
import com.sccon.geospatialtest.dto.request.PersonCreateRequestDTO;
import com.sccon.geospatialtest.dto.response.PersonAgeResponseDTO;
import com.sccon.geospatialtest.dto.response.PersonResponseDTO;
import com.sccon.geospatialtest.dto.response.PersonSalaryResponseDTO;
import com.sccon.geospatialtest.enums.AgeOutputType;
import com.sccon.geospatialtest.enums.SalaryOutputType;
import com.sccon.geospatialtest.service.PersonService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonController.class)
public class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private PersonService personService;

    @Test
    void shouldReturnAllPeople() throws Exception {
        Mockito.when(personService.getPeople()).thenReturn(List.of(mockPerson()));

        mockMvc.perform(get("/api/v1/person"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("José da Silva"));
    }

    @Test
    void shouldCreatePerson() throws Exception {
        PersonCreateRequestDTO request = PersonCreateRequestDTO.builder()
                .name("José da Silva")
                .birthDate(LocalDate.of(2000, 4, 6))
                .admissionDate(LocalDate.of(2020, 5, 10))
                .build();

        Mockito.when(personService.create(any())).thenReturn(mockPerson());

        mockMvc.perform(post("/api/v1/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldDeleteSuccessfully() throws Exception {
        Mockito.when(personService.deleteById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/person/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingNotFound() throws Exception {
        Mockito.when(personService.deleteById(1L)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/person/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateSuccessfully() throws Exception {
        PersonCreateRequestDTO request = PersonCreateRequestDTO.builder()
                .name("José Atualizado")
                .birthDate(LocalDate.of(2000, 4, 6))
                .admissionDate(LocalDate.of(2020, 5, 10))
                .build();

        PersonResponseDTO updated = mockPerson();
        updated.setName("José Atualizado");

        Mockito.when(personService.update(eq(1L), any())).thenReturn(updated);

        mockMvc.perform(put("/api/v1/person/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("José Atualizado"));
    }

    @Test
    void shouldPatchSuccessfully() throws Exception {
        PersonPatchDTO patch = new PersonPatchDTO();
        patch.setName("José P.");

        PersonResponseDTO patched = mockPerson();
        patched.setName("José P.");

        Mockito.when(personService.patch(eq(1L), any())).thenReturn(patched);

        mockMvc.perform(patch("/api/v1/person/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("José P."));
    }

    @Test
    void shouldReturnPersonById() throws Exception {
        Mockito.when(personService.findById(1L)).thenReturn(mockPerson());

        mockMvc.perform(get("/api/v1/person/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("José da Silva"));
    }

    @Test
    void shouldReturnAgeYears() throws Exception {

        final PersonAgeResponseDTO expected = new PersonAgeResponseDTO(
                1L, "José da Silva", 22, AgeOutputType.YEARS);

        Mockito.when(personService.calculateAge(1L, "years")).thenReturn(expected);

        mockMvc.perform(get("/api/v1/person/1/age?output=years"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(22))
                .andExpect(jsonPath("$.unit").value("YEARS"));
    }

    @Test
    void shouldReturn400AgeInvalidFormat() throws Exception {
        Mockito.when(personService.calculateAge(anyLong(), eq("xxxx")))
                .thenThrow(new IllegalArgumentException("Invalid output format"));

        mockMvc.perform(get("/api/v1/person/1/age?output=xxxx"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnSalaryFull() throws Exception {

        PersonSalaryResponseDTO response = PersonSalaryResponseDTO.builder()
                .personId(1L)
                .personName("José da Silva")
                .admissionDate(LocalDate.of(2020, 5, 10))
                .salary(new BigDecimal("3259.36"))
                .outputType(SalaryOutputType.FULL)
                .build();

        Mockito.when(personService.calculateSalary(1L, "full")).thenReturn(response);

        mockMvc.perform(get("/api/v1/person/1/salary?output=full"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salary").value(3259.36))
                .andExpect(jsonPath("$.outputType").value("FULL"));
    }

    @Test
    void shouldReturn400SalaryInvalidFormat() throws Exception {
        Mockito.when(personService.calculateSalary(anyLong(), eq("xx")))
                .thenThrow(new IllegalArgumentException("Invalid output format"));

        mockMvc.perform(get("/api/v1/person/1/salary?output=xx"))
                .andExpect(status().isBadRequest());
    }

    private PersonResponseDTO mockPerson() {
        return PersonResponseDTO.builder()
                .id(1L)
                .name("José da Silva")
                .birthDate(LocalDate.of(2000, 4, 6))
                .admissionDate(LocalDate.of(2020, 5, 10))
                .build();
    }
}
