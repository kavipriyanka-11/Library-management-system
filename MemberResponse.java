package com.kavipriyanka.library.dto;

import com.kavipriyanka.library.entity.User;

public record MemberResponse(Long id, String name, String email, String role) {

    public static MemberResponse from(User user) {
        return new MemberResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }
}
