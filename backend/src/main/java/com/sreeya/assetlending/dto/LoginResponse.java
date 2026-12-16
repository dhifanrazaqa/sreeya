package com.sreeya.assetlending.dto;

public record LoginResponse(String token, UserProfileResponse user) {}