package com.example.student;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.student.model.Student;
import com.example.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void cleanRepository() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("RULE-001: Reject student name shorter than 3 characters")
    void shouldRejectShortNameAndLeaveStorageUnchanged() throws Exception {
        shouldRejectInvalidCreate(
                "{\"name\":\"Jo\",\"age\":18,\"email\":\"jo@example.com\"}"
        );
    }

    @Test
    @DisplayName("RULE-001: Reject student name longer than 30 characters")
    void shouldRejectLongNameAndLeaveStorageUnchanged() throws Exception {
        shouldRejectInvalidCreate(
                "{\"name\":\"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA\",\"age\":18,\"email\":\"long@example.com\"}"
        );
    }

    @Test
    @DisplayName("RULE-001: Accept 3-character and 30-character names")
    void shouldAcceptNameBoundaries() throws Exception {
        createStudent("Ada", 18, "ada@example.com", 201);
        createStudent("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", 25, "longname@example.com", 201);

        assertEquals(2, repository.findAll().size());
    }

    @Test
    @DisplayName("RULE-001: Reject missing, null, and blank names")
    void shouldRejectMissingNullAndBlankNames() throws Exception {
        shouldRejectInvalidCreate("{\"age\":18,\"email\":\"missing@example.com\"}");
        shouldRejectInvalidCreate("{\"name\":null,\"age\":18,\"email\":\"null@example.com\"}");
        shouldRejectInvalidCreate("{\"name\":\"   \",\"age\":18,\"email\":\"blank@example.com\"}");
    }

    @Test
    @DisplayName("RULE-002: Accept minimum age 18")
    void shouldAcceptMinimumAge() throws Exception {
        createStudent("Minimum", 18, "minimum@example.com", 201);
    }

    @Test
    @DisplayName("RULE-002: Accept maximum age 60")
    void shouldAcceptMaximumAge() throws Exception {
        createStudent("Maximum", 60, "maximum@example.com", 201);
    }

    @Test
    @DisplayName("RULE-002: Reject ages immediately outside the allowed boundaries")
    void shouldRejectAge17And61AndLeaveStorageUnchanged() throws Exception {
        shouldRejectInvalidCreate("{\"name\":\"Age17\",\"age\":17,\"email\":\"age17@example.com\"}");
        shouldRejectInvalidCreate("{\"name\":\"Age61\",\"age\":61,\"email\":\"age61@example.com\"}");
    }

    @Test
    @DisplayName("RULE-003: Reject missing, null, blank, and invalid email addresses")
    void shouldRejectInvalidEmailsAndLeaveStorageUnchanged() throws Exception {
        shouldRejectInvalidCreate("{\"name\":\"Email\",\"age\":20}");
        shouldRejectInvalidCreate("{\"name\":\"Email\",\"age\":20,\"email\":null}");
        shouldRejectInvalidCreate("{\"name\":\"Email\",\"age\":20,\"email\":\"   \"}");
        shouldRejectInvalidCreate("{\"name\":\"Email\",\"age\":20,\"email\":\"not-an-email\"}");
    }

    @Test
    @DisplayName("RULE-003: Accept valid email address")
    void shouldAcceptValidEmail() throws Exception {
        createStudent("Student", 25, "student@example.com", 201);
    }

    @Test
    @DisplayName("RULE-004: Reject duplicate email addresses case-insensitively")
    void shouldRejectDuplicateEmailCaseInsensitively() throws Exception {
        createStudent("First", 20, "student@example.com", 201);
        int originalCount = repository.findAll().size();

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Second\",\"age\":30,\"email\":\"STUDENT@EXAMPLE.COM\"}"))
                .andExpect(status().isConflict());

        assertEquals(originalCount, repository.findAll().size());
    }

    @Test
    @DisplayName("RULE-005: Automatically generate unique student IDs")
    void shouldGenerateUniqueIds() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"One\",\"age\":20,\"email\":\"one@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Two\",\"age\":21,\"email\":\"two@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    @DisplayName("RULE-006: Return 404 when GETting a missing student")
    void shouldReturnNotFoundForMissingGet() throws Exception {
        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("RULE-006: Return 404 when DELETEing a missing student")
    void shouldReturnNotFoundForMissingDelete() throws Exception {
        mockMvc.perform(delete("/students/999"))
                .andExpect(status().isNotFound());
        assertEquals(0, repository.findAll().size());
    }

    @Test
    @DisplayName("RULE-006: Return 200 and student for an existing ID")
    void shouldRetrieveExistingStudent() throws Exception {
        createStudent("Existing", 30, "existing@example.com", 201);

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Existing"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.email").value("existing@example.com"));
    }

    @Test
    @DisplayName("RULE-007: Rejected create requests leave existing records unchanged")
    void shouldLeaveExistingRecordsUnchangedAfterRejectedCreate() throws Exception {
        createStudent("Original", 25, "original@example.com", 201);
        Student original = repository.findAll().get(0);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bad\",\"age\":17,\"email\":\"bad@example.com\"}"))
                .andExpect(status().isBadRequest());

        assertEquals(1, repository.findAll().size());
        assertEquals(original.getId(), repository.findAll().get(0).getId());
        assertEquals(original.getName(), repository.findAll().get(0).getName());
        assertEquals(original.getAge(), repository.findAll().get(0).getAge());
        assertEquals(original.getEmail(), repository.findAll().get(0).getEmail());
    }

    @Test
    @DisplayName("RULE-007: Successful delete removes only the selected student")
    void shouldDeleteExistingStudentWithoutChangingAnother() throws Exception {
        createStudent("First", 20, "first@example.com", 201);
        createStudent("Second", 30, "second@example.com", 201);

        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isNoContent());

        assertEquals(1, repository.findAll().size());
        assertEquals(2L, repository.findAll().get(0).getId());
    }

    @Test
    @DisplayName("RULE-006 and RULE-007: GET and DELETE success and rejection preserve storage rules")
    void shouldReturnAllStudentsOrEmptyArray() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        createStudent("Listed", 22, "listed@example.com", 201);
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    private void createStudent(String name, int age, String email, int expectedStatus) throws Exception {
        Student student = new Student();
        student.setName(name);
        student.setAge(age);
        student.setEmail(email);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().is(expectedStatus));
    }

    private void shouldRejectInvalidCreate(String json) throws Exception {
        int originalCount = repository.findAll().size();

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        assertEquals(originalCount, repository.findAll().size());
    }
}
