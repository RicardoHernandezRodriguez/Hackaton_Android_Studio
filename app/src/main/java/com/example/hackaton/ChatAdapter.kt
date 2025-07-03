package com.example.hackaton // Reemplaza con tu paquete real

// Asegúrate de tener estos imports para el Portapapeles
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton // Importar ImageButton
import android.widget.TextView
import android.widget.Toast // Importar Toast
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messages: MutableList<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].type == MessageType.SENT) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val view = if (viewType == VIEW_TYPE_SENT) {
            // list_item_chat_sent.xml NO tiene el botón de copiar
            layoutInflater.inflate(R.layout.list_item_chat_sent, parent, false)
        } else {
            // list_item_chat_received.xml SÍ tiene el botón de copiar
            layoutInflater.inflate(R.layout.list_item_chat_received, parent, false)
        }
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        holder.messageText.text = message.text

        // ---- LÓGICA PARA EL BOTÓN DE COPIAR ----
        // Intentar encontrar el botón de copiar. Será null si el layout no lo tiene (ej. mensajes enviados).
        val btnCopy = holder.itemView.findViewById<ImageButton?>(R.id.btnCopyMessage)

        if (holder.itemViewType == VIEW_TYPE_RECEIVED) {
            // Si es un mensaje recibido, el botón debería existir y ser visible
            btnCopy?.visibility = View.VISIBLE
            btnCopy?.setOnClickListener {
                val clipboard = holder.itemView.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("chat_api_response", message.text) // "chat_api_response" es una etiqueta para el clip
                clipboard.setPrimaryClip(clip)
                Toast.makeText(holder.itemView.context, "Respuesta copiada al portapapeles", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Para mensajes enviados, el botón no existe en su layout (list_item_chat_sent.xml),
            // por lo que btnCopy será null y no se hará nada aquí.
            // Si por alguna razón el botón existiera y quisieras ocultarlo:
            // btnCopy?.visibility = View.GONE
        }
        // ---- FIN DE LA LÓGICA DEL BOTÓN DE COPIAR ----
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    // MessageViewHolder se mantiene igual. El botón de copiar se maneja en onBindViewHolder
    // porque solo existe en uno de los tipos de layout.
    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val messageText: TextView = itemView.findViewById(R.id.tvMessageText)
    }
}