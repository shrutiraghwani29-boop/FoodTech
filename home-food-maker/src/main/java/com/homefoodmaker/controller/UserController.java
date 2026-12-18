
package com.homefoodmaker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.user;
import com.homefoodmaker.service.userservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final userservice userService;

    public UserController(userservice userService) {
        this.userService = userService;
    }

    // Check Admin login and role.
    private void checkAdmin(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object role = session.getAttribute("role");

        if (!(userId instanceof Integer) || role == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        if (!"ADMIN".equals(role.toString())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can manage users"
            );
        }
    }

    // Admin: view all users.
    @GetMapping
    public List<user> getAllUsers(HttpSession session) {

        checkAdmin(session);

        return userService.getAllUsers();
    }

    // Admin: view one user.
    @GetMapping("/{id}")
    public user getUserById(
            @PathVariable Integer id,
            HttpSession session) {

        checkAdmin(session);

        return userService.getUserById(id);
    }

    // Admin: delete a user.
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Integer id,
            HttpSession session) {

        checkAdmin(session);

        userService.deleteUser(id);

        return ResponseEntity.ok(
                "User deleted successfully"
        );
    }

    // Admin: update user details and account status.
    @PutMapping("/{id}")
    public user updateUser(
            @PathVariable Integer id,
            @RequestBody user updatedUser,
            HttpSession session) {

        checkAdmin(session);

        if (updatedUser == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User details are required"
            );
        }

        return userService.updateUser(id, updatedUser);
    }
}
