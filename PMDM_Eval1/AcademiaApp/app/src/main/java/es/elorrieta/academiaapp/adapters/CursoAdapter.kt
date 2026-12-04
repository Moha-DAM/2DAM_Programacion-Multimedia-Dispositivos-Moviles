package es.elorrieta.academiaapp.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.elorrieta.academiaapp.R
import es.elorrieta.academiaapp.bd.entidades.Curso

// Adapter del RecyclerView de Cursos (UD2.4).
// Recibe la lista de cursos, el % de cada curso (mapa: id del curso -> %)
// y una función que se ejecuta al pulsar un curso.
class CursoAdapter(
    private var cursos: List<Curso>,
    private var porcentajes: Map<Long, Int>,
    private val alPulsarCurso: (Curso) -> Unit
) : RecyclerView.Adapter<CursoAdapter.CursoHolder>() {

    // ViewHolder: guarda las vistas de UNA fila (item_curso.xml) para reutilizarlas
    class CursoHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNombre: TextView = view.findViewById(R.id.txtNombreCurso)
        val txtInfo: TextView = view.findViewById(R.id.txtInfoCurso)
        val txtProgreso: TextView = view.findViewById(R.id.txtProgresoCurso)
        val btnVideo: ImageButton = view.findViewById(R.id.btnVideo)
    }

    // 1) Crea una fila nueva a partir del XML
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CursoHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_curso, parent, false)
        return CursoHolder(view)
    }

    // 2) Pone en la fila los datos del curso de esta posición
    override fun onBindViewHolder(holder: CursoHolder, position: Int) {
        val curso = cursos[position]
        val context = holder.itemView.context

        holder.txtNombre.text = curso.nombre
        holder.txtInfo.text = context.getString(R.string.info_curso, curso.categoria, curso.nivel)

        // Porcentaje de lecciones completadas (si no está en el mapa, 0)
        val porcentaje = porcentajes[curso.id] ?: 0
        if (porcentaje == 100) {
            holder.txtProgreso.text = context.getString(R.string.curso_completado)
        } else {
            holder.txtProgreso.text = context.getString(R.string.progreso_curso, porcentaje)
        }

        // Vídeo: el botón solo se ve si el curso tiene vídeo
        val video = curso.video
        if (video.isNullOrEmpty()) {
            holder.btnVideo.visibility = View.GONE
        } else {
            holder.btnVideo.visibility = View.VISIBLE
            holder.btnVideo.setOnClickListener {
                // Intent implícito (UD3.2): ACTION_VIEW + la URL.
                // Android busca una App que lo abra (YouTube o el navegador): fuera de nuestra App
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video))
                val chooser = Intent.createChooser(intent, context.getString(R.string.abrir_video_con))
                context.startActivity(chooser)
            }
        }

        // Pulsar la fila: la Activity decide qué hacer (abrir Lecciones)
        holder.itemView.setOnClickListener {
            alPulsarCurso(curso)
        }
    }

    // 3) Cuántas filas tiene la lista
    override fun getItemCount(): Int {
        return cursos.size
    }

    // Cambia los datos (por ejemplo, al filtrar) y repinta el RecyclerView
    fun actualizarLista(nuevosCursos: List<Curso>, nuevosPorcentajes: Map<Long, Int>) {
        cursos = nuevosCursos
        porcentajes = nuevosPorcentajes
        notifyDataSetChanged()
    }
}
