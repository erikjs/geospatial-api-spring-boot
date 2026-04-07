package com.sccon.geospatialtest.controller;

import com.sccon.geospatialtest.dto.request.PersonCreateRequestDTO;
import com.sccon.geospatialtest.dto.request.PersonPatchDTO;
import com.sccon.geospatialtest.dto.request.PersonUpdateRequestDTO;
import com.sccon.geospatialtest.dto.response.PersonAgeResponseDTO;
import com.sccon.geospatialtest.dto.response.PersonResponseDTO;
import com.sccon.geospatialtest.dto.response.PersonSalaryResponseDTO;
import com.sccon.geospatialtest.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Log4j2
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/person")
public class PersonController {

    private final PersonService personService;

    @GetMapping
    public ResponseEntity<List<PersonResponseDTO>> getAllPeople() {
        log.info("Received request to fetch all people");
        final List<PersonResponseDTO> people = personService.getPeople();
        log.info("Returning {} people", people.size());
        return ResponseEntity.ok(people);
    }

    @PostMapping
    public ResponseEntity<PersonResponseDTO> create(@RequestBody @Valid PersonCreateRequestDTO personCreateRequestDTO) {
        log.info("Received request to create: {}", personCreateRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(personService.create(personCreateRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Received request to delete: {}", id);
        final boolean removed = personService.deleteById(id);
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponseDTO> update(
            @PathVariable final Long id,
            @Valid @RequestBody final PersonUpdateRequestDTO personUpdateRequestDTO) {
        log.info("Received request to update: {}", personUpdateRequestDTO);
        return ResponseEntity.ok(personService.update(id, personUpdateRequestDTO));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PersonResponseDTO> patch(
            @PathVariable final Long id,
            @RequestBody final PersonPatchDTO personPatchDTO) {
        log.info("Received request to patch: {}", personPatchDTO);
        return ResponseEntity.ok(personService.patch(id, personPatchDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonResponseDTO> findById(@PathVariable final Long id) {
        log.info("Received request to get person: {}", id);
        return ResponseEntity.ok(personService.findById(id));
    }

    @GetMapping("/{id}/age")
    public ResponseEntity<PersonAgeResponseDTO> calculateAge(
            @PathVariable final Long id,
            @RequestParam(name = "output", defaultValue = "years") final String outputType) {
        log.info("Received request to calculate age: {}", id);
        return ResponseEntity.ok(personService.calculateAge(id, outputType));
    }

    @GetMapping("/{id}/salary")
    public ResponseEntity<PersonSalaryResponseDTO> calculateSalary(
            @PathVariable final Long id,
            @RequestParam(name = "output", defaultValue = "full") final String outputType) {
        log.info("Received request to calculate salary: {}", id);
        return ResponseEntity.ok(personService.calculateSalary(id, outputType));
    }
}
