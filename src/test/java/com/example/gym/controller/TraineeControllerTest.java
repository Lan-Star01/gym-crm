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
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TraineeController.class)
class TraineeControllerTest {
    private static final String UPDATE_BODY = "{\"firstName\":\"Anna\",\"lastName\":\"Lee\","
            + "\"dateOfBirth\":\"1995-05-10\",\"address\":\"Main Street 1\",\"isActive\":true}";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GymFacade facade;

    private final TrainingType yoga = TestData.type(2L, "yoga");
    private final Trainer mike = TestData.trainer("Mike.Brown", "Mike", "Brown", yoga);

    private Trainee anna() {
        Trainee trainee = TestData.trainee("Anna.Lee", "Anna", "Lee");
        trainee.setDateOfBirth(LocalDate.of(1995, 5, 10));
        trainee.setAddress("Main Street 1");
        trainee.getTrainers().add(mike);
        return trainee;
    }

    @Test
    void registerReturnsCreatedWithCredentials() throws Exception {
        Trainee trainee = TestData.trainee("Anna.Lee", "Anna", "Lee");
        trainee.getUser().setPassword("abcde12345");
        when(facade.registerTrainee("Anna", "Lee", LocalDate.of(1995, 5, 10), "Main Street 1"))
                .thenReturn(trainee);

        mockMvc.perform(post("/api/trainees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Anna\",\"lastName\":\"Lee\","
                                + "\"dateOfBirth\":\"1995-05-10\",\"address\":\"Main Street 1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Anna.Lee"))
                .andExpect(jsonPath("$.password").value("abcde12345"));
    }

