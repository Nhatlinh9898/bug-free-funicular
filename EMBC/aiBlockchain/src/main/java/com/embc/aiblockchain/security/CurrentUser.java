package com.embc.aiblockchain.security;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import java.lang.annotation.*;

/**
 * Annotation to access the currently authenticated user in the controllers.
 * 
 * Example usage:
 * <pre>
 * @GetMapping("/me")
 * public User getCurrentUser(@CurrentUser UserPrincipal currentUser) {
 *     return userRepository.findById(currentUser.getId())
 *             .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));
 * }
 * </pre>
 */
@Target({ElementType.PARAMETER, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AuthenticationPrincipal
public @interface CurrentUser {
}
