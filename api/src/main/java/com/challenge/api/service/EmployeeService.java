package com.challenge.api.service;

import com.challenge.api.dto.CreateEmployeeRequest;
import com.challenge.api.model.DefaultEmployee;
import com.challenge.api.model.Employee;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Service layer for employee creation and retrieval using an in-memory data store
@Service
public class EmployeeService {

    private final Clock clock;
    private final Map<UUID, DefaultEmployee> employees = new ConcurrentHashMap<>();

    public EmployeeService() {
        this(Clock.systemUTC());
    }

    EmployeeService(Clock clock) {
        this.clock = clock;
        seedEmployees();
    }

    public List<Employee> getAllEmployees() {
        return employees.values().stream()
                .sorted(Comparator.comparing(DefaultEmployee::getLastName).thenComparing(DefaultEmployee::getFirstName))
                .map(employee -> (Employee) employee)
                .toList();
    }

    public Employee getEmployeeByUuid(UUID uuid) {
        Employee employee = employees.get(uuid);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }

        return employee;
    }

    public Employee createEmployee(CreateEmployeeRequest request) {
        validate(request);

        UUID uuid = UUID.randomUUID();
        DefaultEmployee employee = new DefaultEmployee(
                uuid,
                request.firstName().trim(),
                request.lastName().trim(),
                request.salary(),
                request.age(),
                request.jobTitle().trim(),
                request.email().trim(),
                Instant.now(clock));
        employees.put(uuid, employee);

        return employee;
    }

    private void validate(CreateEmployeeRequest request) {
        if (request == null) {
            throw badRequest("Request body is required");
        }
        if (isBlank(request.firstName())) {
            throw badRequest("firstName is required");
        }
        if (isBlank(request.lastName())) {
            throw badRequest("lastName is required");
        }
        if (request.salary() == null || request.salary() <= 0) {
            throw badRequest("salary must be greater than zero");
        }
        if (request.age() == null || request.age() < 16) {
            throw badRequest("age must be at least 16");
        }
        if (isBlank(request.jobTitle())) {
            throw badRequest("jobTitle is required");
        }
        if (isBlank(request.email()) || !request.email().contains("@")) {
            throw badRequest("email must be valid");
        }
    }

    private ResponseStatusException badRequest(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // Seeds the in-memory data store with two employees for testing purposes
    private void seedEmployees() {
        addSeedEmployee(
                UUID.fromString("78e8c0f4-ea7c-496f-ae5d-e5a2f78694fd"),
                "Ayush",
                "Lenka",
                80000,
                21,
                "Junior Software Engineer",
                "ayush.lenka@example.com");
        addSeedEmployee(
                UUID.fromString("6b4f0763-94d5-4305-98e8-9fcbcb8ef6d0"),
                "Emerson",
                "Lo",
                250000,
                31,
                "Staff Product Designer",
                "emerson.lo@example.com");
    }

    private void addSeedEmployee(
            UUID uuid, String firstName, String lastName, Integer salary, Integer age, String jobTitle, String email) {
        employees.put(
                uuid,
                new DefaultEmployee(
                        uuid,
                        firstName,
                        lastName,
                        salary,
                        age,
                        jobTitle,
                        email,
                        Instant.parse("2024-01-01T00:00:00Z")));
    }
}
