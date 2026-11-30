package com.example.dossierr.data.remote.mapper

import com.example.dossierr.data.remote.dto.UserDto
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.User

// =====================================================
// UserDto -> User
// =====================================================

fun UserDto.toDomain(): User {

    return User(
        id = id,
        email = email,

        // Supabase can return null for username.
        // Domain User keeps username as a non-null String.
        username = username.orEmpty(),

        fullName = fullName,
        avatarUrl = avatarUrl,

        // Profile Information
        headline = headline,
        bio = bio,
        // The domain model represents an absent location as its default empty value.
        location = location.orEmpty(),

        // Professional Information
        profession = profession
            ?.takeIf { value ->
                value.isNotBlank()
            }
            ?.let { value ->
                Profession.fromValue(value)
            },

        skills = skills.orEmpty(),
        experienceLevel = experienceLevel,

        // Account Information
        isEmailVerified = isEmailVerified,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

// =====================================================
// User -> UserDto
// =====================================================

fun User.toDto(): UserDto {

    return UserDto(
        id = id,
        email = email,

        // Domain username is always non-null.
        username = username,

        fullName = fullName,
        avatarUrl = avatarUrl,

        // Profile Information
        headline = headline,
        bio = bio,
        location = location,

        // Professional Information
        profession = profession?.name,

        skills = skills,
        experienceLevel = experienceLevel,

        // Account Information
        isEmailVerified = isEmailVerified,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}