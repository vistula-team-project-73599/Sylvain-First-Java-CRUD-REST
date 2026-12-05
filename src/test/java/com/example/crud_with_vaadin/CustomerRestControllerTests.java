package com.example.crud_with_vaadin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for the REST API using MockMvc (simulated HTTP requests, no real server).
 * @Transactional rolls back database changes after each test, so tests don't affect each other.
 */
@SpringBootTest(properties = "vaadin.launch-browser=false")
@AutoConfigureMockMvc
@Transactional
class CustomerRestControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository repository;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = repository.save(new Customer("Test", "Person", "test.person@example.com"));
    }

    @Test
    void getAllCustomers_returns200AndList() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6)))); // 5 sample customers + testCustomer
    }

    @Test
    void getCustomerById_returns200() throws Exception {
        mockMvc.perform(get("/api/customers/{id}", testCustomer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Test")))
                .andExpect(jsonPath("$.lastName", is("Person")))
                .andExpect(jsonPath("$.email", is("test.person@example.com")));
    }

    @Test
    void getCustomerById_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/customers/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Customer with id 999999 not found")));
    }

    @Test
    void getCustomerById_notANumber_returns400() throws Exception {
        mockMvc.perform(get("/api/customers/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void createCustomer_returns201WithLocation() throws Exception {
        String json = """
                {"firstName": "Anna", "lastName": "Nowak", "email": "anna.nowak@example.com"}
                """;

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/customers/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.firstName", is("Anna")))
                .andExpect(jsonPath("$.email", is("anna.nowak@example.com")));
    }

    @Test
    void createCustomer_invalidData_returns400() throws Exception {
        String json = """
                {"firstName": "", "lastName": "Nowak", "email": "not-an-email"}
                """;

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void createCustomer_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{ not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void updateCustomer_returns200() throws Exception {
        String json = """
                {"firstName": "Updated", "lastName": "Person", "email": "updated@example.com"}
                """;

        mockMvc.perform(put("/api/customers/{id}", testCustomer.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testCustomer.getId()))
                .andExpect(jsonPath("$.firstName", is("Updated")))
                .andExpect(jsonPath("$.email", is("updated@example.com")));
    }

    @Test
    void updateCustomer_unknownId_returns404() throws Exception {
        String json = """
                {"firstName": "Updated", "lastName": "Person", "email": "updated@example.com"}
                """;

        mockMvc.perform(put("/api/customers/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCustomer_returns204_thenGetReturns404() throws Exception {
        mockMvc.perform(delete("/api/customers/{id}", testCustomer.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/{id}", testCustomer.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCustomer_unknownId_returns404() throws Exception {
        mockMvc.perform(delete("/api/customers/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void filterByName_matchesFirstOrLastName_ignoringCase() throws Exception {
        // Sample data contains Jack Bauer and Kim Bauer
        mockMvc.perform(get("/api/customers").param("name", "bauer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].lastName", everyItem(is("Bauer"))));

        // "test" matches the first name of testCustomer
        mockMvc.perform(get("/api/customers").param("name", "TEST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Test")));
    }

    @Test
    void info_returnsStudentIdNameAndVersion() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId", is("74169")))
                .andExpect(jsonPath("$.applicationName", is("First-Java-CRUD-REST")))
                .andExpect(jsonPath("$.version", is("1.0.0")));
    }
}
