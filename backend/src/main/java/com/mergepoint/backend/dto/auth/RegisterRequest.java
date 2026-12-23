package com.mergepoint.backend.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest{
    
    @NotBlank(message = "Name is required")
    @Size(max= 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    @Size(max= 254)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min=12, max= 72)
    private String password;

    public RegisterRequest(){

    }

    public String getName(){
        return this.name;
    }

    public void setName(String name){
        this.name= name;
    }

    public String getEmail(){
        return this.email;
    }

    public void setEmail(String email){
        this.email= email;
    }

    public String getPassword(){
        return this.password;
    }

    public void setPassword(String password){
        this.password= password;
    }
}
