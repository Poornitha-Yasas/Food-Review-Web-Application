package com.kpjunaid.common;

public class AppConstants {
    public static final Long JWT_EXPIRATION_1d = 86400000L; // 1 Day
    public static final Long JWT_EXPIRATION_2Wk = 14 * 86400000L; // 2 Weeks
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String TOKEN_HEADER = "Jwt-Token";
    public static final String OPTIONS_HTTP_METHOD = "options";
    public static final String AUTHORITIES = "authorities";
    public static final String TOKEN_UNVERIFIABLE = "Token cannot be verified.";
    public static final String INVALID_TOKEN = "Token is not valid.";
    public static final String FORBIDDEN = "You need to be logged in to access this resource.";
    public static final String ACCESS_DENIED = "You don't have permission to access this resource.";
    public static final String INTERNAL_SERVER_ERROR = "An error occurred while processing your request.";
    public static final String INCORRECT_CREDENTIALS = "Incorrect username or password.";
    public static final String[] PUBLIC_URLS = {
            "/api/v1/login",
            "/uploads/**"
    };
}
