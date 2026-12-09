package com.example.ud32_intentsimpl_agendatel

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Adapter (UD2.4): puente entre la lista de contactos y el RecyclerView
class AdapterContacto(private val contactos: List<Contacto>) :
    RecyclerView.Adapter<AdapterContacto.ContactoViewHolder>() {

    // ViewHolder: guarda los TextView de una fila (se buscan una sola vez)
    class ContactoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.tvNombre)
        val telefono: TextView = view.findViewById(R.id.tvTelefono)
    }

    // Crea una fila vacía a partir del molde item_contacto.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contacto, parent, false)
        return ContactoViewHolder(view)
    }

    // Rellena la fila con el contacto de esa posición
    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {
        val contacto = contactos[position]
        holder.nombre.text = contacto.nombre
        holder.telefono.text = contacto.telefono

        // Clic en la fila: marcador con el número (ACTION_DIAL no llama)
        holder.itemView.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + contacto.telefono))
            // El Adapter no es una Activity: usamos el context de la fila
            holder.itemView.context.startActivity(intent)
        }
    }

    // Número de filas = tamaño de la lista
    override fun getItemCount(): Int = contactos.size
}