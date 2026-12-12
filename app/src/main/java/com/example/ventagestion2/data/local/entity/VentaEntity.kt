package com.example.ventagestion2.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ventas",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["vendedorId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["supervisorId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["vendedorId"]),
        Index(value = ["supervisorId"]),
        Index(value = ["estado"]),
        Index(value = ["fechaCreacion"])
    ]
)
data class VentaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val vendedorId: Long,
    val supervisorId: Long? = null,

    val clienteNombre: String,
    val clienteContacto: String = "",
    val descripcion: String,

    // Datos del convenio
    val convenioId: String? = null,
    val convenioNombre: String? = null,

    // Autorización y comprobante
    val codigoAutorizacion: String? = null,
    val comprobanteUri: String? = null,
    val observacionVendedor: String? = null,

    val cantidad: Int,
    val precioUnitario: Long,
    val montoTotal: Long,

    val estado: String = "BORRADOR",
    val observacionSupervisor: String? = null,

    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaActualizacion: Long = System.currentTimeMillis(),
    val fechaEnvio: Long? = null,
    val fechaRevision: Long? = null
)