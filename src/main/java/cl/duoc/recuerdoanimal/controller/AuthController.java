package cl.duoc.recuerdoanimal.controller;

import cl.duoc.recuerdoanimal.dto.AuthDtos.AuthResponse;
import cl.duoc.recuerdoanimal.dto.AuthDtos.LoginRequest;
import cl.duoc.recuerdoanimal.dto.AuthDtos.SesionResponse;
import cl.duoc.recuerdoanimal.security.AuthUser;
import cl.duoc.recuerdoanimal.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "Registrar cliente")
    @SecurityRequirements
    @PostMapping("/register")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public cl.duoc.recuerdoanimal.dto.AuthDtos.RegistroResponse registrar(@Valid @RequestBody cl.duoc.recuerdoanimal.dto.AuthDtos.RegistroRequest req) {
        return authService.registrar(req);
    }

    @Operation(summary = "Iniciar sesión")
    @SecurityRequirements
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @Operation(summary = "Renovar sesión")
    @SecurityRequirements
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody cl.duoc.recuerdoanimal.dto.AuthDtos.RefreshRequest req) { return authService.refresh(req.refreshToken()); }

    @Operation(summary = "Revocar token de renovación")
    @SecurityRequirements
    @PostMapping("/logout")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody cl.duoc.recuerdoanimal.dto.AuthDtos.RefreshRequest req) { authService.logout(req.refreshToken()); }

    @Operation(summary = "Consultar usuario autenticado")
    @GetMapping("/me")
    public SesionResponse me(@AuthenticationPrincipal AuthUser me) {
        return authService.me(me);
    }
}
