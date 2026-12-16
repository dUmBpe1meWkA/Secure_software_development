package mtuci.task2.controller;

import mtuci.task2.dto.Pair;
import mtuci.task2.dto.Requests.ChangePasswordRequest;
import mtuci.task2.dto.Requests.RegisterRequest;
import mtuci.task2.exception.ApiException;
import mtuci.task2.model.User;
import mtuci.task2.security.AccountPrincipal;
import mtuci.task2.security.JwtService;
import mtuci.task2.service.AuthService;
import mtuci.task2.service.ParkingService;
import mtuci.task2.service.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
    private final AuthService auth;
    private final SessionService sessions;
    private final ParkingService parking;

    public AuthController(AuthService auth, SessionService sessions, ParkingService parking) {
        this.auth = auth;
        this.sessions = sessions;
        this.parking = parking;
    }

    public record LoginRequest(String email, String password, String deviceId) {}
    public record RefreshRequest(String refreshToken) {}

    @PostMapping("/auth/login")
    public Pair login(@RequestBody LoginRequest request) {
        required(request.email(), "email");
        required(request.password(), "password");
        return auth.login(request.email(), request.password(), request.deviceId());
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Pair register(@RequestBody RegisterRequest request) {
        return auth.register(request);
    }

    @PostMapping("/auth/refresh")
    public Pair refresh(@RequestBody RefreshRequest request) {
        required(request.refreshToken(), "refreshToken");
        return sessions.refresh(request.refreshToken()).orElseThrow(JwtService::rejected);
    }

    @GetMapping("/api/auth/me")
    public User me(@AuthenticationPrincipal AccountPrincipal me) {
        return parking.getUser(me.id());
    }

    @PostMapping("/api/auth/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal AccountPrincipal me, @RequestBody ChangePasswordRequest request) {
        parking.changePassword(me.id(), request);
    }

    private void required(String value, String field) {
        if (value == null || value.isBlank()) throw ApiException.badRequest("Обязательное поле: " + field);
    }
}
