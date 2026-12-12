
package com.example.ventagestion2.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "historial",
    foreignKeys = [
        ForeignKey(
            entity = VentaEntity::class,
            parentColumns = ["id"],
            childColumns = ["ventaId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["ventaId"]),
        Index(value = ["usuarioId"]),
        Index(value = ["fecha"])
    ]
)
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val ventaId: Long,

    val usuarioId: Long,

    val accion: String,

    val detalle: String,

    val fecha: Long = System.currentTimeMillis()
)
