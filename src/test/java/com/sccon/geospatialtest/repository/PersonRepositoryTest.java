package com.sccon.geospatialtest.repository;


import com.sccon.geospatialtest.entity.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PersonRepositoryTest {

    private PersonRepository repository;

    private Person person1;
    private Person person2;

    @BeforeEach
    void setup() {
        repository = new PersonRepository();

        person1 = new Person(1L, "Joao", LocalDate.of(1990, 1, 1),
                LocalDate.of(2020, 1, 1));
        person2 = new Person(2L, "Maria", LocalDate.of(1995, 5, 10),
                LocalDate.of(2021, 3, 15));
    }

    @Test
    void shouldReturnEmptyListWhenDatabaseIsEmpty() {
        List<Person> list = repository.findAll();
        assertTrue(list.isEmpty());
    }

    @Test
    void shouldReturnAllSavedPeople() {
        repository.save(person1);
        repository.save(person2);

        List<Person> list = repository.findAll();

        assertEquals(2, list.size());
        assertTrue(list.contains(person1));
        assertTrue(list.contains(person2));
    }

    @Test
    void shouldReturnPersonWhenIdExists() {
        repository.save(person1);

        Optional<Person> result = repository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(person1, result.get());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        Optional<Person> result = repository.findById(99L);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnTrueWhenIdExists() {
        repository.save(person1);
        assertTrue(repository.existsById(1L));
    }

    @Test
    void shouldReturnFalseWhenIdDoesNotExist() {
        assertFalse(repository.existsById(123L));
    }

    @Test
    void shouldSavePersonSuccessfully() {
        Person result = repository.save(person1);

        assertEquals(person1, result);
        assertEquals(person1, repository.findById(1L).orElse(null));
    }

    @Test
    void shouldOverridePersonWhenIdAlreadyExists() {
        Person updated = new Person(1L, "Ana", LocalDate.now(), LocalDate.now());

        repository.save(person1);
        repository.save(updated);

        Person retrieved = repository.findById(1L).orElseThrow();
        assertEquals("Ana", retrieved.getName());
    }

    @Test
    void shouldSaveMultiplePeopleSuccessfully() {
        repository.saveAll(List.of(person1, person2));

        List<Person> list = repository.findAll();

        assertEquals(2, list.size());
        assertTrue(list.contains(person1));
        assertTrue(list.contains(person2));
    }

    @Test
    void shouldDeletePersonById() {
        repository.save(person1);
        repository.deleteById(1L);

        assertFalse(repository.existsById(1L));
    }
}
