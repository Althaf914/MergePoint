package com.mergepoint.backend.dto.auth;

public class AuthResponse{

    private String accessToken;
    private String tokenType;
    private UserResponse user;

    public AuthResponse(String accessToken, String tokenType, UserResponse user){
        this.accessToken= accessToken;
        this.tokenType= tokenType;
        this.user= user;
    }

    public String getAccessToken(){
        return this.accessToken;
    }

    public String getTokenType(){
        return this.tokenType;
    }

    public UserResponse getUser(){
        return this.user;
    }


}
