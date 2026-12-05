package com.example.flower__shop.vista

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.flower__shop.R

class CarruselAdapter(
    private var imagenes: List<String> = emptyList()
) : RecyclerView.Adapter<CarruselAdapter.ImagenViewHolder>() {

    class ImagenViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgSlide: ImageView = itemView.findViewById(R.id.imgSlideProducto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImagenViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carrusel_imagen_producto, parent, false)
        return ImagenViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImagenViewHolder, position: Int) {
        val url = imagenes[position]
        Glide.with(holder.itemView.context)
            .load(url)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.stat_notify_error)
            .into(holder.imgSlide)
    }

    override fun getItemCount(): Int = imagenes.size

    fun actualizarImagenes(nuevasImagenes: List<String>) {
        imagenes = nuevasImagenes
        notifyDataSetChanged()
    }
}