package com.example.backend.service;

import com.example.backend.model.User;
import com.example.backend.model.UserData;
import com.example.backend.model.UserRole;
import com.example.backend.repository.UserDataRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDataRepository userDataRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testRegisterUser() {
        // Подготовка тестовых данных
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("password123");
        
        User savedUser = new User();
        savedUser.setId(1);
        savedUser.setEmail("test@example.com");
        savedUser.setPassword("encodedPassword");
        savedUser.setUserType(UserRole.USER);
        
        UserData userData = new UserData();
        userData.setId(1);
        userData.setFirstName("Иван");
        userData.setLastName("Иванов");
        userData.setPhone("+375291234567");
        userData.setGender("Мужской");
        userData.setCash(0.0);
        
        savedUser.setUserData(userData);
        
        // Настройка поведения моков
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userDataRepository.save(any(UserData.class))).thenReturn(userData);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        
        // Вызов тестируемого метода
        User result = userService.register(user, "Иван", "Иванов", "+375291234567", "Мужской");
        
        // Проверка результатов
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("encodedPassword", result.getPassword());
        assertEquals(UserRole.USER, result.getUserType());
        assertNotNull(result.getUserData());
        assertEquals("Иван", result.getUserData().getFirstName());
        assertEquals("Иванов", result.getUserData().getLastName());
        
        // Проверка вызова методов репозитория
        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userDataRepository, times(1)).save(any(UserData.class));
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void testRegisterUserWithExistingEmail() {
        // Подготовка тестовых данных
        User user = new User();
        user.setEmail("existing@example.com");
        user.setPassword("password123");
        
        // Настройка поведения моков
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);
        
        // Вызов тестируемого метода
        User result = userService.register(user, "Иван", "Иванов", "+375291234567", "Мужской");
        
        // Проверка результатов
        assertNull(result);
        
        // Проверка вызова методов репозитория
        verify(userRepository, times(1)).existsByEmail("existing@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userDataRepository, never()).save(any(UserData.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    public void testAddCash() {
        // Подготовка тестовых данных
        UserData userData = new UserData();
        userData.setId(1);
        userData.setCash(100.0);
        
        User user = new User();
        user.setId(1);
        user.setEmail("user@example.com");
        user.setUserData(userData);
        
        UserData updatedUserData = new UserData();
        updatedUserData.setId(1);
        updatedUserData.setCash(150.0); // После пополнения
        
        User updatedUser = new User();
        updatedUser.setId(1);
        updatedUser.setEmail("user@example.com");
        updatedUser.setUserData(updatedUserData);
        
        // Настройка поведения моков
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(userDataRepository.save(any(UserData.class))).thenReturn(updatedUserData);
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);
        
        // Вызов тестируемого метода
        User result = userService.addCash(1, 50.0);
        
        // Проверка результатов
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("user@example.com", result.getEmail());
        assertNotNull(result.getUserData());
        assertEquals(150.0, result.getUserData().getCash());
        
        // Проверка вызова методов репозитория
        verify(userRepository, times(1)).findById(1);
        verify(userDataRepository, times(1)).save(any(UserData.class));
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void testFindUserByEmail() {
        // Подготовка тестовых данных
        User user = new User();
        user.setId(1);
        user.setEmail("user@example.com");
        user.setPassword("encodedPassword");
        user.setUserType(UserRole.USER);
        
        // Настройка поведения моков
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        
        // Вызов тестируемого метода
        Optional<User> result = userService.findByEmail("user@example.com");
        
        // Проверка результатов
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("user@example.com", result.get().getEmail());
        assertEquals("encodedPassword", result.get().getPassword());
        assertEquals(UserRole.USER, result.get().getUserType());
        
        // Проверка вызова методов репозитория
        verify(userRepository, times(1)).findByEmail("user@example.com");
    }
}
