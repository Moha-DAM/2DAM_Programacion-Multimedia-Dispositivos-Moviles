package es.elorrieta.vetapp.adapters

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.vetapp.R
import es.elorrieta.vetapp.bd.entidades.Mascota11

// Adapter del RecyclerView de Mascotas (UD2.4).
// Recibe la lista de mascotas y una función que se ejecuta al pulsar una mascota.
class MascotaAdapter(
    private var mascotas: List<Mascota11>,
    private val alPulsarMascota: (Mascota11) -> Unit
) : RecyclerView.Adapter<MascotaAdapter.MascotaHolder>() {

    // ViewHolder: guarda las vistas de UNA fila (item_mascota.xml) para reutilizarlas
    class MascotaHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgFoto: ImageView = view.findViewById(R.id.imgFotoMascota)
        val txtNombre: TextView = view.findViewById(R.id.txtNombreMascota)
        val txtDatos: TextView = view.findViewById(R.id.txtDatosMascota)
        val txtDueno: TextView = view.findViewById(R.id.txtDuenoMascota)
    }

    // 1) Crea una fila nueva a partir del XML
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MascotaHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mascota, parent, false)
        return MascotaHolder(view)
    }

    // 2) Pone en la fila los datos de la mascota de esta posición
    override fun onBindViewHolder(holder: MascotaHolder, position: Int) {
        val mascota = mascotas[position]
        val context = holder.itemView.context

        holder.txtNombre.text = mascota.nombre
        holder.txtDatos.text = context.getString(R.string.datos_mascota, mascota.especie, mascota.edad)
        holder.txtDueno.text = context.getString(R.string.dueno_mascota, mascota.dueno)

        // Foto: si tiene, pasamos los bytes de ROOM a imagen (Bitmap); si no, la silueta.
        // OJO: hay que poner la imagen en los dos casos, porque las filas se reutilizan
        val foto = mascota.foto
        if (foto != null) {
            val bitmap = BitmapFactory.decodeByteArray(foto, 0, foto.size)
            holder.imgFoto.setImageBitmap(bitmap)
        } else {
            holder.imgFoto.setImageResource(R.drawable.ic_silueta)
        }

        // Pulsar la fila: la Activity abre la Ficha de esta mascota
        holder.itemView.setOnClickListener {
            alPulsarMascota(mascota)
        }
    }

    // 3) Cuántas filas tiene la lista
    override fun getItemCount(): Int {
        return mascotas.size
    }

    // Cambia la lista (por ejemplo, al filtrar) y repinta el RecyclerView
    fun actualizarLista(nuevaLista: List<Mascota11>) {
        mascotas = nuevaLista
        notifyDataSetChanged()
    }
}
