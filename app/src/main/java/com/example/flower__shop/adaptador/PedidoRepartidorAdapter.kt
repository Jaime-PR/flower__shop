package com.example.flower__shop.adaptador

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.flower__shop.R
import com.example.flower__shop.modelo.PedidoRepartidor
import com.google.android.material.button.MaterialButton

class PedidoRepartidorAdapter(
    private val items: List<PedidoRepartidor>,
    private val onConfirmarClick: (PedidoRepartidor, Int) -> Unit
) : RecyclerView.Adapter<PedidoRepartidorAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val idPedido: TextView = view.findViewById(R.id.id_pedido)
        val txtEstadoPedido: TextView = view.findViewById(R.id.txtEstadoPedido)
        val txtClientePedido: TextView = view.findViewById(R.id.txtClientePedido)
        val txtDireccionPedido: TextView = view.findViewById(R.id.txtDireccionPedido)
        val btnLlamarCliente: MaterialButton = view.findViewById(R.id.btnLlamarCliente)
        val btnMarcarEntregado: MaterialButton = view.findViewById(R.id.btnMarcarEntregado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido_repartidor, parent, false)
        return ViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pedido = items[position]
        val context = holder.itemView.context

        holder.idPedido.text = "Pedido #${pedido.idPedido}"
        holder.txtEstadoPedido.text = pedido.estado
        holder.txtClientePedido.text = pedido.nombreCliente
        holder.txtDireccionPedido.text = pedido.direccion

        holder.btnLlamarCliente.setOnClickListener {
            if (pedido.telefono.isNotBlank()) {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${pedido.telefono}")))
            } else {
                Toast.makeText(context, "Sin teléfono registrado", Toast.LENGTH_SHORT).show()
            }
        }

        holder.btnMarcarEntregado.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onConfirmarClick(pedido, pos)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}