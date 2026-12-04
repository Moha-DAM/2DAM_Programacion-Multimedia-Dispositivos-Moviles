package es.elorrieta.academiaapp.bd.entidades

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// @Entity: tabla de lecciones (t_lecciones)
// @ForeignKey: cada lección pertenece a un curso (cursoId -> t_cursos.id)
// CASCADE: si se borra el curso, se borran también sus lecciones
@Entity(
    tableName = "t_lecciones",
    foreignKeys = [
        ForeignKey(
            entity = Curso::class,
            parentColumns = ["id"],
            childColumns = ["cursoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("cursoId")]
)
data class Leccion(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var cursoId: Long,
    var orden: Int,          // posición dentro del curso: 1, 2, 3...
    var titulo: String,
    var duracion: Int        // en minutos
)
