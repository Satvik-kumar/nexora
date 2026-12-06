package com.nexora.auth;

public final class OtpDeliveryUnavailableException extends RuntimeException {
    public OtpDeliveryUnavailableException() {
        super("OTP delivery is not configured");
    }
}
