package com.mergepoint.backend.exception;

import java.util.Map;

public class ApiError{
    
    private String code;
    private String message;
    private Map<String, String> fieldErrors;

    public ApiError(String code, String message, Map<String, String> fieldErrors){
        this.code= code;
        this.message= message;
        this.fieldErrors= fieldErrors;
    }

    public String getCode(){
        return this.code;
    }

    public String getMessage(){
        return this.message;
    }

    public Map<String, String> getFieldErrors(){
        return this.fieldErrors;
    }
}
