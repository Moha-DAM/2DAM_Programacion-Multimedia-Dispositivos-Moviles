package com.example.ud24_ejercicio_adapterlist_extra

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// El Adapter une cada Usuario de la lista con una fila (item_usuario.xml) del RecyclerView
// AJUSTE: recibe también "alPulsarUsuario", una función que se ejecuta al pulsar una fila(avisar a la Activity cuando se pulsa una fila)
class AdapterUsuario(
    private val usuarios: List<Usuario>,
    private val alPulsarUsuario: (Int) -> Unit
) : RecyclerView.Adapter<AdapterUsuario.UsuarioViewHolder>() {

    // ViewHolder: guarda los widgets de UNA fila para no buscarlos cada vez
    class UsuarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.txtNombreCompleto)
        val edad: TextView = view.findViewById(R.id.txtEdad)
    }

    // 1) Crea una fila vacía a partir del molde item_usuario.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuario, parent, false)
        return UsuarioViewHolder(view)
    }

    // 2) Rellena la fila "position" con los datos de su usuario
    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = usuarios[position]

        holder.name.text = usuario.nombre + " " + usuario.apellido
        holder.edad.text = holder.itemView.context.getString(R.string.edad, usuario.edad)

        // AJUSTE: al pulsar la fila, le pasamos a la Activity la posición del usuario.
        // bindingAdapterPosition = posición ACTUAL de la fila (sigue bien después de borrar otras)
        holder.itemView.setOnClickListener {
            val posicion = holder.bindingAdapterPosition
            if (posicion != RecyclerView.NO_POSITION) {
                alPulsarUsuario(posicion)
            }
        }
    }

    // 3) Cuántas filas tiene la lista
    override fun getItemCount(): Int = usuarios.size
}