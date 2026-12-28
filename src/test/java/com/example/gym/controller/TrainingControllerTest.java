package com.example.gym.controller;

import com.example.gym.entity.TrainingType;
import com.example.gym.facade.GymFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrainingController.class)
class TrainingControllerTest {
    private static final String VALID_BODY = "{\"traineeUsername\":\"Anna.Lee\",\"trainerUsername\":\"Mike.Brown\","
            + "\"trainingName\":\"Morning Yoga\",\"trainingDate\":\"2026-12-28\",\"trainingDuration\":60}";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GymFacade facade;

    @Test
    void addTrainingReturnsOk() throws Exception {
        mockMvc.perform(post("/api/trainings").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk());

        verify(facade).addTraining("Anna.Lee", "secret", "Mike.Brown", "Morning Yoga",
                LocalDate.of(2026, 12, 28), 60);
    }

    @Test
    void addTrainingRequiresThePasswordHeader() throws Exception {
        mockMvc.perform(post("/api/trainings").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(facade);
    }

    @Test
    void addTrainingRejectsMissingFields() throws Exception {
        mockMvc.perform(post("/api/trainings").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(facade);
    }

    @Test
    void addTrainingRejectsNonPositiveDuration() throws Exception {
        mockMvc.perform(post("/api/trainings").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("\"trainingDuration\":60", "\"trainingDuration\":0")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(facade);
    }

    @Test
    void addTrainingReturnsNotFoundForUnknownTrainer() throws Exception {
        when(facade.addTraining("Anna.Lee", "secret", "Mike.Brown", "Morning Yoga",
                LocalDate.of(2026, 12, 28), 60))
                .thenThrow(new NoSuchElementException("Trainer not found: Mike.Brown"));

        mockMvc.perform(post("/api/trainings").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trainer not found: Mike.Brown"));
    }

    @Test
    void addTrainingReturnsUnauthorizedForWrongPassword() throws Exception {
        when(facade.addTraining("Anna.Lee", "wrong", "Mike.Brown", "Morning Yoga",
                LocalDate.of(2026, 12, 28), 60))
                .thenThrow(new SecurityException("Invalid username or password"));

        mockMvc.perform(post("/api/trainings").header("Password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getTrainingTypesReturnsIdsAndNamesWithoutLogin() throws Exception {
        TrainingType fitness = TestData.type(1L, "fitness");
        TrainingType yoga = TestData.type(2L, "yoga");
        when(facade.getTrainingTypes()).thenReturn(List.of(fitness, yoga));

        mockMvc.perform(get("/api/training-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("fitness"))
                .andExpect(jsonPath("$[1].name").value("yoga"));
    }
}
