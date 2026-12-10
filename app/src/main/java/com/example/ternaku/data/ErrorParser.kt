package com.example.ternaku.data

import com.google.gson.Gson
import com.google.gson.JsonParser
import retrofit2.Response

fun <T> Response<T>.errorMessage(): String {
    val raw = try { errorBody()?.string() } catch (e: Exception) { null }

    if (!raw.isNullOrBlank()) {
        try {
            val json = JsonParser.parseString(raw).asJsonObject

            val msg = json.get("message")?.takeIf { !it.isJsonNull }?.asString
            if (!msg.isNullOrBlank()) return msg

            val errors = json.getAsJsonArray("errors")
            if (errors != null && errors.size() > 0) {
                val first = errors[0].asJsonObject.get("msg")?.asString
                if (!first.isNullOrBlank()) return first
            }
        } catch (e: Exception) {
            // body bukan JSON, lanjut ke pesan default
        }
    }

    return when (code()) {
        400 -> "Permintaan tidak valid"
        401 -> "Sesi berakhir atau kredensial salah, silakan login ulang"
        403 -> "Akses ditolak"
        404 -> "Data tidak ditemukan"
        500 -> "Terjadi kesalahan di server"
        else -> "Terjadi kesalahan (kode ${code()})"
    }
}

fun parseValidationError(body: Any?): String {
    val raw = try {
        val json = com.google.gson.JsonParser.parseString(
            if (body is com.google.gson.JsonElement) body.toString() else Gson().toJson(body)
        ).asJsonObject

        val errors = json.getAsJsonArray("errors")
        if (errors != null && errors.size() > 0) {
            val firstMsg = errors[0].asJsonObject.get("msg")?.asString
            if (!firstMsg.isNullOrBlank()) return firstMsg
        }
        json.get("message")?.asString ?: "Validasi gagal"
    } catch (e: Exception) {
        "Validasi gagal"
    }
    return raw
}