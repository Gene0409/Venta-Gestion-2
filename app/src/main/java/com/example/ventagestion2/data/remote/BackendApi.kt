package com.example.ventagestion2.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Part

interface AuthApi {
    @POST("api/auth/login") suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>
    @GET("api/auth/me") suspend fun me(): Response<UsuarioResponseDto>
}

interface VentaApi {
    @POST("api/ventas") suspend fun crear(@Body request: VentaRequestDto): Response<VentaResponseDto>
    @PUT("api/ventas/{id}") suspend fun actualizar(@Path("id") id: Long, @Body request: VentaRequestDto): Response<VentaResponseDto>
    @GET("api/ventas/mis-ventas") suspend fun misVentas(): Response<List<VentaResponseDto>>
    @GET("api/ventas") suspend fun todas(): Response<List<VentaResponseDto>>
    @GET("api/ventas/{id}") suspend fun obtener(@Path("id") id: Long): Response<VentaResponseDto>
    @POST("api/ventas/{id}/enviar") suspend fun enviar(@Path("id") id: Long): Response<VentaResponseDto>
    @DELETE("api/ventas/{id}") suspend fun eliminarBorrador(@Path("id") id: Long): Response<Unit>
}

interface RevisionApi {
    @GET("api/revisiones/pendientes") suspend fun pendientes(): Response<List<VentaResponseDto>>
    @GET("api/revisiones/ventas") suspend fun ventasAsignadas(): Response<List<VentaResponseDto>>
    @POST("api/revisiones/{id}") suspend fun revisar(@Path("id") id: Long, @Body request: RevisionVentaRequestDto): Response<EstadoVentaResponseDto>
}

interface UsuarioApi {
    @GET("api/usuarios") suspend fun listar(): Response<List<UsuarioResponseDto>>
    @GET("api/usuarios/mis-vendedores") suspend fun misVendedores(): Response<List<UsuarioResponseDto>>
    @POST("api/usuarios") suspend fun crear(@Body request: UsuarioCrearRequestDto): Response<UsuarioResponseDto>
    @PUT("api/usuarios/{id}") suspend fun actualizar(@Path("id") id: Long, @Body request: UsuarioActualizarRequestDto): Response<UsuarioResponseDto>
    @PATCH("api/usuarios/{id}/desactivar") suspend fun desactivar(@Path("id") id: Long): Response<Unit>
    @PATCH("api/usuarios/{id}/activar") suspend fun activar(@Path("id") id: Long): Response<Unit>
    @PUT("api/usuarios/{id}/supervisor") suspend fun asignarSupervisor(@Path("id") id: Long, @Body request: AsignarSupervisorRequestDto): Response<UsuarioResponseDto>
    @DELETE("api/usuarios/{id}/supervisor") suspend fun quitarSupervisor(@Path("id") id: Long): Response<Unit>
    @PUT("api/usuarios/{id}/password") suspend fun cambiarPassword(@Path("id") id: Long, @Body request: CambiarPasswordRequestDto): Response<Unit>
}

interface HistorialApi {
    @GET("api/historial/movimientos") suspend fun movimientos(): Response<List<CambioVentaResponseDto>>
    @GET("api/historial/movimientos/venta/{id}") suspend fun movimientosVenta(@Path("id") id: Long): Response<List<CambioVentaResponseDto>>
}

interface ArchivoApi {
    @Multipart
    @POST("api/archivos")
    suspend fun subir(@Part archivo: MultipartBody.Part): Response<ArchivoResponseDto>
}


/** API pública externa de indicadores económicos de Chile (Mindicador). */
interface IndicadorExternoApi {
    @GET("uf")
    suspend fun obtenerUf(): Response<IndicadorSerieResponseDto>
}
