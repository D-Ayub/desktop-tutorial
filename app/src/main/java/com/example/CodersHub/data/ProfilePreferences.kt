package com.example.CodersHub.data

import android.content.Context
import android.net.Uri

object ProfilePreferences {

    private const val PREFS_NAME = "profile_preferences"
    private const val KEY_NAME = "profile_name"
    private const val KEY_BIO = "profile_bio"
    private const val KEY_AVATAR = "profile_avatar_uri"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveProfile(context: Context, name: String, bio: String) {
        prefs(context)
            .edit()
            .putString(KEY_NAME, name)
            .putString(KEY_BIO, bio)
            .apply()
    }

    fun saveAvatarUri(context: Context, uri: Uri) {
        prefs(context)
            .edit()
            .putString(KEY_AVATAR, uri.toString())
            .apply()
    }

    fun getName(context: Context): String? = prefs(context).getString(KEY_NAME, null)

    fun getBio(context: Context): String? = prefs(context).getString(KEY_BIO, null)

    fun getAvatarUri(context: Context): Uri? {
        val raw = prefs(context).getString(KEY_AVATAR, null) ?: return null
        return Uri.parse(raw)
    }

    fun clear(context: Context) {
        prefs(context)
            .edit()
            .remove(KEY_NAME)
            .remove(KEY_BIO)
            .remove(KEY_AVATAR)
            .apply()
    }
}

