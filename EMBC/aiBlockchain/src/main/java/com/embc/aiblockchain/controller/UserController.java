package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.ApiResponse;
import com.embc.aiblockchain.dto.UserDTO;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.security.CurrentUser;
import com.embc.aiblockchain.security.UserPrincipal;
import com.embc.aiblockchain.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Set;

/**
 * REST controller for managing users.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /api/users/me : Get the current user's profile
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCurrentUser(@CurrentUser UserPrincipal currentUser) {
        UserDTO user = userService.getUserById(currentUser.getId());
        return ResponseEntity.ok(user);
    }

    /**
     * GET /api/users : Get all users (Admin only)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * GET /api/users/paginated : Get paginated list of users (Admin only)
     */
    @GetMapping("/paginated")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserDTO>> getUsers(Pageable pageable) {
        Page<UserDTO> users = userService.getUsers(pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * GET /api/users/{id} : Get a specific user by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * GET /api/users/username/{username} : Get a specific user by username
     */
    @GetMapping("/username/{username}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        UserDTO user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    /**
     * PUT /api/users/{id} : Update a user's information
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated() and (#id == principal.id or hasRole('ADMIN'))")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDTO userDTO) {
        
        UserDTO updatedUser = userService.updateUser(id, userDTO);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * DELETE /api/users/{id} : Delete a user (Admin only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new ApiResponse(true, "User deleted successfully"));
    }

    /**
     * PUT /api/users/{id}/wallet : Update a user's wallet address
     */
    @PutMapping("/{id}/wallet")
    @PreAuthorize("isAuthenticated() and (#id == principal.id or hasRole('ADMIN'))")
    public ResponseEntity<?> updateWalletAddress(
            @PathVariable Long id,
            @RequestParam String walletAddress) {
        
        userService.updateWalletAddress(id, walletAddress);
        return ResponseEntity.ok(new ApiResponse(true, "Wallet address updated successfully"));
    }

    /**
     * GET /api/users/{id}/roles : Get a user's roles (Admin only)
     */
    @GetMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Set<String>> getUserRoles(@PathVariable Long id) {
        Set<String> roles = userService.getUserRoles(id);
        return ResponseEntity.ok(roles);
    }

    /**
     * PUT /api/users/{id}/roles : Update a user's roles (Admin only)
     */
    @PutMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUserRoles(
            @PathVariable Long id,
            @RequestBody Set<String> roles) {
        
        userService.updateUserRoles(id, roles);
        return ResponseEntity.ok(new ApiResponse(true, "User roles updated successfully"));
    }
}
