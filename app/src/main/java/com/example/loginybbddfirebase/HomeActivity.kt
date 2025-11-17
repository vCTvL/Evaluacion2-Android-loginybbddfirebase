package com.example.loginybbddfirebase

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import android.view.View
import android.view.ViewGroup
import android.widget.TextView


data class Item(
    var id: String?= null,
    var nombre: String?= null,
    var detalle: String?= null
)
class HomeActivity : AppCompatActivity() {
    private lateinit var db: DatabaseReference
    private lateinit var adapter: ItemAdapter
    private lateinit var etNombre: EditText
    private lateinit var etDetalle: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnActualizar: Button
    private lateinit var rv: RecyclerView
    private var idSeleccionado: String? = null //para actualizar/borrar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // UI

        etNombre=findViewById(R.id.etNombre)
        etDetalle=findViewById(R.id.etDetalle)
        btnGuardar=findViewById(R.id.btnGuardar)
        btnActualizar=findViewById(R.id.btnActualizar)
        rv=findViewById(R.id.rv)

        //FIREBASE

        db= FirebaseDatabase.getInstance().reference.child("items")

        //Recycler (adapter dentro de esta Activity)

        adapter = ItemAdapter(mutableListOf(),
            onClick = { item ->
                idSeleccionado=item.id
                etNombre.setText(item.nombre ?: "")
                etDetalle.setText(item.detalle ?: "")
            },
            onLongClick = { item ->
                item.id?.let { id ->
                    db.child(id).removeValue()
                        .addOnSuccessListener { toast("ELIMINADO") }
                        .addOnFailureListener { toast("ERROR AL ELIMINAR") }
                }
            }

        )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val detalle = etDetalle.text.toString().trim()
            if (nombre.isEmpty()) {toast("Ingresa Nombre"); return@setOnClickListener}

            val key = db.push().key ?: return@setOnClickListener
            val nuevo = Item(id= key, nombre= nombre, detalle= detalle)
            db.child(key).setValue(nuevo)
                .addOnSuccessListener {
                    limpiar()
                    toast("GUARDADO")
                }
                .addOnFailureListener { toast("ERROR AL GUARDAR") }
        }

        btnActualizar.setOnClickListener {
            val id = idSeleccionado
            if(id==null){ toast("Selecciona un item (tap)"); return@setOnClickListener}

            val upd=mapOf(
                "nombre" to etNombre.text.toString().trim(),
                "detalle" to etDetalle.text.toString().trim()
            )
            db.child(id).updateChildren(upd)
                .addOnSuccessListener {
                    limpiar()
                    toast("Actualizado")
                }
                .addOnFailureListener { toast("ERROR AL ACTUALIZAR") }

        }

        suscribirLista()



    }

    private fun suscribirLista(){
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot){
                val lista = mutableListOf<com.example.loginybbddfirebase.Item>()
                for(n in snapshot.children){
                    val it = n.getValue(com.example.loginybbddfirebase.Item::class.java)
                    if(it != null) lista.add(it)
                }
                lista.sortBy{it.nombre?.lowercase()}
                adapter.setData(lista)
            }
            override fun onCancelled(error: DatabaseError){
                toast("Error de lectura: ${error.message}")
            }
        })
    }

    private fun limpiar(){
        idSeleccionado = null
        etNombre.setText("")
        etDetalle.setText("")
    }

    private fun toast(m:String)= Toast.makeText(this,m,Toast.LENGTH_SHORT).show()

    inner class ItemAdapter (
        private var data: MutableList<com.example.loginybbddfirebase.Item>,
        private val onClick: (com.example.loginybbddfirebase.Item) -> Unit,
        private val onLongClick: (com.example.loginybbddfirebase.Item) -> Unit
    ) : RecyclerView.Adapter<ItemAdapter.VH>(){
        inner class VH (v: View) : RecyclerView.ViewHolder(v){
            val tvNombre: TextView = v.findViewById(android.R.id.text1)
            val tvDetalle: TextView = v.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):VH{
            val v= LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, position: Int){
            val item = data[position]

            holder.tvNombre.text = item.nombre?:""
            holder.tvDetalle.text= item.detalle ?:""

            holder.itemView.setOnClickListener { onClick(item)}
            holder.itemView.setOnLongClickListener { onLongClick(item); true }
        }

        override fun getItemCount() = data.size

        fun setData(newData:List<com.example.loginybbddfirebase.Item>){
            data.clear()
            data.addAll(newData)
            notifyDataSetChanged()
        }




    }


}

