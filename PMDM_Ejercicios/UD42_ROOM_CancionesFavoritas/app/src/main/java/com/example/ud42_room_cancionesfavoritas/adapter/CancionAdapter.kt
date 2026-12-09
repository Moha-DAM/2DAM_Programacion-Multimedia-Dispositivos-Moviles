package com.example.ud42_room_cancionesfavoritas.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ud42_room_cancionesfavoritas.MainActivity
import com.example.ud42_room_cancionesfavoritas.R
import com.example.ud42_room_cancionesfavoritas.room.entities.Cancion

// ADAPTER (UD2.4): pinta cada Cancion en una fila del RecyclerView
class CancionAdapter(private var canciones: MutableList<Cancion>) :
    RecyclerView.Adapter<CancionAdapter.CancionViewHolder>() {

    // ViewHolder: las vistas de UNA fila
    class CancionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tvTitulo)
        val autor: TextView = view.findViewById(R.id.tvAutor)
        val url: TextView = view.findViewById(R.id.tvUrl)
    }

    // Crea una fila vacía con el molde item_cancion.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CancionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cancion, parent, false)
        return CancionViewHolder(view)
    }

    // Rellena la fila y le pone los dos clics
    override fun onBindViewHolder(holder: CancionViewHolder, position: Int) {
        val cancion = canciones[position]
        holder.titulo.text = cancion.titulo
        holder.autor.text = cancion.autor
        holder.url.text = cancion.url

        // El context de la fila es la MainActivity
        val activity = holder.itemView.context as MainActivity

        // Pulsación corta: abre el enlace de YouTube
        holder.itemView.setOnClickListener {
            activity.abrirEnlace(cancion.url)
        }

        // Pulsación larga: elige la canción para Modificar o Borrar
        holder.itemView.setOnLongClickListener {
            activity.seleccionar(cancion)
            true // true = gestionada: no abre también YouTube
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
