package com.example.micancionesextra.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.micancionesextra.MainActivity
import com.example.micancionesextra.R
import com.example.micancionesextra.room.entities.Cancion

// ADAPTER (UD2.4): pinta cada Cancion en una fila del RecyclerView
class CancionAdapter(private var canciones: MutableList<Cancion>) :
    RecyclerView.Adapter<CancionAdapter.CancionViewHolder>() {

    // ViewHolder: las vistas de UNA fila
    class CancionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tvTitulo)
        val autor: TextView = view.findViewById(R.id.tvAutor)
        val url: TextView = view.findViewById(R.id.tvUrl)
        val editar: ImageButton = view.findViewById(R.id.btnEditar) // EXTRA
        val borrar: ImageButton = view.findViewById(R.id.btnBorrar) // EXTRA
    }

    // Crea una fila vacía con el molde item_cancion.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CancionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cancion, parent, false)
        return CancionViewHolder(view)
    }

    // Rellena la fila y le pone los tres clics
    override fun onBindViewHolder(holder: CancionViewHolder, position: Int) {

        val cancion = canciones[position]
        holder.titulo.text = cancion.titulo
        holder.autor.text = cancion.autor
        holder.url.text = cancion.url

        // El context de la fila es la MainActivity
        val activity = holder.itemView.context as MainActivity

        // EXTRA: clic en la fila: abre el enlace de YouTube
        holder.itemView.setOnClickListener {
            activity.abrirEnlace(cancion.url)
        }

        // EXTRA: icono lápiz: abre la pantalla Editar con esta canción
        holder.editar.setOnClickListener {
            activity.editar(cancion)
        }

        // EXTRA: icono papelera: pregunta y borra esta canción
        holder.borrar.setOnClickListener {
            activity.confirmarBorrar(cancion)
        }
    }

    // Número de filas
    override fun getItemCount(): Int = canciones.size

    // Recibe la lista nueva de ROOM y repinta el RecyclerView
    fun update(nuevaLista: MutableList<Cancion>) {
        canciones = nuevaLista
        notifyDataSetChanged()
    }

}