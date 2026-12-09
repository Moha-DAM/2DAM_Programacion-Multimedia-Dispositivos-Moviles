package com.example.ud42_room_empresas.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ud42_room_empresas.R
import com.example.ud42_room_empresas.room.entities.Enterprise

// Adapter con 2 tipos de fila: la cabecera (posición 0) y las empresas
class EnterprisesAdapter(private var enterprises: MutableList<Enterprise>,
                         private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // companion object: los "static" de Kotlin
    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }

    // ViewHolder de una empresa
    class EnterpriseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val id: TextView = view.findViewById(R.id.TextViewId)
        val name: TextView = view.findViewById(R.id.TextViewName)
        val localization: TextView = view.findViewById(R.id.TextViewLocalization)
    }

    // ViewHolder de la cabecera (mismos ids, otro layout)
    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val id: TextView = view.findViewById(R.id.TextViewId)
        val name: TextView = view.findViewById(R.id.TextViewName)
        val localization: TextView = view.findViewById(R.id.TextViewLocalization)
    }

    // La fila 0 es la cabecera; el resto, empresas
    override fun getItemViewType(position: Int): Int {
        return if (position == 0) TYPE_HEADER else TYPE_ITEM
    }

    // Crea la fila con el layout de su tipo
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val layout = if (viewType == TYPE_HEADER) {
            R.layout.item_empresa_header
        } else {
            R.layout.item_empresa
        }
        val view = LayoutInflater.from(parent.context)
            .inflate(layout, parent, false)

        return if (viewType == TYPE_HEADER) HeaderViewHolder(view)
        else EnterpriseViewHolder(view)
    }

    // Rellena la fila: títulos en la cabecera, datos en las empresas
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is HeaderViewHolder) {
            holder.id.text = context.getString(R.string.ID)
            holder.name.text = context.getString(R.string.Name)
            holder.localization.text = context.getString(R.string.Localization)
        } else if (holder is EnterpriseViewHolder) {
            val enterprise = enterprises[position - 1]      // -1: la fila 0 es la cabecera
            holder.id.text = enterprise.id.toString()
            holder.name.text = enterprise.nombre
            holder.localization.text = enterprise.localizacion
        }
    }

    // Número de filas: las empresas + 1 (la cabecera)
    override fun getItemCount(): Int {
        return enterprises.size + 1
    }

    // Recibe la lista nueva de ROOM y repinta el RecyclerView
    fun update(newEnterprises: MutableList<Enterprise>) {
        enterprises = newEnterprises
        notifyDataSetChanged()
    }
}
