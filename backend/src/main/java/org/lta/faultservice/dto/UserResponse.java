package org.lta.faultservice.dto;

import org.lta.faultservice.entity.User;
import org.lta.faultservice.enums.Role;

public record UserResponse(String id, String name, Role role) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getRole());
    }
}
