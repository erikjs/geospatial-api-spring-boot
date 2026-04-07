package com.sccon.geospatialtest.repository;

import com.sccon.geospatialtest.entity.Person;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PersonRepository {

    private final Map<Long, Person> database = new ConcurrentHashMap<>();

    public List<Person> findAll() {
        return new ArrayList<>(database.values());
    }

    public Optional<Person> findById(Long id) {
        return Optional.ofNullable(database.get(id));
    }

    public boolean existsById(Long id) {
        return database.containsKey(id);
    }

    public Person save(Person person) {
        database.put(person.getId(), person);
        return person;
    }

    public void saveAll(final Collection<Person> people) {
        people.forEach(this::save);
    }

    public void deleteById(final Long id) {
        database.remove(id);
    }
}
