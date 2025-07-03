package com.example.hackaton // Reemplaza con tu paquete real

import android.content.Intent
import android.os.Bundle
import android.text.InputType
// ... (otros imports que ya tenías) ...
import android.text.Spannable
import android.text.SpannableString
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {

    // Credenciales por defecto, modificables por RegisterActivity.
    // Persisten solo mientras la app está en memoria.
    companion object {
        var DEFAULT_USERNAME = "Root"
        var DEFAULT_PASSWORD = "123"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnTogglePassword = findViewById<ImageButton>(R.id.btnTogglePassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvCrearCuenta = findViewById<TextView>(R.id.tvCrearCuenta)

        btnTogglePassword.setOnClickListener {
            val cursorPosition = etContrasena.selectionEnd
            val isPasswordHidden = etContrasena.inputType == (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
            if (isPasswordHidden) {
                etContrasena.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                btnTogglePassword.setImageResource(R.drawable.visibility_24)
            } else {
                etContrasena.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                btnTogglePassword.setImageResource(R.drawable.visibility_off_24)
            }
            etContrasena.setSelection(cursorPosition)
        }

        btnLogin.setOnClickListener {
            val inputUsuario = etUsuario.text.toString().trim()
            val inputContrasena = etContrasena.text.toString()

            etUsuario.error = null
            etContrasena.error = null
            var camposValidos = true
            if (inputUsuario.isEmpty()) { etUsuario.error = "Usuario vacío"; camposValidos = false }
            if (inputContrasena.isEmpty()) { etContrasena.error = "Contraseña vacía"; camposValidos = false }

            if (!camposValidos) return@setOnClickListener

            // ---- PASO: Autenticación local y navegación ----
            if (inputUsuario == DEFAULT_USERNAME && inputContrasena == DEFAULT_PASSWORD) {
                Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show()
                // Navegar a ChatActivity
                val intent = Intent(this, ChatActivity::class.java)
                startActivity(intent)
                finish() // Cierra MainActivity
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_LONG).show()
                etContrasena.setText("")
                etUsuario.requestFocus()
            }
            // ---- FIN PASO ----
        }

        // Lógica para el TextView de "Crear cuenta"
        val textoCrearCuenta = "¿No tienes cuenta? crea una"
        val spannableString = SpannableString(textoCrearCuenta)
        // ... (resto de la lógica de spannableString que ya tenías) ...
        val startIndex = textoCrearCuenta.indexOf("crea una")
        val endIndex = startIndex + "crea una".length

        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                val intent = Intent(this@MainActivity, RegisterActivity::class.java)
                startActivity(intent)
            }
        }
        spannableString.setSpan(clickableSpan, startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        tvCrearCuenta.text = spannableString
        tvCrearCuenta.movementMethod = LinkMovementMethod.getInstance()
    }
}