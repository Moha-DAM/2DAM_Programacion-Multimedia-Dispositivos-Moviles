package es.elorrieta.academiaapp.bd.entidades

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// @Entity: tabla que guarda QUÉ lecciones ha completado CADA alumno.
// Una fila = "el alumno X ha completado la lección Y". Borrar la fila = desmarcar.
@Entity(
    tableName = "t_lecciones_completadas",
    foreignKeys = [
        ForeignKey(
            entity = Alumno::class,
            parentColumns = ["id"],
            childColumns = ["alumnoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Leccion::class,
            parentColumns = ["id"],
            childColumns = ["leccionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("alumnoId"), Index("leccionId")]
)
data class LeccionCompletada(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var alumnoId: Long,
    var leccionId: Long
)
