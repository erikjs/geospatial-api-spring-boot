package com.sccon.geospatialtest.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sccon.geospatialtest.entity.Person;
import com.sccon.geospatialtest.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.ApplicationArguments;
import org.springframework.core.io.ClassPathResource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class DataLoaderTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private DataLoader dataLoader;

    private static final String EXCEPTION_MESSAGE = "Failed to load file";

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldLoadPeopleFromJsonSuccessfully() throws Exception {

        final String json = """
                [
                  { "id": 1, "name": "Maria Silva", "birthDate": "1990-01-10", "admissionDate": "2020-01-01" }
                ]
                """;

        final InputStream inputStream = new ByteArrayInputStream(json.getBytes());

        try (MockedConstruction<ClassPathResource> mocked = mockConstruction(
                ClassPathResource.class,
                (mock, ctx) -> when(mock.getInputStream()).thenReturn(inputStream))) {

            final List<Person> expectedList = List.of(
                    new Person(1L, "Maria Silva", LocalDate.parse("1990-01-10"),
                            LocalDate.parse("2020-01-01")));

            when(objectMapper.readValue(any(InputStream.class), any(TypeReference.class)))
                    .thenReturn(expectedList);

            final List<Person> result = invokeLoadPeople();

            assertEquals(1, result.size());
            assertEquals("Maria Silva", result.get(0).getName());
        }
    }

    @Test
    void shouldLoadPeopleFromJsonWithMoreThenOneElementSuccessfully() throws Exception {

        final String json = """
                [
                  { "id": 1, "name": "Maria Silva", "birthDate": "1990-01-10", "admissionDate": "2020-01-01" },
                  { "id": 2, "name": "Jose dos Santos", "birthDate": "1990-01-11", "admissionDate": "2020-01-02" }
                ]
                """;

        final InputStream inputStream = new ByteArrayInputStream(json.getBytes());

        try (MockedConstruction<ClassPathResource> mocked = mockConstruction(
                ClassPathResource.class,
                (mock, ctx) -> when(mock.getInputStream()).thenReturn(inputStream))) {

            final List<Person> expectedList = List.of(
                    new Person(1L, "Maria Silva", LocalDate.parse("1990-01-10"),
                            LocalDate.parse("2020-01-01")),
                    new Person(1L, "Jose dos Santos", LocalDate.parse("1990-01-11"),
                            LocalDate.parse("2020-01-02")));

            when(objectMapper.readValue(any(InputStream.class), any(TypeReference.class)))
                    .thenReturn(expectedList);

            final List<Person> result = invokeLoadPeople();

            assertEquals(2, result.size());
            assertEquals("Maria Silva", result.get(0).getName());
            assertEquals("Jose dos Santos", result.get(1).getName());
        }
    }

    @Test
    void shouldThrowRuntimeExceptionWhenJsonFailsToLoad() throws Exception {

        final InputStream inputStream = new ByteArrayInputStream("".getBytes());

        try (MockedConstruction<ClassPathResource> mocked = mockConstruction(
                ClassPathResource.class,
                (mock, ctx) -> when(mock.getInputStream()).thenReturn(inputStream))) {

            when(objectMapper.readValue(any(InputStream.class), any(TypeReference.class)))
                    .thenThrow(new RuntimeException("JSON Error"));

            final RuntimeException ex = assertThrows(RuntimeException.class, this::invokeLoadPeople);

            assertEquals(EXCEPTION_MESSAGE, ex.getMessage());
        }
    }

    @Test
    void shouldCallSaveAllOnLoadData() throws Exception {

        final List<Person> fakePeople = List.of(
                new Person(1L, "Test User", LocalDate.of(1990, 1, 1),
                        LocalDate.of(2020, 1, 1)));

        when(objectMapper.readValue(any(InputStream.class), any(TypeReference.class))).thenReturn(fakePeople);

        try (MockedConstruction<ClassPathResource> mocked = mockConstruction(
                ClassPathResource.class,
                (mock, ctx) -> when(mock.getInputStream())
                        .thenReturn(new ByteArrayInputStream("{}".getBytes())) )) {

            final ApplicationArguments args = mock(ApplicationArguments.class);

            dataLoader.loadData(personRepository).run(args);

            verify(personRepository, times(1)).saveAll(fakePeople);
        }
    }

    private List<Person> invokeLoadPeople() {
        try {
            final Method method = DataLoader.class.getDeclaredMethod("loadPeopleFromJson");
            method.setAccessible(true);
            return (List<Person>) method.invoke(dataLoader);
        } catch (InvocationTargetException e) {
            throw new RuntimeException(e.getTargetException().getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
