package com.example.radar

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.SharedPreferences
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class RegisterActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val tienesCuenta: TextView = findViewById(R.id.sinCuenta)
        tienesCuenta.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        sharedPreferences = getSharedPreferences("datos", MODE_PRIVATE)
        setupOnClickListeners()
    }

    private fun setupOnClickListeners() {
        val etNombres = findViewById<EditText>(R.id.nombre)
        val etApellidos = findViewById<EditText>(R.id.apellido)
        val etTelefono = findViewById<EditText>(R.id.telefono)
        val etCorreo = findViewById<EditText>(R.id.correo)
        val etPass = findViewById<EditText>(R.id.campoContraseña)
        val etPass2 = findViewById<EditText>(R.id.campoRecuperarContraseña)
        val cbAceptar = findViewById<CheckBox>(R.id.aceptar)
        val btnRegistro = findViewById<Button>(R.id.registrate)

        btnRegistro.setOnClickListener {
            val nombres = etNombres.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val pass = etPass.text.toString()
            val pass2 = etPass2.text.toString()

            // Limpia errores previos visuales
            clearErrors(etNombres, etApellidos, etTelefono, etCorreo, etPass, etPass2)

            if (validarCampos(
                    nombres = nombres,
                    apellidos = apellidos,
                    telefono = telefono,
                    correo = correo,
                    pass = pass,
                    pass2 = pass2,
                    acepto = cbAceptar.isChecked,
                    etNombres = etNombres,
                    etApellidos = etApellidos,
                    etTelefono = etTelefono,
                    etCorreo = etCorreo,
                    etPass = etPass,
                    etPass2 = etPass2
                )
            ) {
                guardarDatos(nombres, apellidos, telefono, correo)
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }

    private fun clearErrors(vararg ets: EditText) {
        ets.forEach { it.error = null }
    }

    /**
     * Valida:
     * - Nombre/Apellido: sólo letras y espacios, mínimo 2 caracteres.
     * - Teléfono: exactamente 10 dígitos (ajusta si necesitas otro formato).
     * - Correo: patrón de email válido.
     * - Contraseña: >= 8, con mayúscula, minúscula, dígito, caracter especial, sin espacios.
     * - Confirmación: coincide con contraseña.
     * - Check de términos: requerido.
     */
    private fun validarCampos(
        nombres: String,
        apellidos: String,
        telefono: String,
        correo: String,
        pass: String,
        pass2: String,
        acepto: Boolean,
        etNombres: EditText,
        etApellidos: EditText,
        etTelefono: EditText,
        etCorreo: EditText,
        etPass: EditText,
        etPass2: EditText
    ): Boolean {

        // Nombre/Apellido
        val regexNombre = Regex("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]{2,}$")
        if (!regexNombre.matches(nombres)) {
            etNombres.error = "Ingresa un nombre válido (solo letras y espacios, mínimo 2)."
            etNombres.requestFocus()
            return false
        }
        if (!regexNombre.matches(apellidos)) {
            etApellidos.error = "Ingresa un apellido válido (solo letras y espacios, mínimo 2)."
            etApellidos.requestFocus()
            return false
        }

        // Teléfono: 10 dígitos (para Colombia suele ser 10). Ajusta si necesitas otro.
        val regexTel = Regex("^\\d{10}$")
        if (!regexTel.matches(telefono)) {
            etTelefono.error = "Teléfono inválido. Debe tener 10 dígitos."
            etTelefono.requestFocus()
            return false
        }

        // Correo
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error = "Correo electrónico inválido."
            etCorreo.requestFocus()
            return false
        }

        // Contraseña (fuerte)
        val tieneLongitud = pass.length >= 8
        val tieneMayus = pass.any { it.isUpperCase() }
        val tieneMinus = pass.any { it.isLowerCase() }
        val tieneDigito = pass.any { it.isDigit() }
        val tieneEspecial = pass.any { !it.isLetterOrDigit() }
        val sinEspacios = !pass.any { it.isWhitespace() }

        if (!(tieneLongitud && tieneMayus && tieneMinus && tieneDigito && tieneEspecial && sinEspacios)) {
            etPass.error = "La contraseña debe tener mínimo 8 caracteres, mayúscula, minúscula, número y símbolo, sin espacios."
            etPass.requestFocus()
            return false
        }

        // Confirmación
        if (pass2.isEmpty()) {
            etPass2.error = "Confirma tu contraseña."
            etPass2.requestFocus()
            return false
        }
        if (pass != pass2) {
            etPass2.error = "Las contraseñas no coinciden."
            etPass2.requestFocus()
            return false
        }

        // Términos
        if (!acepto) {
            Toast.makeText(this, "Debes aceptar los términos y condiciones.", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun guardarDatos(nombres: String, apellidos: String, telefono: String, correo: String) {
        val editor = sharedPreferences.edit()
        editor.putString("nombre", nombres)
        editor.putString("apellido", apellidos)
        editor.putString("telefono", telefono)
        editor.putString("correo", correo)
        editor.apply() // ¡Importante! Persistir cambios
    }
}
