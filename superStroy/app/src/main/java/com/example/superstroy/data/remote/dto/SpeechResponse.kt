package com.example.superstroy.data.remote.dto

import kotlinx.serialization.Serializable

/** Ответ Edge Function recognize-speech от Supabase. */
@Serializable
data class SpeechResponse(
    val title: String = "",
    val responsible: String = "",
    val term: String = "",
    val description: String = "",
    val rawText: String = ""
)
