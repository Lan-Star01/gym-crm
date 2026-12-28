package com.example.gym.controller;

import com.example.gym.facade.GymFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GymFacade facade;

    @Test
    void loginReturnsOkForValidCredentials() throws Exception {
        mockMvc.perform(get("/api/login").param("username", "anna").param("password", "secret"))
                .andExpect(status().isOk());

        verify(facade).login("anna", "secret");
    }

    @Test
    void loginReturnsUnauthorizedForInvalidCredentials() throws Exception {
        doThrow(new SecurityException("Invalid username or password")).when(facade).login("anna", "wrong");

        mockMvc.perform(get("/api/login").param("username", "anna").param("password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void loginRejectsMissingPassword() throws Exception {
        mockMvc.perform(get("/api/login").param("username", "anna"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(facade);
    }

    @Test
    void loginRejectsBlankUsername() throws Exception {
        mockMvc.perform(get("/api/login").param("username", " ").param("password", "secret"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("username")));

        verifyNoInteractions(facade);
    }

    @Test
    void changePasswordReturnsOk() throws Exception {
        mockMvc.perform(put("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"anna\",\"oldPassword\":\"old\",\"newPassword\":\"new\"}"))
                .andExpect(status().isOk());

        verify(facade).changePassword("anna", "old", "new");
    }

    @Test
    void changePasswordRejectsMissingNewPassword() throws Exception {
        mockMvc.perform(put("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"anna\",\"oldPassword\":\"old\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("newPassword")));

        verifyNoInteractions(facade);
    }

    @Test
    void changePasswordReturnsUnauthorizedForWrongOldPassword() throws Exception {
        doThrow(new SecurityException("Invalid username or password"))
                .when(facade).changePassword("anna", "wrong", "new");

        mockMvc.perform(put("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"anna\",\"oldPassword\":\"wrong\",\"newPassword\":\"new\"}"))
                .andExpect(status().isUnauthorized());
    }
}
