package org.worldquiz.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import org.worldquiz.entities.User;
import org.worldquiz.model.UserResponse;

import java.util.UUID;

@Service
public class UserService {
    public User getCurrentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User user) {
            return user;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    public UUID getCurrentUserId() {
        return getCurrentUser().id();
    }

    public UserResponse getMe() {
        User user = getCurrentUser();
        return new UserResponse(user.username(), user.email(), user.emailConfirmed());
    }
}
