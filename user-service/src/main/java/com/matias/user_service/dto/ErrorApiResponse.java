package com.matias.user_service.dto;

import java.time.LocalDateTime;

public class ErrorApiResponse {

	    private LocalDateTime timestamp;
	    private int status;
	    private String message;
	    private String path;


	    public ErrorApiResponse(
	            LocalDateTime timestamp,
	            int status,
	            String message,
	            String path) {

	        this.timestamp = timestamp;
	        this.status = status;
	        this.message = message;
	        this.path = path;
	    }


	    public LocalDateTime getTimestamp() {
	        return timestamp;
	    }

	    public int getStatus() {
	        return status;
	    }

	    public String getMessage() {
	        return message;
	    }

	    public String getPath() {
	        return path;
	    }
	}