package es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// @Entity (UD4.2): tabla que guarda QUÉ elementos ha completado CADA usuario.
// Una fila = "el usuario X ha completado el elemento Y". Borrar la fila = desmarcar.
// Es la base de la lógica de GymApp (workouts y ejercicios completados por cada usuario)
@Entity(
    tableName = "t_completados",
    // @ForeignKey (UD4.2): cada columna apunta a la clave primaria (id) de otra tabla.
    // onDelete = CASCADE: si se borra el usuario o el elemento, se borran también sus filas de aquí
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Elemento::class,
            parentColumns = ["id"],
            childColumns = ["elementoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // @Index (UD4.2): un índice en cada clave ajena, para que las búsquedas sean rápidas
    // (si falta, ROOM da un aviso al compilar)
    indices = [Index("usuarioId"), Index("elementoId")]
)
data class Completado(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var usuarioId: Long,     // clave ajena -> t_usuarios.id
    var elementoId: Long     // clave ajena -> t_elementos.id
)
