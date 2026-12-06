package com.subsphere.subsphere.exception;

import com.subsphere.subsphere.dto.PlanRequest;

public class PlanNotFoundException extends RuntimeException{

    public PlanNotFoundException(String message){
        super(message);
    }
}


