package es.elorrieta.academiaapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.academiaapp.R
import es.elorrieta.academiaapp.bd.entidades.Leccion

// Adapter del RecyclerView de Lecciones (UD2.4).
// Recibe las lecciones, los ids de las lecciones completadas
// y una función que se ejecuta al pulsar una lección.
class LeccionAdapter(
    private var lecciones: List<Leccion>,
    private var idsCompletadas: List<Long>,
    private val alPulsarLeccion: (Leccion) -> Unit
) : RecyclerView.Adapter<LeccionAdapter.LeccionHolder>() {

    // ViewHolder: las vistas de UNA fila (item_leccion.xml)
    class LeccionHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloLeccion)
        val txtDuracion: TextView = view.findViewById(R.id.txtDuracionLeccion)
        val txtEstado: TextView = view.findViewById(R.id.txtEstadoLeccion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeccionHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_leccion, parent, false)
        return LeccionHolder(view)
    }

    override fun onBindViewHolder(holder: LeccionHolder, position: Int) {
        val leccion = lecciones[position]
        val context = holder.itemView.context

        holder.txtTitulo.text = context.getString(R.string.titulo_leccion, leccion.orden, leccion.titulo)
        holder.txtDuracion.text = context.getString(R.string.duracion_leccion, leccion.duracion)

        // Estado: completada (verde) o pendiente (gris)
        if (idsCompletadas.contains(leccion.id)) {
            holder.txtEstado.text = context.getString(R.string.leccion_completada)
            holder.txtEstado.setTextColor(ContextCompat.getColor(context, R.color.verde))
        } else {
            holder.txtEstado.text = context.getString(R.string.leccion_pendiente)
            holder.txtEstado.setTextColor(ContextCompat.getColor(context, R.color.gris))
        }

        // Pulsar la fila: la Activity marca o desmarca la lección
        holder.itemView.setOnClickListener {
            alPulsarLeccion(leccion)
        }
    }

    override fun getItemCount(): Int {
        return lecciones.size
    }

    // Cambia los datos y repinta el RecyclerView
    fun actualizarLista(nuevasLecciones: List<Leccion>, nuevasCompletadas: List<Long>) {
        lecciones = nuevasLecciones
        idsCompletadas = nuevasCompletadas
        notifyDataSetChanged()
    }
}
