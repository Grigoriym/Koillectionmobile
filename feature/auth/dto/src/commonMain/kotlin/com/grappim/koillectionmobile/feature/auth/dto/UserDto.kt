package com.grappim.koillectionmobile.feature.auth.dto

import kotlinx.serialization.Serializable

/**
 * A member of `GET /api/users` (`User.php`, group `user:read`). The list holds only the logged-in
 * user. [dateFormat] is one of `DateFormatEnum::FORMATS`, a PHP `date()` format such as `d/m/Y`.
 */
@Serializable
data class UserDto(val dateFormat: String)
