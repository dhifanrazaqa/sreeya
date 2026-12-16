package com.sreeya.assetlending.dto;

import com.sreeya.assetlending.entity.Role;

public record UserProfileResponse(Long id, String username, String fullName, Role role) {}
