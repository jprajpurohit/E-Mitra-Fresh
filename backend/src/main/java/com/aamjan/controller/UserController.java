// backend/src/main/java/com/aamjan/controller/UserController.java
package com.aamjan.controller;

import com.aamjan.model.User;
import com.aamjan.dto.RegisterRequest;
import java.util.Map;
import com.aamjan.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/officers")
    public ResponseEntity<?> createOfficer(@RequestBody RegisterRequest request) {
        User u = userService.createOfficer(request);
        return ResponseEntity.ok(Map.of("id", u.getId(), "name", u.getName(), "email", u.getEmail(), "department", u.getDepartment()));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<Map<String, Object>>> getUsersByRole(@PathVariable String role) {
        List<Map<String, Object>> users = userService.getUsersByRole(role).stream().map(u -> Map.<String, Object>of("id", u.getId(), "name", u.getName(), "email", u.getEmail(), "department", u.getDepartment() == null ? "" : u.getDepartment())).toList();
        return ResponseEntity.ok(users);
    }

    /*@GetMapping("/officers")
    public ResponseEntity<List<User>> getAllOfficers() {
        return ResponseEntity.ok(userService.getUsersByRole("OFFICER"));
    }*/

}
