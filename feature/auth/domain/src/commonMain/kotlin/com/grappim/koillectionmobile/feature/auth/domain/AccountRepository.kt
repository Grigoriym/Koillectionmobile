package com.grappim.koillectionmobile.feature.auth.domain

/** The settings of the logged-in user. A failure is a `KoillectionError` inside the [Result]. */
interface AccountRepository {

    /**
     * The user's date format, a PHP `date()` format: `d`, `m` and `Y` with `/` or `-` between them
     * (`DateFormatEnum::FORMATS`). The web UI shows a `date` field in this format.
     */
    suspend fun getDateFormat(): Result<String>
}
