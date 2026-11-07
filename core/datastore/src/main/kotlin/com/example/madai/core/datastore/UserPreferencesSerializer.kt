package com.example.madai.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** JSON-backed DataStore serializer: typed like Proto DataStore, without the protobuf toolchain. */
internal class UserPreferencesSerializer @Inject constructor() : Serializer<UserPreferences> {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val defaultValue: UserPreferences = UserPreferences()

    override suspend fun readFrom(input: InputStream): UserPreferences = try {
        val text = input.readBytes().decodeToString()
        // Match Proto DataStore semantics: an empty file means "nothing written yet".
        if (text.isBlank()) defaultValue else json.decodeFromString(UserPreferences.serializer(), text)
    } catch (e: SerializationException) {
        throw CorruptionException("Cannot read user preferences.", e)
    }

    override suspend fun writeTo(t: UserPreferences, output: OutputStream) {
        output.write(json.encodeToString(UserPreferences.serializer(), t).encodeToByteArray())
    }
}
