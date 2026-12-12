package com.omnider.error;

public final class ApiException extends OmniderException {
  private final int statusCode;
  private final Object body;

  public ApiException(String message, int statusCode, Object body) {
    super(message);
    this.statusCode = statusCode;
    this.body = body;
  }

  public int getStatusCode() {
    return statusCode;
  }

  public Object getBody() {
    return body;
  }
}
