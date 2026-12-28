package com.example.gym.controller;

import com.example.gym.dto.ChangePasswordRequest;
import com.example.gym.facade.GymFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login")
@Tag(name = "Login")
public class AuthController {
    private final GymFacade facade;

    public AuthController(GymFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    @Operation(summary = "Login", description = "Checks that the username and password match")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credentials are valid"),
            @ApiResponse(responseCode = "400", description = "Username or password is missing"),
            @ApiResponse(responseCode = "401", description = "Invalid username or password")})
    public void login(@RequestParam @NotBlank String username, @RequestParam @NotBlank String password) {
        facade.login(username, password);
    }

    @PutMapping
    @Operation(summary = "Change login", description = "Replaces the old password with a new one")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "A required field is missing"),
            @ApiResponse(responseCode = "401", description = "Invalid username or old password")})
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        facade.changePassword(request.username(), request.oldPassword(), request.newPassword());
    }
}
