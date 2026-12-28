package com.example.gym.controller;

import com.example.gym.entity.Trainee;
import com.example.gym.entity.Trainer;
import com.example.gym.entity.Training;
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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrainerController.class)
class TrainerControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GymFacade facade;

    private final TrainingType yoga = TestData.type(2L, "yoga");
    private final Trainee anna = TestData.trainee("Anna.Lee", "Anna", "Lee");

    private Trainer mike() {
        Trainer trainer = TestData.trainer("Mike.Brown", "Mike", "Brown", yoga);
        trainer.getTrainees().add(anna);
        return trainer;
    }

    @Test
    void registerReturnsCreatedWithCredentials() throws Exception {
        Trainer trainer = TestData.trainer("Mike.Brown", "Mike", "Brown", yoga);
        trainer.getUser().setPassword("abcde12345");
        when(facade.registerTrainer("Mike", "Brown", "yoga")).thenReturn(trainer);

        mockMvc.perform(post("/api/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Mike\",\"lastName\":\"Brown\",\"specialization\":\"yoga\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Mike.Brown"))
                .andExpect(jsonPath("$.password").value("abcde12345"));
    }

    @Test
    void registerRequiresSpecialization() throws Exception {
        mockMvc.perform(post("/api/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Mike\",\"lastName\":\"Brown\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("specialization")));

        verifyNoInteractions(facade);
    }

    @Test
    void registerRejectsUnknownSpecialization() throws Exception {
        when(facade.registerTrainer("Mike", "Brown", "boxing"))
                .thenThrow(new IllegalArgumentException("Unknown specialization: boxing"));

        mockMvc.perform(post("/api/trainers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Mike\",\"lastName\":\"Brown\",\"specialization\":\"boxing\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unknown specialization: boxing"));
    }

    @Test
    void getProfileReturnsTrainerWithTrainees() throws Exception {
        when(facade.getTrainerProfile("Mike.Brown", "secret")).thenReturn(mike());

        mockMvc.perform(get("/api/trainers/Mike.Brown").header("Password", "secret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Mike"))
                .andExpect(jsonPath("$.specialization.name").value("yoga"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.trainees", hasSize(1)))
                .andExpect(jsonPath("$.trainees[0].username").value("Anna.Lee"))
                .andExpect(jsonPath("$.trainees[0].lastName").value("Lee"));
    }

    @Test
    void getProfileRequiresThePasswordHeader() throws Exception {
        mockMvc.perform(get("/api/trainers/Mike.Brown"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(facade);
    }

    @Test
    void getProfileReturnsNotFoundForUnknownTrainer() throws Exception {
        when(facade.getTrainerProfile("Ghost", "secret"))
                .thenThrow(new NoSuchElementException("Trainer not found: Ghost"));

        mockMvc.perform(get("/api/trainers/Ghost").header("Password", "secret"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateReturnsTheUpdatedProfile() throws Exception {
        when(facade.updateTrainer("Mike.Brown", "secret", "Mike", "Brown", true)).thenReturn(mike());

        mockMvc.perform(put("/api/trainers/Mike.Brown").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Mike\",\"lastName\":\"Brown\",\"isActive\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Mike.Brown"))
                .andExpect(jsonPath("$.specialization.name").value("yoga"));
    }

    @Test
    void updateRequiresAllFields() throws Exception {
        mockMvc.perform(put("/api/trainers/Mike.Brown").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Mike\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("lastName")))
                .andExpect(jsonPath("$.message").value(containsString("isActive")));

        verifyNoInteractions(facade);
    }

    @Test
    void getTrainingsPassesFiltersToTheFacade() throws Exception {
        Training training = TestData.training(anna, mike(), "Morning Yoga", LocalDate.of(2026, 12, 5));
        when(facade.getTrainerTrainings("Mike.Brown", "secret", LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31), "Anna")).thenReturn(List.of(training));

        mockMvc.perform(get("/api/trainers/Mike.Brown/trainings").header("Password", "secret")
                        .param("periodFrom", "2026-12-01").param("periodTo", "2026-12-31")
                        .param("traineeName", "Anna"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Morning Yoga"))
                .andExpect(jsonPath("$[0].trainingType").value("yoga"))
                .andExpect(jsonPath("$[0].traineeName").value("Anna Lee"));
    }

    @Test
    void getTrainingsWorksWithoutFilters() throws Exception {
        when(facade.getTrainerTrainings("Mike.Brown", "secret", null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/trainers/Mike.Brown/trainings").header("Password", "secret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void changeActiveStatusReturnsOk() throws Exception {
        mockMvc.perform(patch("/api/trainers/Mike.Brown/active").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isOk());

        verify(facade).changeActiveStatus("Mike.Brown", "secret", false);
    }

    @Test
    void changeActiveStatusReturnsConflictWhenNothingChanges() throws Exception {
        doThrow(new IllegalStateException("User is already active"))
                .when(facade).changeActiveStatus("Mike.Brown", "secret", true);

        mockMvc.perform(patch("/api/trainers/Mike.Brown/active").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":true}"))
                .andExpect(status().isConflict());
    }
}
