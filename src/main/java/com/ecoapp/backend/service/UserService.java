package com.ecoapp.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.dao.UserProfileDAO;
import com.ecoapp.backend.entity.User;
import com.ecoapp.backend.entity.UserProfile;
import com.ecoapp.backend.util.JwtUtil;

@Service
@Transactional
public class UserService {

    private final UserDAO userDAO;
    private final UserProfileDAO userProfileDAO;
    private final JwtUtil jwtUtil;

    public UserService(UserDAO userDAO, UserProfileDAO userProfileDAO, JwtUtil jwtUtil) {
        this.userDAO = userDAO;
        this.userProfileDAO = userProfileDAO;
        this.jwtUtil = jwtUtil;
    }

    // --- Sign Up ---
    public Map<String, Object> signupUser(String email, String username, String password, String role) {
        Map<String, Object> response = new HashMap<>();

        // Check uniqueness
        if (userDAO.existsByEmail(email)) {
            response.put("success", false);
            response.put("message", "Email already exists");
            return response;
        }

        if (userProfileDAO.existsByUsername(username)) {
            response.put("success", false);
            response.put("message", "Username already taken");
            return response;
        }

        try {
            // Create user and save to DB
            User user = new User();
            user.setEmail(email);
            user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
            user.setRole(role);
            user.setStatus("active");
            user.setJoinedAt(LocalDateTime.now());

            User savedUser = userDAO.save(user);

            UserProfile profile = new UserProfile();
            profile.setUsername(username);
            profile.setUser(savedUser);
            profile.setTotalPoints(0);

            userProfileDAO.save(profile);

            response.put("success", true);
            response.put("message", "Signup successful");
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "Signup failed: " + ex.getMessage());
        }

        return response;
    }

    // --- Sign In ---
    public Map<String, Object> signin(String username, String password) {
        Map<String, Object> response = new HashMap<>();

        // Check account existence
        Optional<UserProfile> profileOpt = userProfileDAO.findByUsername(username);
        if (profileOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        // Get user
        User user = profileOpt.get().getUser();

        // If password not match
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            response.put("success", false);
            response.put("message", "Invalid password");
            return response;
        }

        try {
            // If password match
            String token = jwtUtil.generateToken(user.getUserId(), user.getRole());
            response.put("success", true);
            response.put("message", "Signin successful");
            response.put("token", token);
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "Signin failed: " + ex.getMessage());
        }

        return response;
    }

    // --- Get User by ID ---
    public User getUserById(Integer userId) {
        return userDAO.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // --- Update User ---
    public Map<String, Object> updateUser(
            Integer userId,
            String email,
            String password,
            String status,
            String username,
            String phoneNo,
            Integer totalPoints) {

        Map<String, Object> response = new HashMap<>();

        try {
            // Find the user from DB
            User user = getUserById(userId);
            UserProfile profile = user.getUserProfile();

            // Updste accordingly
            if (email != null && !email.equals(user.getEmail()) && userDAO.existsByEmail(email)) {
                response.put("success", false);
                response.put("message", "Email already exists");
                return response;
            }

            if (username != null && !username.equals(profile.getUsername())
                    && userProfileDAO.existsByUsername(username)) {
                response.put("success", false);
                response.put("message", "Username already taken");
                return response;
            }

            if (email != null) user.setEmail(email);
            if (password != null && !password.isBlank()) {
                user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
            }
            if (status != null) user.setStatus(status);
            if (username != null) profile.setUsername(username);
            if (phoneNo != null) profile.setPhoneNo(phoneNo);
            if (totalPoints != null) profile.setTotalPoints(totalPoints);

            userDAO.save(user);
            userProfileDAO.save(profile);

            response.put("success", true);
            response.put("message", "User updated successfully");
        } catch (RuntimeException ex) {
            response.put("success", false);
            response.put("message", ex.getMessage());
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "Failed to update user");
        }

        return response;
    }

    // --- Upload Profile Photo ---
    public Map<String, Object> uploadProfilePhoto(Integer userId, MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        // If empty file
        if (file.isEmpty()) {
            response.put("success", false);
            response.put("message", "File is empty");
            return response;
        }

        // If not image
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            response.put("success", false);
            response.put("message", "Only image files allowed");
            return response;
        }

        try {
            // Prepare directory
            String uploadDir = "uploads/profiles/";
            Files.createDirectories(Paths.get(uploadDir));

            // Prepare file
            String originalName = file.getOriginalFilename();
            String extension = originalName.substring(originalName.lastIndexOf("."));
            String fileName = "user_" + userId + extension;

            // Write the file
            Path filePath = Paths.get(uploadDir + fileName);
            Files.write(filePath, file.getBytes());

            // Update filepath in DB
            UserProfile profile = getUserById(userId).getUserProfile();
            profile.setProfilePicture(uploadDir + fileName);
            userProfileDAO.save(profile);

            response.put("success", true);
            response.put("message", "Image uploaded successfully");
        } catch (IOException | RuntimeException ex) {
            response.put("success", false);
            response.put("message", "Image upload failed: " + ex.getMessage());
        }

        return response;
    }

    // --- Delete User ---
    public Map<String, Object> deleteUser(Integer userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Find user from DB
            User user = getUserById(userId);

            // Delete the user from DB
            userDAO.delete(user);

            response.put("success", true);
            response.put("message", "User deleted successfully");
        } catch (RuntimeException ex) {
            response.put("success", false);
            response.put("message", ex.getMessage());
        } catch (Exception ex) {
            response.put("success", false);
            response.put("message", "Failed to delete user");
        }

        return response;
    }
}
