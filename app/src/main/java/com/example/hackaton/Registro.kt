package com.example.hackaton // Reemplaza con tu paquete real

import android.content.Context
import android.content.Intent
import android.os.Bundle
// Quita AdapterView y View si ya no se usan directamente por el OnItemSelectedListener eliminado
// import android.view.View
// import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView // Para el error del Spinner o etiqueta
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var etUsuario: EditText
    private lateinit var etContrasena: EditText
    private lateinit var etConfirmarContrasena: EditText
    private lateinit var etNombreEmpresa: EditText // Campo añadido
    private lateinit var spinnerGiroEmpresa: Spinner
    private lateinit var etMercado: EditText
    private lateinit var etTecnologia: EditText
    private lateinit var etProveedores: EditText
    private lateinit var etCompetencia: EditText
    private lateinit var etMateriaPrima: EditText
    private lateinit var btnRegistrar: Button

    // Estas variables ya no son necesarias porque Materia Prima siempre es obligatoria
    // private var originalMateriaPrimaHint: CharSequence? = null
    // private var isMateriaPrimaOptional = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        // Inicializar vistas
        etUsuario = findViewById(R.id.etUsuario)
        etContrasena = findViewById(R.id.etContrasena)
        etConfirmarContrasena = findViewById(R.id.etConfirmarContrasena)
        etNombreEmpresa = findViewById(R.id.etNombreEmpresa) // Inicializar nuevo campo
        spinnerGiroEmpresa = findViewById(R.id.spinnerGiroEmpresa)
        etMercado = findViewById(R.id.etMercado)
        etTecnologia = findViewById(R.id.etTecnologia)
        etProveedores = findViewById(R.id.etProveedores)
        etCompetencia = findViewById(R.id.etCompetencia)
        etMateriaPrima = findViewById(R.id.etMateriaPrima) // El hint es fijo desde el XML
        btnRegistrar = findViewById(R.id.btnRegistrar)

        // Configurar el Spinner para Giro de la Empresa con las nuevas opciones
        ArrayAdapter.createFromResource(
            this,
            R.array.giro_empresa_options, // Tu array actualizado con 14+1 opciones en strings.xml
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerGiroEmpresa.adapter = adapter
        }

        // Se eliminó el OnItemSelectedListener que cambiaba la opcionalidad de Materia Prima

        btnRegistrar.setOnClickListener {
            // Obtener valores de todos los campos
            val usuario = etUsuario.text.toString().trim()
            val contrasena = etContrasena.text.toString()
            val confirmarContrasena = etConfirmarContrasena.text.toString()
            val nombreEmpresa = etNombreEmpresa.text.toString().trim() // Obtener valor
            val selectedGiro = spinnerGiroEmpresa.selectedItem.toString()
            val mercado = etMercado.text.toString().trim()
            val tecnologia = etTecnologia.text.toString().trim() // Opcional
            val proveedores = etProveedores.text.toString().trim()
            val competencia = etCompetencia.text.toString().trim() // Opcional
            val materiaPrima = etMateriaPrima.text.toString().trim() // Ahora siempre obligatorio

            // Limpiar errores previos
            etUsuario.error = null
            etContrasena.error = null
            etConfirmarContrasena.error = null
            etNombreEmpresa.error = null // Limpiar error del nuevo campo
            (findViewById<TextView>(R.id.tvLabelGiroEmpresa) as? TextView)?.error = null // Para la etiqueta del spinner
            etMercado.error = null
            etProveedores.error = null
            etMateriaPrima.error = null // Limpiar error

            var validacionExitosa = true

            // Validaciones actualizadas
            if (usuario.isEmpty()) { etUsuario.error = "Usuario no puede estar vacío"; validacionExitosa = false }
            if (contrasena.isEmpty()) { etContrasena.error = "Contraseña no puede estar vacía"; validacionExitosa = false }
            if (confirmarContrasena.isEmpty()) { etConfirmarContrasena.error = "Confirmar contraseña no puede estar vacío"; validacionExitosa = false }

            // Validación para el nuevo campo obligatorio "Nombre de la Empresa"
            if (nombreEmpresa.isEmpty()) { etNombreEmpresa.error = "Nombre de la empresa no puede estar vacío"; validacionExitosa = false }

            // Validación del Spinner (asegurar que no sea el prompt inicial)
            if (spinnerGiroEmpresa.selectedItemPosition == 0 && spinnerGiroEmpresa.adapter.count > 0) {
                Toast.makeText(this, "Por favor, selecciona un Giro de Empresa", Toast.LENGTH_LONG).show()
                // Podrías intentar marcar error en la etiqueta del Spinner si lo deseas:
                // (findViewById<TextView>(R.id.tvLabelGiroEmpresa)).error = "Requerido"
                validacionExitosa = false
            }
            if (mercado.isEmpty()) { etMercado.error = "Mercado no puede estar vacío"; validacionExitosa = false }
            if (proveedores.isEmpty()) { etProveedores.error = "Proveedores no puede estar vacío"; validacionExitosa = false }

            // Validación de Materia Prima (ahora siempre obligatoria)
            if (materiaPrima.isEmpty()) {
                etMateriaPrima.error = "Materia Prima no puede estar vacía"
                validacionExitosa = false
            }
            // Los campos opcionales (tecnologia, competencia) no se validan si están vacíos.

            if (!validacionExitosa) {
                Toast.makeText(this, "Por favor, revisa los campos marcados", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (contrasena != confirmarContrasena) {
                etConfirmarContrasena.error = "Las contraseñas no coinciden"
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Guardar datos en SharedPreferences (incluyendo el nuevo campo "nombre_empresa_profile")
            val sharedPreferences = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
            with(sharedPreferences.edit()) {
                putString("login_username", usuario)
                putString("login_password", contrasena) // ¡Advertencia de seguridad para contraseñas en texto plano!

                putString("username_profile", usuario) // Puede ser el mismo que login_username o diferente si tu lógica lo requiere
                putString("nombre_empresa_profile", nombreEmpresa) // Guardar nombre de la empresa
                putString("giro_empresa_profile", selectedGiro)
                putString("mercado_profile", mercado)
                putString("tecnologia_profile", tecnologia) // Se guarda aunque esté vacío (si es opcional)
                putString("proveedores_profile", proveedores)
                putString("competencia_profile", competencia) // Se guarda aunque esté vacío (si es opcional)
                putString("materia_prima_profile", materiaPrima) // Se guarda y ahora se espera que no esté vacío
                apply()
            }

            // Actualizar credenciales para el login local en MainActivity
            MainActivity.DEFAULT_USERNAME = usuario
            MainActivity.DEFAULT_PASSWORD = contrasena

            Toast.makeText(this, "Registro exitoso. Datos y credenciales actualizadas.", Toast.LENGTH_LONG).show()

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}