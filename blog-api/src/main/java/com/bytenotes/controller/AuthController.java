package com.bytenotes.controller;

import com.bytenotes.common.Result;
import com.bytenotes.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            return Result.error("Username and password are required");
        }
        Map<String, Object> result = authService.login(username, password);
        if (result == null) {
            return Result.error(401, "Invalid username or password");
        }
        return Result.success(result);
    }
}
