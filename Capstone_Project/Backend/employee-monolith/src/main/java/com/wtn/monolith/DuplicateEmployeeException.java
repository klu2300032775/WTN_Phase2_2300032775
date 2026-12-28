package com.wtn.monolith;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class DuplicateEmployeeException extends ResponseStatusException{
 public DuplicateEmployeeException(){super(HttpStatus.CONFLICT,"Employee number or email already exists");}
}
