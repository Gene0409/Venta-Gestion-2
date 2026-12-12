
package com.example.ventagestion2.data.remote

import com.example.ventagestion2.domain.model.Convenio
import retrofit2.Response
import retrofit2.http.GET

interface ConvenioApi {

    @GET("api/convenios")
    suspend fun obtenerConvenios(): Response<List<Convenio>>
}
