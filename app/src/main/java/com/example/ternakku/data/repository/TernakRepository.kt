package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import com.google.gson.Gson
import org.json.JSONObject
import retrofit2.Response

class TernakRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager
) {
    private fun <T> parseError(response: Response<T>): String {
        return try {
            val errorJson = response.errorBody()?.string()
                ?: return "Terjadi kesalahan (HTTP ${response.code()})"
            val obj = JSONObject(errorJson)
            when {
                obj.has("errors") -> {
                    val arr = obj.getJSONArray("errors")
                    val messages = mutableListOf<String>()
                    for (i in 0 until arr.length()) {
                        val item = arr.get(i)
                        if (item is JSONObject) {
                            messages.add(
                                item.optString("msg")
                                    .ifBlank { item.optString("message") }
                                    .ifBlank { item.toString() }
                            )
                        } else {
                            messages.add(item.toString())
                        }
                    }
                    messages.joinToString("\n")
                        .ifBlank { obj.optString("message", "Validasi gagal") }
                }
                obj.has("message") && obj.getString("message").isNotBlank() -> obj.getString("message")
                obj.has("error") && obj.getString("error").isNotBlank() -> obj.getString("error")
                else -> "Terjadi kesalahan (HTTP ${response.code()})"
            }
        } catch (e: Exception) {
            "Terjadi kesalahan (HTTP ${response.code()})"
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val res = api.register(RegisterRequest(username, email, password))
            if (res.isSuccessful) {
                Result.success(res.body()?.message ?: "Registrasi berhasil")
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val res = api.login(LoginRequest(email, password))
            if (res.isSuccessful) {
                val token = res.body()?.token
                if (!token.isNullOrEmpty()) {
                    sessionManager.saveToken(token)
                    Result.success(res.body()?.message ?: "Login berhasil")
                } else {
                    Result.failure(Exception("Token JWT tidak ditemukan pada response"))
                }
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    fun logout() = sessionManager.clearToken()

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val res = api.getAllHewan()
            if (res.isSuccessful) {
                Result.success(res.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val res = api.getHewanById(id)
            val data = res.body()?.data
            if (res.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val res = api.createHewan(request)
            val data = res.body()?.data
            if (res.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah data: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val res = api.updateHewan(id, request)
            val data = res.body()?.data
            if (res.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val res = api.deleteHewan(id)
            if (res.isSuccessful) {
                Result.success(res.body()?.message ?: "Data berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data: ${e.localizedMessage}"))
        }
    }
}