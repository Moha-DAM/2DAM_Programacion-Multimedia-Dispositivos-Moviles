package com.example.micanciones.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.micanciones.MainActivity
import com.example.micanciones.R
import com.example.micanciones.room.entities.Cancion

// ADAPTER (UD2.4): pinta cada Cancion en una fila del RecyclerView
class CancionAdapter(private var canciones: MutableList<Cancion>) :
    RecyclerView.Adapter<CancionAdapter.CancionViewHolder>() {

    // ViewHolder: las vistas de UNA fila
    class CancionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tvTitulo)
        val autor: TextView = view.findViewById(R.id.tvAutor)
        val url: TextView = view.findViewById(R.id.tvUrl)
        val play: ImageView = view.findViewById(R.id.imgPlay)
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

        // Clic en la fila: elige la canción para Modificar o Borrar
        holder.itemView.setOnClickListener {
            activity.seleccionar(cancion)
        }

        // Clic en el icono play: abre el enlace de YouTube
        holder.play.setOnClickListener {
            activity.abrirEnlace(cancion.url)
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