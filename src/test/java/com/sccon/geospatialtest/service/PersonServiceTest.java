package com.sccon.geospatialtest.service;

import com.sccon.geospatialtest.config.SalaryProperties;
import com.sccon.geospatialtest.dto.request.PersonCreateRequestDTO;
import com.sccon.geospatialtest.dto.request.PersonPatchDTO;
import com.sccon.geospatialtest.dto.request.PersonUpdateRequestDTO;
import com.sccon.geospatialtest.dto.response.PersonAgeResponseDTO;
import com.sccon.geospatialtest.dto.response.PersonResponseDTO;
import com.sccon.geospatialtest.dto.response.PersonSalaryResponseDTO;
import com.sccon.geospatialtest.entity.Person;
import com.sccon.geospatialtest.enums.AgeOutputType;
import com.sccon.geospatialtest.enums.SalaryOutputType;
import com.sccon.geospatialtest.mapper.PersonMapper;
import com.sccon.geospatialtest.repository.PersonRepository;
import com.sccon.geospatialtest.service.calculator.SalaryCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PersonMapper personMapper;

    @Mock
    private SalaryCalculator salaryCalculator;

    @Mock
    private SalaryProperties salaryProperties;

    @InjectMocks
    private PersonService personService;
    
    private LocalDate now = LocalDate.of(2026, 1, 10);

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnEmptyListWhenNoPeople() {
        when(personRepository.findAll()).thenReturn(List.of());

        final List<PersonResponseDTO> result = personService.getPeople();

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnSortedPeople() {
        final Person pessoaA = new Person(1L, "Maria", now, now);
        final Person pessoaB = new Person(2L, "Ana", now, now);

        when(personRepository.findAll()).thenReturn(List.of(pessoaA, pessoaB));
        when(personMapper.toResponseDTO(pessoaA)).thenReturn(new PersonResponseDTO());
        when(personMapper.toResponseDTO(pessoaB)).thenReturn(new PersonResponseDTO());

        final List<PersonResponseDTO> result = personService.getPeople();

        assertEquals(2, result.size());
        verify(personMapper, times(2)).toResponseDTO(any(Person.class));
    }

    @Test
    void shouldCreatePersonWithGeneratedId() {
        final PersonCreateRequestDTO request = new PersonCreateRequestDTO();
        request.setId(null);

        final Person entity = new Person();
        when(personRepository.findAll()).thenReturn(List.of());
        when(personMapper.toEntity(request)).thenReturn(entity);
        when(personMapper.toResponseDTO(entity)).thenReturn(new PersonResponseDTO());

        personService.create(request);

        verify(personRepository).save(entity);
        assertEquals(1L, entity.getId());
    }

    @Test
    void shouldThrowConflictWhenIdAlreadyExists() {
        final PersonCreateRequestDTO request = new PersonCreateRequestDTO();
        request.setId(10L);

        when(personRepository.existsById(10L)).thenReturn(true);

        final ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> personService.create(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertTrue(ex.getReason().contains("already exists"));
    }

    @Test
    void shouldThrowWhenDeleteIdIsNull() {
        final IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> personService.deleteById(null));

        assertTrue(ex.getMessage().contains("must not be null"));
    }

    @Test
    void shouldReturnFalseWhenPersonNotFoundToDelete() {
        when(personRepository.existsById(1L)).thenReturn(false);

        assertFalse(personService.deleteById(1L));
    }

    @Test
    void shouldDeletePersonSuccessfully() {
        when(personRepository.existsById(1L)).thenReturn(true);

        assertTrue(personService.deleteById(1L));
        verify(personRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenUpdateIdIsNull() {
        final PersonUpdateRequestDTO req = new PersonUpdateRequestDTO();

        final IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> personService.update(null, req));

        assertTrue(ex.getMessage().contains("must not be null"));
    }

    @Test
    void shouldUpdatePerson() {
        final Person existing = new Person(1L, "Old", now, now);
        final PersonUpdateRequestDTO req = new PersonUpdateRequestDTO();
        req.setName("New");
        req.setBirthDate(LocalDate.of(2000, 1, 1));
        req.setAdmissionDate(LocalDate.of(2020, 1, 1));

        when(personRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(personMapper.toResponseDTO(existing)).thenReturn(new PersonResponseDTO());

        personService.update(1L, req);

        assertEquals("New", existing.getName());
        verify(personRepository).save(existing);
    }

    @Test
    void shouldPatchPerson() {
        final Person existing = new Person(1L, "Old", now, now);
        final PersonPatchDTO patch = new PersonPatchDTO();
        patch.setName("Patched");

        when(personRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(personMapper.toResponseDTO(existing)).thenReturn(new PersonResponseDTO());

        personService.patch(1L, patch);

        assertEquals("Patched", existing.getName());
        verify(personRepository).save(existing);
    }

    @Test
    void shouldThrowWhenFindByIdNull() {
        final ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> personService.findById(null));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void shouldReturnPersonById() {
        final Person pessoa = new Person(1L, "Maria", now, now);

        when(personRepository.findById(1L)).thenReturn(Optional.of(pessoa));
        when(personMapper.toResponseDTO(pessoa)).thenReturn(new PersonResponseDTO());

        assertNotNull(personService.findById(1L));
    }

    @Test
    void shouldCalculateAgeInYears() {
        final Person pessoa = new Person(1L, "Maria",
                LocalDate.of(2005, 1, 20), now);

        when(personRepository.findById(pessoa.getId())).thenReturn(Optional.of(pessoa));

        final PersonAgeResponseDTO result = personService.calculateAge(pessoa.getId(), "years");

        final int expected = (int) ChronoUnit.YEARS.between(pessoa.getBirthDate(), LocalDate.now());

        assertEquals(expected, result.getAge());
        assertEquals(AgeOutputType.YEARS, result.getUnit());
    }

    @Test
    void shouldCalculateAgeInMonths() {
        final Person pessoa = new Person(1L, "Maria",
                LocalDate.of(2005, 1, 20), now);

        when(personRepository.findById(pessoa.getId())).thenReturn(Optional.of(pessoa));

        final PersonAgeResponseDTO result = personService.calculateAge(pessoa.getId(), "months");

        final int expected = (int) ChronoUnit.MONTHS.between(pessoa.getBirthDate(), LocalDate.now());

        assertEquals(expected, result.getAge());
        assertEquals(AgeOutputType.MONTHS, result.getUnit());
    }

    @Test
    void shouldCalculateAgeInDays() {
        final Person pessoa = new Person(1L, "Maria",
                LocalDate.of(2005, 1, 20), now);

        when(personRepository.findById(pessoa.getId())).thenReturn(Optional.of(pessoa));

        final PersonAgeResponseDTO result = personService.calculateAge(pessoa.getId(), "days");

        final int expected = (int) ChronoUnit.DAYS.between(pessoa.getBirthDate(), LocalDate.now());

        assertEquals(expected, result.getAge());
        assertEquals(AgeOutputType.DAYS, result.getUnit());
    }

    @Test
    void shouldThrowInvalidOutputFormatForAge() {
        final Person pessoa = new Person(1L, "Maria", now, now);
        when(personRepository.findById(1L)).thenReturn(Optional.of(pessoa));

        final ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> personService.calculateAge(pessoa.getId(), "INVALID"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void shouldCalculateSalaryAsFull() {
        final Person pessoa = new Person(1L, "Maria",
                now, LocalDate.of(2020, 1, 1));

        when(personRepository.findById(pessoa.getId())).thenReturn(Optional.of(pessoa));
        when(salaryCalculator.calculate(any())).thenReturn(new BigDecimal("3000"));
        when(salaryProperties.getMinimumWage()).thenReturn(new BigDecimal("1500"));

        final PersonSalaryResponseDTO result = personService.calculateSalary(pessoa.getId(), "full");

        assertEquals(SalaryOutputType.FULL, result.getOutputType());
    }

    @Test
    void shouldCalculateSalaryAsMin() {
        final Person pessoa = new Person(1L, "Maria",
                now, LocalDate.of(2020, 1, 1));

        when(personRepository.findById(1L)).thenReturn(Optional.of(pessoa));
        when(salaryCalculator.calculate(any())).thenReturn(new BigDecimal("3000"));
        when(salaryProperties.getMinimumWage()).thenReturn(new BigDecimal("1500"));

        final PersonSalaryResponseDTO result = personService.calculateSalary(1L, "min");

        assertEquals(SalaryOutputType.MIN, result.getOutputType());
    }

    @Test
    void shouldThrowInvalidOutputTypeForSalary() {
        final Person pessoa = new Person(1L, "Maria", now, now);

        when(personRepository.findById(1L)).thenReturn(Optional.of(pessoa));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> personService.calculateSalary(1L, "yearsss"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void shouldThrowNotFoundWhenPersonMissing() {
        when(personRepository.findById(99L)).thenReturn(Optional.empty());

        final ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> personService.findById(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void shouldGenerateNextIdWhenPeopleExist() {
        final Person pessoaA = new Person(1L, "A", null, null);
        final Person pessoaB = new Person(5L, "B", null, null);

        when(personRepository.findAll()).thenReturn(List.of(pessoaA, pessoaB));

        final PersonCreateRequestDTO req = new PersonCreateRequestDTO();
        req.setId(null);

        final Person entity = new Person();
        when(personMapper.toEntity(req)).thenReturn(entity);
        when(personMapper.toResponseDTO(entity)).thenReturn(new PersonResponseDTO());

        personService.create(req);

        assertEquals(6L, entity.getId());
    }
}
