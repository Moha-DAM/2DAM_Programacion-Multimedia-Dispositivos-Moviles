package com.example.ud42_room_empresas

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ud42_room_empresas.adapter.EnterprisesAdapter
import com.example.ud42_room_empresas.room.MyRoomDatabase
import com.example.ud42_room_empresas.room.entities.Enterprise
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Ejemplo RoomEmpresas del tema UD4.2: ROOM + RecyclerView
class MainActivity : AppCompatActivity() {

    private lateinit var db: MyRoomDatabase
    private lateinit var enterprisesAdapter: EnterprisesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // RecyclerView con una lista vacía: se llena desde ROOM
        val enterprisesRecyclerView: RecyclerView = findViewById(R.id.enterprisesRecyclerView)
        enterprisesRecyclerView.layoutManager = LinearLayoutManager(this)
        enterprisesAdapter = EnterprisesAdapter(mutableListOf(), this)
        enterprisesRecyclerView.adapter = enterprisesAdapter

        // La única instancia de la BBDD (Singleton). La primera vez se crea vacía
        db = MyRoomDatabase(this)

        // Precarga: si está vacía metemos dos. Aún no se ven: la lista sale vacía
        lifecycleScope.launch(Dispatchers.IO) {
            val list = db.getEnterpriseDao().getAll()
            if (list.isEmpty()) {
                db.getEnterpriseDao().insertAll(
                    Enterprise(nombre = "Elorrieta Inc.", localizacion = "Education"),
                    Enterprise(nombre = "TechNova", localizacion = "Software")
                )
            }
        }

        // VER TODAS: lee la tabla y la muestra en la lista
        findViewById<Button>(R.id.buttonFindAllEnterprises).setOnClickListener {
            cargarEmpresas()
        }

        // AÑADIR: dos empresas más
        findViewById<Button>(R.id.buttonAddEnterprise).setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                db.getEnterpriseDao().insertAll(
                    Enterprise(nombre = "Bilbaotech", localizacion = "Software"),
                    Enterprise(nombre = "New Horizon", localizacion = "Videogames")
                )
                cargarEmpresas()
            }
        }

        // BORRAR con @Delete: primero buscamos la empresa para tener su id
        findViewById<Button>(R.id.buttonDeleteEnterprise).setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                val listToDelete = db.getEnterpriseDao().getAll()
                val enterpriseToDelete = listToDelete.firstOrNull { it.nombre == "Bilbaotech" }
                if (enterpriseToDelete != null) {
                    db.getEnterpriseDao().delete(enterpriseToDelete)
                    cargarEmpresas()
                }
            }
        }

        // BORRAR POR NOMBRE con @Query: no hace falta el id
        findViewById<Button>(R.id.buttonDeleteByNameEnterprise).setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                db.getEnterpriseDao().deleteByName("New Horizon")
                cargarEmpresas()
            }
        }
    }

    // Lee la tabla en IO y actualiza el adapter en Main
    private fun cargarEmpresas() {
        lifecycleScope.launch(Dispatchers.IO) {
            val list = db.getEnterpriseDao().getAll()
            val enterpriseList = list.toMutableList()
            launch(Dispatchers.Main) {
                enterprisesAdapter.update(enterpriseList)
            }
        }
    }
}
