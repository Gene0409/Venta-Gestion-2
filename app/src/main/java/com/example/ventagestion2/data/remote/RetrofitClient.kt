package com.example.ventagestion2.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Emulador Android: 10.0.2.2 apunta al localhost del computador.
    // En un teléfono físico reemplaza esta IP por la IPv4 LAN del computador.
    const val BASE_URL = "http://10.0.2.2:8080/"

    @Volatile private var sessionManager: SessionManager? = null
    fun inicializar(session: SessionManager) { sessionManager = session }

    private val authenticatedClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val token = sessionManager?.token
                val request = chain.request().newBuilder().apply {
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                }.build()
                chain.proceed(request)
            }
            .build()
    }

    internal fun imageRequestClient(): OkHttpClient = authenticatedClient.newBuilder().build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder().baseUrl(BASE_URL).client(authenticatedClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    }

    private val indicadoresRetrofit: Retrofit by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://mindicador.cl/api/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val ventaApi: VentaApi by lazy { retrofit.create(VentaApi::class.java) }
    val revisionApi: RevisionApi by lazy { retrofit.create(RevisionApi::class.java) }
    val usuarioApi: UsuarioApi by lazy { retrofit.create(UsuarioApi::class.java) }
    val historialApi: HistorialApi by lazy { retrofit.create(HistorialApi::class.java) }
    val archivoApi: ArchivoApi by lazy { retrofit.create(ArchivoApi::class.java) }
    val convenioApi: ConvenioApi by lazy { retrofit.create(ConvenioApi::class.java) }
    val indicadorExternoApi: IndicadorExternoApi by lazy { indicadoresRetrofit.create(IndicadorExternoApi::class.java) }
}

internal fun retrofit2.Response<Unit>.ensureSuccess(operation: String) {
    if (!isSuccessful) {
        val detail = errorBody()?.string()?.take(500).orEmpty()
        throw IllegalStateException("$operation (HTTP ${code()}): ${detail.ifBlank { message() }}")
    }
}

internal fun <T> retrofit2.Response<T>.bodyOrThrow(operation: String): T {
    if (!isSuccessful) {
        val detail = errorBody()?.string()?.take(500).orEmpty()
        throw IllegalStateException("$operation (HTTP ${code()}): ${detail.ifBlank { message() }}")
    }
    return body() ?: throw IllegalStateException("$operation: el servidor no devolvió datos")
}
