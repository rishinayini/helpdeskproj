package com.company.helpdesk.exception;

// Thrown when a request is well-formed but breaks a rule
// e.g. "you can only assign tickets to AGENT users"
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}