package com.omnider.error;

public class OmniderException extends RuntimeException {
  public OmniderException(String message) {
    super(message);
  }

  public OmniderException(String message, Throwable cause) {
    super(message, cause);
  }
}
