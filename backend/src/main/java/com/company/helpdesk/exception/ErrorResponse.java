package com.company.helpdesk.exception;

import java.time.LocalDateTime;
import java.util.Map;

// The JSON body we send back whenever something goes wrong
public record ErrorResponse(
          LocalDateTime timestamp,
          int status,
          String error,
          String message,
          String path,
          Map<String, String> fieldErrors   // only filled in for validation errors, otherwise null
) {}
