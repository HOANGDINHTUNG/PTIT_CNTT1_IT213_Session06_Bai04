package com.rikkeipay.dto;

public record TransferResponse(
    String transactionId,
    String status,
    String message
) {
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
}
