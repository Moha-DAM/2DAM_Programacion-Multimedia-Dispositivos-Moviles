package es.elorrieta.eval1_pmdm_mohammedaouragh.adapters

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.eval1_pmdm_mohammedaouragh.R
import es.elorrieta.eval1_pmdm_mohammedaouragh.bd.entidades.Elemento

// Adapter del RecyclerView de la lista (UD2.4).
// Recibe la lista de elementos, los ids de los elementos que el usuario tiene completados
// y dos funciones: una al pulsar la fila y otra al marcar o desmarcar su CheckBox
class ElementoAdapter(
    private var elementos: List<Elemento>,
    private var idsCompletados: List<Long>,
    private val alPulsarElemento: (Elemento) -> Unit,
    private val alMarcarElemento: (Elemento, Boolean) -> Unit
) : RecyclerView.Adapter<ElementoAdapter.ElementoHolder>() {

    // ViewHolder: guarda las vistas de UNA fila (item_elemento.xml) para reutilizarlas
    class ElementoHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgFoto: ImageView = view.findViewById(R.id.imgFotoElemento)
        val txtNombre: TextView = view.findViewById(R.id.txtNombreElemento)
        val txtDatos: TextView = view.findViewById(R.id.txtDatosElemento)
        val cbCompletado: CheckBox = view.findViewById(R.id.cbCompletado)
    }

    // 1) Crea una fila nueva a partir del XML
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ElementoHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_elemento, parent, false)
        return ElementoHolder(view)
    }

    // 2) Pone en la fila los datos del elemento de esta posición
    override fun onBindViewHolder(holder: ElementoHolder, position: Int) {
        val elemento = elementos[position]
        val context = holder.itemView.context

        holder.txtNombre.text = elemento.nombre
        // Texto con datos (UD2.3): %1$s y %2$d en strings.xml
        holder.txtDatos.text = context.getString(R.string.datos_elemento, elemento.categoria, elemento.nivel)

        // Foto: si tiene, pasamos los bytes de ROOM a imagen (Bitmap); si no, la imagen "sin foto".
        // OJO: hay que poner la imagen en los dos casos, porque las filas se reutilizan
        val foto = elemento.foto
        if (foto != null) {
            val bitmap = BitmapFactory.decodeByteArray(foto, 0, foto.size)
            holder.imgFoto.setImageBitmap(bitmap)
        } else {
            holder.imgFoto.setImageResource(R.drawable.ic_sin_foto)
        }

        // CheckBox: marcado si este usuario tiene completado el elemento.
        // Igual que la foto: hay que ponerlo en los dos casos (true o false), porque las filas se reutilizan
        holder.cbCompletado.isChecked = idsCompletados.contains(elemento.id)

        // Marcar o desmarcar: usamos setOnClickListener (y no setOnCheckedChangeListener)
        // porque solo salta cuando lo pulsa el usuario, no cuando lo marcamos nosotros arriba.
        // isChecked ya tiene el valor nuevo: true = completar, false = desmarcar
        holder.cbCompletado.setOnClickListener {
            alMarcarElemento(elemento, holder.cbCompletado.isChecked)
        }

        // Pulsar la fila: la Activity abre la Ficha de este elemento
        holder.itemView.setOnClickListener {
            alPulsarElemento(elemento)
        }
    }

    // 3) Cuántas filas tiene la lista
    override fun getItemCount(): Int {
        return elementos.size
    }

    // Cambia la lista (por ejemplo, al filtrar) y los completados, y repinta el RecyclerView
    fun actualizarLista(nuevaLista: List<Elemento>, nuevosCompletados: List<Long>) {
        elementos = nuevaLista
        idsCompletados = nuevosCompletados
        notifyDataSetChanged()
    }
}
