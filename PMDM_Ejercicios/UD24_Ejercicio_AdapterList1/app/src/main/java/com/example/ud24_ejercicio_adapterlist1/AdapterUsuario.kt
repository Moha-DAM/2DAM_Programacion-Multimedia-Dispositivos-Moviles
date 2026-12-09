package com.example.ud24_ejercicio_adapterlist1

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// El Adapter une cada Usuario de la lista con una fila (item_usuario.xml) del RecyclerView
class AdapterUsuario(private val usuarios:  List<Usuario>) :
    RecyclerView.Adapter<AdapterUsuario.UsuarioViewHolder>() {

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
      //  holder.edad.text = usuario.edad.toString()
        holder.edad.text = holder.itemView.context.getString(R.string.edad, usuario.edad)
    }

    // 3) Cuántas filas tiene la lista
    override fun getItemCount(): Int = usuarios.size
}