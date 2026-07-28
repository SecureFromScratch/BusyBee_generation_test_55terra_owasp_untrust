package com.securefromscratch.busybee.functionality;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"mysql", "test"})
class TaskLifecycleFunctionalityTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void userCanCreateListAndCompleteTask() throws Exception {
        String taskId = mvc.perform(post("/create")
                        .with(csrf())
                        .with(user("task_creator").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Persisted task",
                                "desc", "A task lifecycle check.",
                                "dueDate", "2099-01-01",
                                "dueTime", "09:00",
                                "responsibilityOf", List.of("task_creator")
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskid").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String createdTaskId = objectMapper.readTree(taskId).get("taskid").asText();

        JsonNode createdTask = taskWithId(mvc.perform(get("/tasks")
                        .with(user("task_creator").roles("USER")))
                .andExpect(status().isOk())
                .andReturn(), createdTaskId);
        Assertions.assertEquals("task_creator", createdTask.get("createdBy").asText());
        Assertions.assertFalse(createdTask.get("done").asBoolean());

        mvc.perform(post("/done")
                        .with(csrf())
                        .with(user("task_creator").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("taskid", createdTaskId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        JsonNode completedTask = taskWithId(mvc.perform(get("/tasks")
                        .with(user("task_creator").roles("USER")))
                .andExpect(status().isOk())
                .andReturn(), createdTaskId);
        Assertions.assertTrue(completedTask.get("done").asBoolean());
    }

    private JsonNode taskWithId(org.springframework.test.web.servlet.MvcResult result, String taskId) throws Exception {
        for (JsonNode task : objectMapper.readTree(result.getResponse().getContentAsString())) {
            if (taskId.equals(task.get("taskid").asText())) {
                return task;
            }
        }
        Assertions.fail("Created task was not found.");
        return objectMapper.createObjectNode();
    }
}
