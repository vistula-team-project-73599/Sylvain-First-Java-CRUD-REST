package com.example.crud_with_vaadin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contributed by student 73599 through a Pull Request.
 *
 * GET /api/customers/statistics -> {"totalCustomers": 5, "contributorStudentId": "73599"}
 *
 * totalCustomers is counted from the database on every request (SELECT COUNT(*) FROM customer),
 * so it is never hardcoded. Spring chooses this method over GET /api/customers/{id}
 * because a fixed path segment ("statistics") is more specific than a {variable}.
 */
@RestController
public class CustomerStatisticsController {

    private static final String CONTRIBUTOR_STUDENT_ID = "73599";

    private final CustomerRepository repository;

    public CustomerStatisticsController(CustomerRepository repository) {
        this.repository = repository;
    }

    public record CustomerStatistics(long totalCustomers, String contributorStudentId) {
    }

    @GetMapping("/api/customers/statistics")
    public CustomerStatistics statistics() {
        return new CustomerStatistics(repository.count(), CONTRIBUTOR_STUDENT_ID);
    }
}
