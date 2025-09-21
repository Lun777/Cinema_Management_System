package com.example.backend.service;

import com.example.backend.model.User;
import com.example.backend.model.UserData;
import com.example.backend.model.UserRole;
import com.example.backend.repository.UserDataRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserDataRepository userDataRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, UserDataRepository userDataRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userDataRepository = userDataRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public User save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    
    /**
     * u0420u0435u0433u0438u0441u0442u0440u0430u0446u0438u044f u043du043eu0432u043eu0433u043e u043fu043eu043bu044cu0437u043eu0432u0430u0442u0435u043bu044f
     */
    public User register(User user, String firstName, String lastName, String phone, String gender) {
        // u041fu0440u043eu0432u0435u0440u044fu0435u043c, u0447u0442u043e u043fu043eu043bu044cu0437u043eu0432u0430u0442u0435u043bu044c u0441 u0442u0430u043au0438u043c email u043du0435 u0441u0443u0449u0435u0441u0442u0432u0443u0435u0442
        if (userRepository.existsByEmail(user.getEmail())) {
            return null;
        }
        
        // u0421u043eu0437u0434u0430u0435u043c u0434u0430u043du043du044bu0435 u043fu043eu043bu044cu0437u043eu0432u0430u0442u0435u043bu044f
        UserData userData = new UserData();
        userData.setFirstName(firstName);
        userData.setLastName(lastName);
        userData.setPhone(phone);
        userData.setGender(gender);
        userData.setCash(0.0);
        
        // u0421u043eu0445u0440u0430u043du044fu0435u043c u0434u0430u043du043du044bu0435 u043fu043eu043bu044cu0437u043eu0432u0430u0442u0435u043bu044f
        userData = userDataRepository.save(userData);
        
        // u0421u043eu0437u0434u0430u0435u043c u043fu043eu043bu044cu0437u043eu0432u0430u0442u0435u043bu044f
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setUserType(UserRole.USER);
        user.setUserData(userData);
        
        // u0421u043eu0445u0440u0430u043du044fu0435u043c u043fu043eu043bu044cu0437u043eu0432u0430u0442u0435u043bu044f
        return userRepository.save(user);
    }
    
    /**
     * u041fu043eu043fu043eu043bu043du0435u043du0438u0435 u0431u0430u043bu0430u043du0441u0430 u043fu043eu043bu044cu0437u043eu0432u0430u0442u0435u043bu044f
     */
    public User addCash(int userId, double amount) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            UserData userData = user.getUserData();
            userData.setCash(userData.getCash() + amount);
            userDataRepository.save(userData);
            return userRepository.save(user);
        }
        return null;
    }
}
