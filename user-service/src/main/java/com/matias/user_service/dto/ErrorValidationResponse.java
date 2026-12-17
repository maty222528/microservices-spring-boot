package com.matias.user_service.dto;

import java.util.Map;

public class ErrorValidationResponse {


	    private Map<String,String> errors;


	    public ErrorValidationResponse(
	            Map<String,String> errors){

	        this.errors = errors;

	    }


	    public Map<String,String> getErrors(){

	        return errors;

	    }

	}
