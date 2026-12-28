package com.wtn.monolith;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class InvalidSalaryException extends ResponseStatusException{
 public InvalidSalaryException(){super(HttpStatus.BAD_REQUEST,"Salary must be a non-negative decimal amount");}
}
