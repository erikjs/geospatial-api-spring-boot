package com.sccon.geospatialtest.service;

import com.sccon.geospatialtest.config.SalaryProperties;
import com.sccon.geospatialtest.constants.ErrorMessages;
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
import com.sccon.geospatialtest.utils.MessageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Log4j2
@RequiredArgsConstructor
@Service
public class PersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;
    private final SalaryCalculator salaryCalculator;
    private final SalaryProperties salaryProperties;

    public List<PersonResponseDTO> getPeople() {
        log.info("Starting to fetch all people");

        final List<Person> people = Optional.ofNullable(personRepository.findAll())
                .orElseGet(List::of);

        if (people.isEmpty()) {
            log.warn("No people found in repository.");
            return List.of();
        }

        log.debug("Found {} people. Sorting alphabetically by name.", people.size());

        final List<PersonResponseDTO> result = people.stream()
                .sorted(Comparator.comparing(Person::getName, String.CASE_INSENSITIVE_ORDER))
                .map(personMapper::toResponseDTO)
                .collect(Collectors.toList());

        log.info("Successfully retrieved and sorted {} people.", result.size());
        return result;
    }

    public PersonResponseDTO create(final PersonCreateRequestDTO personCreateRequestDTO) {
        log.info("Starting to create person");

        Long id = personCreateRequestDTO.getId();

        if (id == null) {
            id = this.generateNextId();
            log.info("No ID provided in request. Generated new ID: {}", id);
        } else if (personRepository.existsById(id)) {
            log.warn("Conflict: Person with id {} already exists", id);
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    MessageUtils.format(ErrorMessages.PERSON_ALREADY_EXISTS, id)
            );
        }

        final Person person = personMapper.toEntity(personCreateRequestDTO);
        person.setId(id);
        personRepository.save(person);

        log.info("Person successfully created with id: {}", person.getId());
        return personMapper.toResponseDTO(person);
    }

    public boolean deleteById(final Long id) {
        if (id == null) {
            log.warn("Attempted to delete a person with null id");
            throw new IllegalArgumentException(
                    MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, "id")
            );
        }

        if (!personRepository.existsById(id)) {
            log.info("Person with ID {} not found for deletion", id);
            return false;
        }

        personRepository.deleteById(id);
        log.info("Person with ID {} successfully deleted", id);
        return true;
    }

    public PersonResponseDTO update(final Long id, final PersonUpdateRequestDTO personUpdateRequestDTO) {
        if (id == null) {
            log.warn("Attempted to update a person with null id");
            throw new IllegalArgumentException(
                    MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, "id")
            );
        }

        final Person person = this.getPerson(id);

        person.setName(personUpdateRequestDTO.getName());
        person.setBirthDate(personUpdateRequestDTO.getBirthDate());
        person.setAdmissionDate(personUpdateRequestDTO.getAdmissionDate());

        personRepository.save(person);
        log.info("Person with ID {} successfully updated", id);

        return personMapper.toResponseDTO(person);
    }

    public PersonResponseDTO patch(final Long id, final PersonPatchDTO personPatchDTO) {
        if (id == null) {
            log.warn("Attempted to patch a person with null id");
            throw new IllegalArgumentException(
                    MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, "id"));
        }

        final Person person = this.getPerson(id);

        if (personPatchDTO.getName() != null) {
            person.setName(personPatchDTO.getName());
        }
        if (personPatchDTO.getBirthDate() != null) {
            person.setBirthDate(personPatchDTO.getBirthDate());
        }
        if (personPatchDTO.getAdmissionDate() != null) {
            person.setAdmissionDate(personPatchDTO.getAdmissionDate());
        }

        personRepository.save(person);
        log.info("Person with ID {} successfully patched", id);

        return personMapper.toResponseDTO(person);
    }

    public PersonResponseDTO findById(final Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, "id"));
        }

        return personMapper.toResponseDTO(this.getPerson(id));
    }

    public PersonAgeResponseDTO  calculateAge(final Long id, final String outputType) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, "id"));
        }

        final Person person = this.getPerson(id);

        final LocalDate birthDate = person.getBirthDate();
        if (birthDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    MessageUtils.format(ErrorMessages.PERSON_FIELD_MISSING, "birthDate"));
        }

        final AgeOutputType ageOutputType = this.getAgeOutputType(outputType);
        final LocalDate today = LocalDate.now();
        final long difference = switch (ageOutputType) {
            case DAYS -> ChronoUnit.DAYS.between(birthDate, today);
            case MONTHS -> ChronoUnit.MONTHS.between(birthDate, today);
            case YEARS -> ChronoUnit.YEARS.between(birthDate, today);
        };

        return PersonAgeResponseDTO.builder()
                .id(person.getId())
                .name(person.getName())
                .age((int) difference)
                .unit(ageOutputType)
                .build();
    }

    public PersonSalaryResponseDTO calculateSalary(final Long id, final String outputType) {
        if (id == null) {
            throw new IllegalArgumentException(MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, "id"));
        }

        final Person person = this.getPerson(id);

        if (person.getAdmissionDate() == null) {
            throw new IllegalStateException(
                    MessageUtils.format(ErrorMessages.PERSON_FIELD_MISSING, "admissionDate"));
        }

        final SalaryOutputType salaryOutputType = this.getSalaryOutputType(outputType);
        final BigDecimal salary = salaryCalculator.calculate(person.getAdmissionDate());
        final BigDecimal minimumWage = salaryProperties.getMinimumWage();

        final BigDecimal result = (salaryOutputType == SalaryOutputType.MIN)
                ? salary.divide(minimumWage, 2, RoundingMode.UP)
                : salary.setScale(2, RoundingMode.UP);

        return PersonSalaryResponseDTO.builder()
                .personId(person.getId())
                .personName(person.getName())
                .admissionDate(person.getAdmissionDate())
                .salary(result)
                .outputType(salaryOutputType)
                .build();
    }

    private Person getPerson(final Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, ErrorMessages.PERSON_NOT_FOUND));
    }

    private Long generateNextId() {
        return personRepository.findAll().stream()
                .map(Person::getId)
                .filter(Objects::nonNull)
                .max(Long::compareTo)
                .orElse(0L) + 1;
    }

    private AgeOutputType getAgeOutputType(final String outputType) {
        try {
            return AgeOutputType.from(outputType);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    MessageUtils.format(ErrorMessages.INVALID_OUTPUT_TYPE, outputType));
        }
    }

    private SalaryOutputType getSalaryOutputType(final String outputType) {
        try {
            return SalaryOutputType.from(outputType);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    MessageUtils.format(ErrorMessages.INVALID_OUTPUT_TYPE, outputType));
        }
    }
}
