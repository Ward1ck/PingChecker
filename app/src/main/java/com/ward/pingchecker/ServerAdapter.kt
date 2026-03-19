package com.ward.pingchecker

import android.graphics.Color
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView

class ServerAdapter(private val servers: List<Server>) :
    RecyclerView.Adapter<ServerAdapter.ViewHolder>() {

    class ViewHolder(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_server, parent, false)
    ) {
        val name: TextView = itemView.findViewById(R.id.txtName)
        val ping: TextView = itemView.findViewById(R.id.txtPing)
        val host: TextView = itemView.findViewById(R.id.txtHost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val server = servers[position]
        holder.name.text = server.name
        holder.ping.text = server.result
        holder.host.text = server.host

        // 🎨 цвет по доступности
        when (server.isAvailable) {
            true -> holder.ping.setTextColor(Color.GREEN)
            false -> holder.ping.setTextColor(Color.RED)
            else -> holder.ping.setTextColor(Color.GRAY)
        }

        holder.itemView.setOnClickListener {
            val url = if (server.host.startsWith("http")) {
                server.host
            } else {
                "https://${server.host}"
            }

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = servers.size
}