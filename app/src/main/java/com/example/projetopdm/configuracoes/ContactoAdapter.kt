package com.example.projetopdm.configuracoes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projetopdm.R
import com.example.projetopdm.database.Contacto
import android.widget.ImageButton


class ContactoAdapter(
    private var contactos: List<Contacto>,
    private val onEditar: (Contacto) -> Unit,
    private val onEliminar: (Contacto) -> Unit
): RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder>() {

    //Guardar referencia aos elementos visuais de cada contacto
    class ContactoViewHolder(view: View): RecyclerView.ViewHolder(view){
        val txtNome: TextView = view.findViewById(R.id.txtNomeContacto)
        val txtTelefone: TextView = view.findViewById(R.id.txtTelefoneContacto)

        val btnEditar: ImageButton = view.findViewById(R.id.btnEditarContacto)
        val btnEliminar: ImageButton = view.findViewById(R.id.btnEliminarContacto)
    }

    //-------------------------------------------------------------------------------

    //criar o elemento visual de um contacto a partir do item_contacto-xml

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {

        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contacto, parent, false)

        return ContactoViewHolder(view)
    }

    //---------------------------------------------------------------------------------------------

    //preencher elemento com os dados do contacto
    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {

        val contacto = contactos[position]

        holder.txtNome.text = contacto.nome
        holder.txtTelefone.text = contacto.telefone

        holder.btnEditar.setOnClickListener { onEditar(contacto) }

        holder.btnEliminar.setOnClickListener { onEliminar(contacto) }
    }

    //------------------------------------------------------------------------------------------------------

    override fun getItemCount(): Int {
        return contactos.size
    }

    fun atualizarContactos(novaLista: List<Contacto>){
        contactos = novaLista
        notifyDataSetChanged()
    }
}