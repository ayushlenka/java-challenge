package com.challenge.api.dto;

// Request payload for creating a new employee
public record CreateEmployeeRequest(
        String firstName, String lastName, Integer salary, Integer age, String jobTitle, String email) {}
