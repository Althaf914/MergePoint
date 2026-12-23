package com.mergepoint.backend.mapper;

import org.springframework.stereotype.Component;

import com.mergepoint.backend.dto.auth.UserResponse;
import com.mergepoint.backend.entity.User;

@Component
public class UserMapper {
    
    public UserResponse toResponse(User user){
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail()
        );
    }

}
