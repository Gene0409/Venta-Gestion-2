
package com.example.ventagestion2.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [
        Index(value = ["nombreUsuario"], unique = true),
        Index(value = ["correo"], unique = true),
        Index(value = ["rol"]),
        Index(value = ["supervisorId"])
    ]
)
data class UsuarioEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nombres: String,

    val apellidos: String,

    val nombreUsuario: String,

    val correo: String,

    val passwordHash: String,

    // ADMINISTRADOR, SUPERVISOR o VENDEDOR
    val rol: String,

    val telefono: String = "",

    val activo: Boolean = true,

    // ID del supervisor asignado al vendedor.
    // Es null cuando el vendedor todavía no tiene supervisor.
    val supervisorId: Long? = null,

    val fechaCreacion: Long = System.currentTimeMillis(),

    val fechaActualizacion: Long = System.currentTimeMillis()
)
