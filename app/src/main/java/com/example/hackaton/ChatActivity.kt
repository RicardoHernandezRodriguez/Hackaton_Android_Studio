package com.example.hackaton // Reemplaza con tu paquete real

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    // Vistas de la UI
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var ivMenuIcon: ImageView
    private lateinit var rvChatMessages: RecyclerView
    private lateinit var etChatMessage: EditText
    private lateinit var btnSendMessage: ImageButton
    private lateinit var tvCurrentDate: TextView

    // Adaptador y lista de mensajes
    private lateinit var chatAdapter: ChatAdapter
    private val messagesList = mutableListOf<ChatMessage>()

    // Cliente HTTP
    private val httpClient = OkHttpClient()

    // URL COMPLETA DE TU ENDPOINT API EN RENDER
    // Asegúrate que esta sea la URL correcta que acepta POST para tu funcionalidad de chat.
    private val CHAT_API_URL = "https://hackated.onrender.com/analizar-tema"

    // PREGUNTA FIJA PARA LA API
    // Revisa si "recomdancion" y "sohre" son correctos o si necesitan ajuste para tu API.
    private val FIXED_API_QUESTION = "¿Que recomdancion de accion das a las empresa, tomandoen cuenta las ultimas declaraciones de USA y sus politicas actuales sohre exploracion"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat) // Asegúrate que tu layout se llame así

        drawerLayout = findViewById(R.id.drawerLayoutChat)
        navigationView = findViewById(R.id.navigationViewChat)
        ivMenuIcon = findViewById(R.id.ivMenuIcon)
        rvChatMessages = findViewById(R.id.rvChatMessages)
        etChatMessage = findViewById(R.id.etChatMessage)
        btnSendMessage = findViewById(R.id.btnSendMessage)
        tvCurrentDate = findViewById(R.id.tvCurrentDate)

        setupCurrentDate()
        setupRecyclerView()
        setupNavigationDrawer()

        btnSendMessage.setOnClickListener {
            sendMessageFromInput() // Usar esta función para el botón de enviar del EditText
        }
        startNewChatSession() // Iniciar con un estado limpio o texto predeterminado
    }

    private fun startNewChatSession() {
        messagesList.clear()
        if(::chatAdapter.isInitialized) {
            chatAdapter.notifyDataSetChanged()
        }
        // El hint "Ingrese un mensaje" se define en el XML, aquí solo limpiamos el texto.
        etChatMessage.setText("")
        Log.d("ChatActivity", "Nueva sesión de chat (UI) iniciada.")
    }

    private fun setupCurrentDate() {
        val sdf = SimpleDateFormat("dd MMMM, yyyy", Locale("es", "ES")) // yyyy para año completo
        tvCurrentDate.text = sdf.format(Date())
    }

    private fun setupRecyclerView() {
        if (!::chatAdapter.isInitialized) {
            chatAdapter = ChatAdapter(messagesList)
            rvChatMessages.adapter = chatAdapter
            val layoutManager = LinearLayoutManager(this)
            layoutManager.stackFromEnd = true
            rvChatMessages.layoutManager = layoutManager
        } else {
            chatAdapter.notifyDataSetChanged()
        }
    }

    private fun setupNavigationDrawer() {
        ivMenuIcon.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END)
            } else {
                drawerLayout.openDrawer(GravityCompat.END)
            }
        }
        navigationView.setNavigationItemSelectedListener(this)
        val headerView = navigationView.getHeaderView(0)
        val btnCloseDrawer = headerView.findViewById<ImageButton>(R.id.btnCloseDrawer)
        btnCloseDrawer?.setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.END)
        }

        navigationView.findViewById<Button>(R.id.btnRecentChat1)?.setOnClickListener { handleRecentChatClick("Conversación 1") }
        navigationView.findViewById<Button>(R.id.btnRecentChat2)?.setOnClickListener { handleRecentChatClick("Conversación 2") }
        navigationView.findViewById<Button>(R.id.btnRecentChat3)?.setOnClickListener { handleRecentChatClick("Conversación 3") }
    }

    private fun handleRecentChatClick(chatName: String) {
        Toast.makeText(this, "Abriendo $chatName (funcionalidad pendiente)", Toast.LENGTH_SHORT).show()
        drawerLayout.closeDrawer(GravityCompat.END)
        // Aquí iría la lógica para cargar una conversación guardada (futuro, con base de datos)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_new_chat -> {
                Toast.makeText(this, "Nuevo Chat Iniciado", Toast.LENGTH_SHORT).show()
                startNewChatSession()
            }
            R.id.nav_daily_update_request -> { // Manejador para el nuevo botón del drawer
                triggerDailyUpdateRequest()
            }
        }
        drawerLayout.closeDrawer(GravityCompat.END)
        return true
    }

    // Función para cuando el usuario escribe en el EditText y presiona enviar
    private fun sendMessageFromInput() {
        val userTypedMessage = etChatMessage.text.toString().trim()
        if (userTypedMessage.isEmpty()) { // No se envía si el EditText está vacío
            Toast.makeText(this, "Por favor, escribe un mensaje.", Toast.LENGTH_SHORT).show()
            return
        }

        // Añadir el mensaje del usuario a la UI
        val sentMessage = ChatMessage(userTypedMessage, MessageType.SENT)
        chatAdapter.addMessage(sentMessage)
        rvChatMessages.scrollToPosition(chatAdapter.itemCount - 1)
        etChatMessage.setText("") // Limpiar el campo de texto del usuario

        // Llamar a la función genérica para la API
        triggerApiCall(userTypedMessage)
    }

    // Función para cuando se presiona el botón "Actualización del Día" en el drawer
    private fun triggerDailyUpdateRequest() {
        val dailyUpdateMessageForApiDesc = "Dame la actualización del día" // Este texto se usará en la descripción
        Toast.makeText(this, "Solicitando actualización del día...", Toast.LENGTH_SHORT).show()

        // Opcional: Si quieres que "Dame la actualización del día" aparezca en el chat como si el usuario lo hubiera enviado:
        // val uiMessage = ChatMessage(dailyUpdateMessageForApiDesc, MessageType.SENT)
        // chatAdapter.addMessage(uiMessage)
        // rvChatMessages.scrollToPosition(chatAdapter.itemCount - 1)

        triggerApiCall(dailyUpdateMessageForApiDesc) // Usa el prompt predefinido para la parte de descripción
    }


    // Función COMÚN para realizar la llamada a la API
    private fun triggerApiCall(messageForDescriptionField: String) {
        val thinkingMessageText = "..."
        val thinkingMessage = ChatMessage(thinkingMessageText, MessageType.RECEIVED)
        chatAdapter.addMessage(thinkingMessage)
        rvChatMessages.scrollToPosition(chatAdapter.itemCount - 1)
        val thinkingMessagePosition = messagesList.lastIndexOf(thinkingMessage)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jsonPayload = JSONObject()

                // 1. Campo "pregunta": Usa la pregunta fija.
                jsonPayload.put("pregunta", FIXED_API_QUESTION)

                // 2. Leer datos del perfil desde SharedPreferences.
                val userProfilePrefs = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
                val nombreEmpresaRegistrado = userProfilePrefs.getString("nombre_empresa_profile", "") // Clave de SharedPreferences

                val giroEmpresa = userProfilePrefs.getString("giro_empresa_profile", "")
                val mercado = userProfilePrefs.getString("mercado_profile", "")
                val tecnologia = userProfilePrefs.getString("tecnologia_profile", "")
                val proveedores = userProfilePrefs.getString("proveedores_profile", "")
                val competencia = userProfilePrefs.getString("competencia_profile", "")
                val materiaPrima = userProfilePrefs.getString("materia_prima_profile", "")

                // 3. Campo "empresa": Usa el nombre de la empresa del registro.
                //    La clave "empresa" debe coincidir con lo que tu API espera.
                jsonPayload.put("empresa", nombreEmpresaRegistrado)

                // 4. Campo "descripcion": Concatena el messageForDescriptionField + info del registro.
                //    La clave "descripcion" debe coincidir con lo que tu API espera.
                val descripcionBuilder = StringBuilder()
                descripcionBuilder.append(messageForDescriptionField) // Este es el mensaje que varía

                val profileContext = StringBuilder()
                if (giroEmpresa?.isNotEmpty() == true) profileContext.append("Giro: ").append(giroEmpresa).append(". ")
                if (mercado?.isNotEmpty() == true) profileContext.append("Mercado: ").append(mercado).append(". ")
                if (tecnologia?.isNotEmpty() == true) profileContext.append("Tecnología: ").append(tecnologia).append(". ")
                if (proveedores?.isNotEmpty() == true) profileContext.append("Proveedores: ").append(proveedores).append(". ")
                if (competencia?.isNotEmpty() == true) profileContext.append("Competencia: ").append(competencia).append(". ")
                if (materiaPrima?.isNotEmpty() == true) profileContext.append("Materia Prima: ").append(materiaPrima).append(".")

                var profileContextString = profileContext.toString().trim()
                if (profileContextString.endsWith(".")) {
                    profileContextString = profileContextString.substring(0, profileContextString.length -1).trim()
                }

                if (profileContextString.isNotEmpty()) {
                    descripcionBuilder.append(". Contexto de la empresa: ").append(profileContextString)
                }
                jsonPayload.put("descripcion", descripcionBuilder.toString())


                val requestBodyString = jsonPayload.toString()
                val body = requestBodyString.toRequestBody("application/json; charset=utf-8".toMediaType())

                val request = Request.Builder()
                    .url(CHAT_API_URL)
                    .post(body)
                    .build()

                Log.d("ChatActivityAPI", "Enviando POST a API: $requestBodyString a $CHAT_API_URL")
                val response = httpClient.newCall(request).execute()

                // Quitar mensaje "..." de la UI
                removeThinkingMessageUI(thinkingMessagePosition, thinkingMessageText)


                if (response.isSuccessful) {
                    val responseBodyString = response.body?.string()
                    Log.d("ChatActivityAPI", "Respuesta API (éxito ${response.code}): $responseBodyString")
                    if (responseBodyString != null) {
                        try {
                            val jsonResponse = JSONObject(responseBodyString)
                            // Parsear usando la clave "analisis" según tu backend Flask
                            val apiReplyText = jsonResponse.optString("analisis",
                                "No se pudo extraer el análisis de la respuesta.")

                            withContext(Dispatchers.Main) {
                                val receivedMessage = ChatMessage(apiReplyText, MessageType.RECEIVED)
                                chatAdapter.addMessage(receivedMessage)
                                rvChatMessages.scrollToPosition(chatAdapter.itemCount - 1)
                            }
                        } catch (e: org.json.JSONException) {
                            Log.e("ChatActivityAPI", "Error al parsear JSON de respuesta: $responseBodyString", e)
                            handleApiErrorOnMainThread("La respuesta de la API no tiene el formato JSON esperado.")
                        }
                    } else {
                        handleApiErrorOnMainThread("Respuesta de API vacía pero exitosa.")
                    }
                } else {
                    val errorBody = response.body?.string()
                    Log.e("ChatActivityAPI", "Error API: ${response.code} - ${response.message}. Cuerpo: $errorBody")
                    handleApiErrorOnMainThread("Error API ${response.code}: ${response.message}")
                }
                response.body?.close()

            } catch (e: IOException) {
                Log.e("ChatActivityAPI", "Error de Red/IO", e)
                removeThinkingMessageUI(thinkingMessagePosition, thinkingMessageText)
                handleApiErrorOnMainThread("Error de red. Verifica tu conexión.")
            } catch (e: Exception) {
                Log.e("ChatActivityAPI", "Error Inesperado", e)
                removeThinkingMessageUI(thinkingMessagePosition, thinkingMessageText)
                handleApiErrorOnMainThread("Ocurrió un error: ${e.localizedMessage}")
            }
        }
    }

    private suspend fun removeThinkingMessageUI(position: Int, originalText: String) {
        // Verifica que la posición sea válida y que el mensaje en esa posición sea el de "pensando"
        if (position != -1 && position < messagesList.size && messagesList[position].text == originalText) {
            withContext(Dispatchers.Main) {
                // Doble verificación por si la lista cambió mientras la corutina estaba suspendida
                if (position < messagesList.size && messagesList[position].text == originalText) {
                    messagesList.removeAt(position)
                    chatAdapter.notifyItemRemoved(position)
                }
            }
        }
    }

    private suspend fun handleApiErrorOnMainThread(errorMessage: String) {
        withContext(Dispatchers.Main) {
            Log.e("ChatActivity_APIError_UI", errorMessage)
            Toast.makeText(this@ChatActivity, "Error al contactar la API", Toast.LENGTH_LONG).show()
            // Considera mostrar el errorMessage específico en el chat para depuración, si lo deseas
            val errorMsg = ChatMessage("Lo siento, no pude obtener una respuesta. ($errorMessage)", MessageType.RECEIVED)
            chatAdapter.addMessage(errorMsg)
            rvChatMessages.scrollToPosition(chatAdapter.itemCount - 1)
        }
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END)
        } else {
            super.onBackPressed()
        }
    }
}