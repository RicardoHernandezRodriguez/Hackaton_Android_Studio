package com.example.hackaton // Reemplaza con tu paquete real

// Define el tipo de mensaje para diferenciar entre enviado y recibido
enum class MessageType {
    SENT,
    RECEIVED
}

// Clase de datos para representar un mensaje en el chat
data class ChatMessage(
    val text: String,
    val type: MessageType,
    val timestamp: Long = System.currentTimeMillis() // Marca de tiempo opcional
)