package dev.mirny.zarya.common.auth;

public enum AuthStatus {
    OK,
    NOT_REGISTERED,
    WRONG_CASE,
    PENDING,
    DENIED,
    BANNED,
    NEEDS_PASSWORD,
    WRONG_PASSWORD,
    LOCKED,
    BAD_CODE,
    WEAK_PASSWORD,
    NOT_APPROVED,
    UNAVAILABLE,
    BAD_REQUEST,
    BUSY,
    BAD_TOKEN
}