    @Test
    void registerAcceptsOnlyRequiredFields() throws Exception {
        when(facade.registerTrainee("Anna", "Lee", null, null))
                .thenReturn(TestData.trainee("Anna.Lee", "Anna", "Lee"));

        mockMvc.perform(post("/api/trainees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Anna\",\"lastName\":\"Lee\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void registerRejectsBlankNames() throws Exception {
        mockMvc.perform(post("/api/trainees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("firstName")))
                .andExpect(jsonPath("$.message").value(containsString("lastName")));

        verifyNoInteractions(facade);
    }

    @Test
    void registerRejectsInvalidDate() throws Exception {
        mockMvc.perform(post("/api/trainees").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Anna\",\"lastName\":\"Lee\",\"dateOfBirth\":\"not-a-date\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(facade);
    }

    @Test
    void getProfileReturnsTraineeWithTrainers() throws Exception {
        when(facade.getTraineeProfile("Anna.Lee", "secret")).thenReturn(anna());

        mockMvc.perform(get("/api/trainees/Anna.Lee").header("Password", "secret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Anna"))
                .andExpect(jsonPath("$.lastName").value("Lee"))
                .andExpect(jsonPath("$.dateOfBirth").value("1995-05-10"))
                .andExpect(jsonPath("$.address").value("Main Street 1"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.trainers", hasSize(1)))
                .andExpect(jsonPath("$.trainers[0].username").value("Mike.Brown"))
                .andExpect(jsonPath("$.trainers[0].specialization.name").value("yoga"));
    }

    @Test
    void getProfileRequiresThePasswordHeader() throws Exception {
        mockMvc.perform(get("/api/trainees/Anna.Lee"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("Password")));

        verifyNoInteractions(facade);
    }

    @Test
    void getProfileReturnsUnauthorizedForWrongPassword() throws Exception {
        when(facade.getTraineeProfile("Anna.Lee", "wrong"))
                .thenThrow(new SecurityException("Invalid username or password"));

        mockMvc.perform(get("/api/trainees/Anna.Lee").header("Password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getProfileReturnsNotFoundForUnknownTrainee() throws Exception {
        when(facade.getTraineeProfile("Ghost", "secret"))
                .thenThrow(new NoSuchElementException("Trainee not found: Ghost"));

        mockMvc.perform(get("/api/trainees/Ghost").header("Password", "secret"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trainee not found: Ghost"));
    }

    @Test
    void updateReturnsTheUpdatedProfile() throws Exception {
        when(facade.updateTrainee("Anna.Lee", "secret", "Anna", "Lee",
                LocalDate.of(1995, 5, 10), "Main Street 1", true)).thenReturn(anna());

        mockMvc.perform(put("/api/trainees/Anna.Lee").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content(UPDATE_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Anna.Lee"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void updateRequiresIsActive() throws Exception {
        mockMvc.perform(put("/api/trainees/Anna.Lee").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Anna\",\"lastName\":\"Lee\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("isActive")));

        verifyNoInteractions(facade);
    }

    @Test
    void deleteReturnsOk() throws Exception {
        mockMvc.perform(delete("/api/trainees/Anna.Lee").header("Password", "secret"))
                .andExpect(status().isOk());

        verify(facade).deleteTrainee("Anna.Lee", "secret");
    }

    @Test
    void getUnassignedTrainersReturnsTheList() throws Exception {
        when(facade.getUnassignedTrainers("Anna.Lee", "secret")).thenReturn(List.of(mike));

        mockMvc.perform(get("/api/trainees/Anna.Lee/unassigned-trainers").header("Password", "secret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username").value("Mike.Brown"))
                .andExpect(jsonPath("$[0].firstName").value("Mike"));
    }

    @Test
    void updateTrainersReturnsTheNewList() throws Exception {
        when(facade.updateTraineeTrainers("Anna.Lee", "secret", List.of("Mike.Brown")))
                .thenReturn(Set.of(mike));

        mockMvc.perform(put("/api/trainees/Anna.Lee/trainers").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainerUsernames\":[\"Mike.Brown\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("Mike.Brown"))
                .andExpect(jsonPath("$[0].specialization.id").value(2));
    }

    @Test
    void updateTrainersRejectsMissingOrBlankUsernames() throws Exception {
        mockMvc.perform(put("/api/trainees/Anna.Lee/trainers").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/trainees/Anna.Lee/trainers").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainerUsernames\":[\" \"]}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(facade);
    }

    @Test
    void updateTrainersReturnsNotFoundForUnknownTrainer() throws Exception {
        when(facade.updateTraineeTrainers("Anna.Lee", "secret", List.of("Ghost")))
                .thenThrow(new NoSuchElementException("One or more trainers were not found"));

        mockMvc.perform(put("/api/trainees/Anna.Lee/trainers").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainerUsernames\":[\"Ghost\"]}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTrainingsPassesAllFiltersToTheFacade() throws Exception {
        Training training = TestData.training(anna(), mike, "Morning Yoga", LocalDate.of(2026, 12, 5));
        when(facade.getTraineeTrainings("Anna.Lee", "secret", LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31), "Mike", "yoga")).thenReturn(List.of(training));

        mockMvc.perform(get("/api/trainees/Anna.Lee/trainings").header("Password", "secret")
                        .param("periodFrom", "2026-12-01").param("periodTo", "2026-12-31")
                        .param("trainerName", "Mike").param("trainingType", "yoga"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].trainingName").value("Morning Yoga"))
                .andExpect(jsonPath("$[0].trainingDate").value("2026-12-05"))
                .andExpect(jsonPath("$[0].trainingType").value("yoga"))
                .andExpect(jsonPath("$[0].trainingDuration").value(60))
                .andExpect(jsonPath("$[0].trainerName").value("Mike Brown"));
    }

    @Test
    void getTrainingsWorksWithoutFilters() throws Exception {
        when(facade.getTraineeTrainings("Anna.Lee", "secret", null, null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/trainees/Anna.Lee/trainings").header("Password", "secret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getTrainingsRejectsMalformedDate() throws Exception {
        mockMvc.perform(get("/api/trainees/Anna.Lee/trainings").header("Password", "secret")
                        .param("periodFrom", "yesterday"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(facade);
    }

    @Test
    void getTrainingsRejectsInvalidPeriod() throws Exception {
        when(facade.getTraineeTrainings("Anna.Lee", "secret", LocalDate.of(2026, 12, 31),
                LocalDate.of(2026, 12, 1), null, null))
                .thenThrow(new IllegalArgumentException("Period start must not be after period end"));

        mockMvc.perform(get("/api/trainees/Anna.Lee/trainings").header("Password", "secret")
                        .param("periodFrom", "2026-12-31").param("periodTo", "2026-12-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Period start must not be after period end"));
    }

    @Test
    void changeActiveStatusReturnsOk() throws Exception {
        mockMvc.perform(patch("/api/trainees/Anna.Lee/active").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isOk());

        verify(facade).changeActiveStatus("Anna.Lee", "secret", false);
    }

    @Test
    void changeActiveStatusReturnsConflictWhenNothingChanges() throws Exception {
        doThrow(new IllegalStateException("User is already inactive"))
                .when(facade).changeActiveStatus("Anna.Lee", "secret", false);

        mockMvc.perform(patch("/api/trainees/Anna.Lee/active").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User is already inactive"));
    }

    @Test
    void changeActiveStatusRequiresIsActive() throws Exception {
        mockMvc.perform(patch("/api/trainees/Anna.Lee/active").header("Password", "secret")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(facade);
    }
}
