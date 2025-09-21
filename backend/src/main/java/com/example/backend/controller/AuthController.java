package com.example.backend.controller;

import com.example.backend.model.User;
import com.example.backend.model.UserData;
import com.example.backend.model.UserRole;
import com.example.backend.repository.UserDataRepository;
import com.example.backend.service.UserService;
import com.example.backend.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtTokenProvider tokenProvider;
    @Autowired
    private UserService userService;
    @Autowired
    private UserDataRepository userDataRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> payload, HttpServletResponse response) {
        String email = payload.get("email");
        String password = payload.get("password");
        String firstName = payload.getOrDefault("firstName", "");
        String lastName = payload.getOrDefault("lastName", "");
        String phone = payload.getOrDefault("phone", "");
        String gender = payload.getOrDefault("gender", "");
        if (userService.existsByEmail(email)) {
            return ResponseEntity.badRequest().body("Email is already taken!");
        }
        UserData userData = new UserData();
        userData.setFirstName(firstName);
        userData.setLastName(lastName);
        userData.setPhone(phone);
        userData.setGender(gender);
        userData.setCash(0.0);
        userData.setIconURL("https://abrakadabra.fun/uploads/posts/2021-12/1640528661_1-abrakadabra-fun-p-serii-chelovek-na-avu-1.png");
        userDataRepository.save(userData);
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setUserType(UserRole.USER);
        user.setBlocked(false);
        user.setUserData(userData);
        userService.save(user);
        String accessToken = tokenProvider.generateAccessToken(email, user.getUserType().name());
        String refreshToken = tokenProvider.generateRefreshToken(email, user.getUserType().name());
        ResponseCookie accessCookie = ResponseCookie.from("access_token", accessToken)
                .httpOnly(true).path("/").maxAge(24*60*60).sameSite("Strict").build();
        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true).path("/").maxAge(7*24*60*60).sameSite("Strict").build();
        // Добавить куки в ответ
        response.addHeader("Set-Cookie", accessCookie.toString());
        response.addHeader("Set-Cookie", refreshCookie.toString());
        // Вернуть userDTO
        com.example.backend.dto.UserDTO userDTO = new com.example.backend.dto.UserDTO(user);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("message", "User registered and logged in successfully");
        result.put("user", userDTO);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody Map<String, String> loginRequest, HttpServletResponse response) {
        try {
            String email = loginRequest.get("email");
            String password = loginRequest.get("password");
            
            // Проверяем, существует ли пользователь с таким email
            User user = userService.findByEmail(email).orElseThrow(() -> 
                new AuthenticationException("Invalid email or password") {});
            
            // Проверяем, не заблокирован ли пользователь
            if (user.isBlocked()) {
                return ResponseEntity.status(403).body("Your account has been blocked. Please contact support.");
            }
            
            // Аутентифицируем пользователя
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
            
            String accessToken = tokenProvider.generateAccessToken(email, user.getUserType().name());
            String refreshToken = tokenProvider.generateRefreshToken(email, user.getUserType().name());
            // Set tokens in HttpOnly cookies
            ResponseCookie accessCookie = ResponseCookie.from("access_token", accessToken)
                    .httpOnly(true).path("/").maxAge(24*60*60).sameSite("Strict").build();
            ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
                    .httpOnly(true).path("/").maxAge(7*24*60*60).sameSite("Strict").build();
            response.addHeader("Set-Cookie", accessCookie.toString());
            response.addHeader("Set-Cookie", refreshCookie.toString());
            // Вернуть userDTO
            com.example.backend.dto.UserDTO userDTO = new com.example.backend.dto.UserDTO(user);
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("message", "Login successful");
            result.put("user", userDTO);
            return ResponseEntity.ok(result);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Invalid email or password");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = null;
        if (request.getCookies() != null) {
            for (jakarta.servlet.http.Cookie cookie : request.getCookies()) {
                if ("refresh_token".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }
        if (refreshToken == null) {
            return ResponseEntity.status(401).body("Refresh token not found");
        }
        try {
            String email = tokenProvider.getUsernameFromJWT(refreshToken);
            String userType = tokenProvider.getUserTypeFromJWT(refreshToken);
            if (!tokenProvider.validateToken(refreshToken)) {
                return ResponseEntity.status(401).body("Refresh token is invalid or expired");
            }
            String newAccessToken = tokenProvider.generateAccessToken(email, userType);
            String newRefreshToken = tokenProvider.generateRefreshToken(email, userType);
            ResponseCookie accessCookie = ResponseCookie.from("access_token", newAccessToken)
                    .httpOnly(true).path("/").maxAge(24*60*60).sameSite("Strict").build();
            ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", newRefreshToken)
                    .httpOnly(true).path("/").maxAge(7*24*60*60).sameSite("Strict").build();
            response.addHeader("Set-Cookie", accessCookie.toString());
            response.addHeader("Set-Cookie", refreshCookie.toString());
            // Возвращаем userDTO в ответе
            User user = userService.findByEmail(email).orElse(null);
            com.example.backend.dto.UserDTO userDTO = user != null ? new com.example.backend.dto.UserDTO(user) : null;
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("message", "Tokens refreshed");
            result.put("user", userDTO);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Refresh token is invalid or expired");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        // Просто инвалидируем куки
        ResponseCookie accessCookie = ResponseCookie.from("access_token", "")
                .httpOnly(true).path("/").maxAge(0).sameSite("Strict").build();
        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true).path("/").maxAge(0).sameSite("Strict").build();
        response.addHeader("Set-Cookie", accessCookie.toString());
        response.addHeader("Set-Cookie", refreshCookie.toString());
        return ResponseEntity.ok("Logged out");
    }
}
