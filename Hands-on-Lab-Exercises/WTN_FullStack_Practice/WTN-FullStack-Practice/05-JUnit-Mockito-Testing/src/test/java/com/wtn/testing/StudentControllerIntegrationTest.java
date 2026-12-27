package com.wtn.testing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wtn.testing.entity.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testFullCrudFlowWithMockMvc() throws Exception {
        Student student = new Student(null, "Sneha Reddy", "IT", "sneha@wtn.edu", 89.0);

        MvcResult createResult = mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Sneha Reddy"))
                .andReturn();

        Student created = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), Student.class);

        mockMvc.perform(get("/students/{id}", created.getStudentId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sneha@wtn.edu"));

        mockMvc.perform(delete("/students/{id}", created.getStudentId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(get("/students/{id}", created.getStudentId()))
                .andExpect(status().isNotFound());
    }
}
