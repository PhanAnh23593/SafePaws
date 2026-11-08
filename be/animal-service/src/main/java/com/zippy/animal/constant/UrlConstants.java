package com.zippy.animal.constant;

public final class UrlConstants {
    public static final String ANIMALS = "/api/animals";
    public static final String ANIMAL_RESOURCES = ANIMALS + "/**";
    public static final String ANIMAL_ID = "/{id}";
    public static final String DELETION_PREVIEW = ANIMAL_ID + "/deletion-preview";
    public static final String IMAGES = ANIMALS + "/images";
    public static final String IMAGE_NAME = "/{name}";
    public static final String AUTH_PERMISSIONS = "/api/auth/permissions";
    public static final String HEALTH = "/actuator/health";
    public static final String HEALTH_RESOURCES = HEALTH + "/**";
    public static final String SWAGGER_UI = "/swagger-ui.html";
    public static final String SWAGGER_UI_RESOURCES = "/swagger-ui/**";
    public static final String API_DOCS = "/v3/api-docs";
    public static final String API_DOCS_RESOURCES = API_DOCS + "/**";
    public static final String ALL_PATHS = "/**";
    private UrlConstants() {}
}
