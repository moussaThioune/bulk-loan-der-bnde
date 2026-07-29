package com.galsendevs.fichetransmissionservice.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ApiErrorResponse {

  @JsonFormat(shape = JsonFormat.Shape.STRING)
  private LocalDateTime timestamp;

  private int status;
  private String error;
  private String message;
  private String path;
  private String errorCode;

  public ApiErrorResponse(int status, String error, String message, String path, String errorCode) {
    this.timestamp = LocalDateTime.now();
    this.status = status;
    this.error = error;
    this.message = message;
    this.path = path;
    this.errorCode = errorCode;
  }
}




