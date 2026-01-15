package com.ecoapp.backend.controller;

import com.ecoapp.backend.dto.AchievementDTO;
import com.ecoapp.backend.dto.DailyActivityDetailDTO;
import com.ecoapp.backend.entity.User;
import com.ecoapp.backend.service.AchievementService;
import com.ecoapp.backend.service.ActivityService;
import com.ecoapp.backend.service.UserService;
import com.ecoapp.backend.util.JwtUtil;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AchievementService achievementService;
    private final ActivityService activityService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService,
                          AchievementService achievementService,
                          ActivityService activityService,
                          JwtUtil jwtUtil) {
        this.userService = userService;
        this.achievementService = achievementService;
        this.activityService = activityService;
        this.jwtUtil = jwtUtil;
    }

    // --- Sign Up (public) ---
    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(
            @RequestParam("email") String email,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam(value = "role", defaultValue = "user") String role) {
        return ResponseEntity.ok(userService.signupUser(email, username, password, role));
    }

    // --- Sign In (public) ---
    @PostMapping("/signin")
    public ResponseEntity<Map<String, Object>> signin(
            @RequestParam("username") String username,
            @RequestParam("password") String password) {
        return ResponseEntity.ok(userService.signin(username, password));
    }

    // --- Get Authenticated User Info (requires authorization) ---
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(@RequestHeader("Authorization") String authHeader) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        // Put wanted info only
        User user = userService.getUserById(userId);
        Map<String, Object> info = new HashMap<>();
        info.put("userId", user.getUserId());
        info.put("email", user.getEmail());
        info.put("role", user.getRole());
        info.put("status", user.getStatus());

        if (user.getUserProfile() != null) {
            info.put("username", user.getUserProfile().getUsername());
            info.put("profilePicture", user.getUserProfile().getProfilePicture());
            info.put("phoneNo", user.getUserProfile().getPhoneNo());
            info.put("totalPoints", user.getUserProfile().getTotalPoints());
        }

        return ResponseEntity.ok(info);
    }

    // --- Update My Profile (requires authorization) ---
    @PutMapping("/me")
    public ResponseEntity<?> updateMyProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "password",required = false) String password,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "username",required = false) String username,
            @RequestParam(value = "phoneNo",required = false) String phoneNo,
            @RequestParam(value = "totalPoints",required = false) Integer totalPoints) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(userService.updateUser(userId, email, password, status, username, phoneNo, totalPoints));
    }

    // --- Upload Profile Photo (requires authorization) ---
    @PostMapping("/me/profile-photo")
    public ResponseEntity<?> uploadProfilePhoto(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("file") MultipartFile file) {

        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(userService.uploadProfilePhoto(userId, file));
    }

    // --- Get My Achievements (requires authorization) ---
    @GetMapping("/me/achievements")
    public ResponseEntity<?> getMyAchievements(@RequestHeader("Authorization") String authHeader) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        List<AchievementDTO> achievements = achievementService.getUserAchievements(userId);
        return ResponseEntity.ok(achievements);
    }

    // --- Get My Weekly Activity (requires authorization) ---
    @GetMapping("/me/weekly-activity")
    public ResponseEntity<?> getMyWeeklyActivity(@RequestHeader("Authorization") String authHeader) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        List<DailyActivityDetailDTO> weeklyActivity = activityService.getWeeklyActivityDetails(userId);
        return ResponseEntity.ok(weeklyActivity);
    }

    // --- Delete My Account (requires authorization) ---
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteMyAccount(@RequestHeader("Authorization") String authHeader) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) return unauthorizedResponse();

        return ResponseEntity.ok(userService.deleteUser(userId));
    }

    // ----------------- Helper Methods -----------------
    private Integer validateTokenOrReturnUnauthorized(String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private <T> ResponseEntity<T> unauthorizedResponse() {
        return (ResponseEntity<T>) ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(
                        "success", false,
                        "message", "Invalid or expired token"
                )
        );
    }
}
