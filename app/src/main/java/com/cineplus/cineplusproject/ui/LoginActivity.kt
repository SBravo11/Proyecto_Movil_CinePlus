package com.cineplus.cineplusproject.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cineplus.cineplusproject.databinding.ActivityLoginBinding
import com.cineplus.cineplusproject.repository.AutenticacionRepository
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        checkExistingSession()
    }

    private fun setupListeners() {
        // Botón Iniciar Sesión
        binding.btnIniciarSesion.setOnClickListener {
            val email = binding.etCorreo.text.toString().trim()
            val password = binding.etClave.text.toString().trim()

            if (validateInputs(email, password)) {
                login(email, password)
            }
        }
/*
        // Botón Registrar
        binding.btnRegistrar.setOnClickListener {
            val email = binding.etCorreo.text.toString().trim()
            val password = binding.etClave.text.toString().trim()

            if (validateInputs(email, password)) {
                register(email, password)
            }
        }*/
    }

    private fun validateInputs(email: String, password: String): Boolean {
        // Limpiar errores previos
        binding.tilCorreo.error = null
        binding.tilClave.error = null

        // Validar email vacío
        if (email.isEmpty()) {
            binding.tilCorreo.error = "El correo es requerido"
            binding.etCorreo.requestFocus()
            return false
        }

        // Validar formato de email
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilCorreo.error = "Ingresa un correo válido"
            binding.etCorreo.requestFocus()
            return false
        }
        // Validar contraseña vacía

        if (password.isEmpty()) {
            binding.tilClave.error = "La contraseña es requerida"
            binding.etClave.requestFocus()
            return false
        }

        // Validar longitud mínima de contraseña
        if (password.length < 6) {
            binding.tilClave.error = "La contraseña debe tener al menos 6 caracteres"
            binding.etClave.requestFocus()
            return false
        }

        return true
    }

    private fun login(email: String, password: String) {
        // Mostrar loading
        setLoadingState(true)

        lifecycleScope.launch {
            val result = AutenticacionRepository.iniciarSesion(email, password)

            // Ocultar loading
            setLoadingState(false)

            result.onSuccess { session ->
                // Login exitoso
                Toast.makeText(
                    this@LoginActivity,
                    "Bienvenido ${session.user?.email}",
                    Toast.LENGTH_SHORT
                ).show()

                // Navegar a MainActivity
                irAMain()
            }.onFailure { error ->
                // Manejar errores específicos
                val errorMessage = when {
                    error.message?.contains("Invalid login credentials") == true ->
                        "Credenciales incorrectas"
                    error.message?.contains("Email not confirmed") == true ->
                        "Confirma tu correo antes de iniciar sesión"
                    error.message?.contains("network") == true ->
                        "Error de conexión. Verifica tu internet"
                    else -> "Error al iniciar sesión: ${error.message}"
                }

                Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
/*
    private fun register(email: String, password: String) {
        // Mostrar loading
        setLoadingState(true)

        lifecycleScope.launch {
            val result = AutenticacionRepository.register(email, password)

            // Ocultar loading
            setLoadingState(false)

            result.onSuccess {
                Toast.makeText(
                    this@LoginActivity,
                    "Registro exitoso. Revisa tu correo para confirmar tu cuenta",
                    Toast.LENGTH_LONG
                ).show()

                // Limpiar campos
                binding.etCorreo.text?.clear()
                binding.etClave.text?.clear()
            }.onFailure { error ->
                val errorMessage = when {
                    error.message?.contains("already registered") == true ->
                        "Este correo ya está registrado"
                    error.message?.contains("Password should be at least") == true ->
                        "La contraseña debe tener al menos 6 caracteres"
                    error.message?.contains("network") == true ->
                        "Error de conexión. Verifica tu internet"
                    else -> "Error al registrar: ${error.message}"
                }

                Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
*/
    private fun checkExistingSession() {
        // Verificar si ya hay una sesión activa
        val currentSession = AutenticacionRepository.obtenerSesionActual()
        if (currentSession != null) {
            // Ya hay sesión, ir directamente a Main
            irAMain()
        }
    }

    private fun irAMain() {
        val intent = Intent(this, MainActivity::class.java)
        // Limpiar el stack de actividades para que no pueda volver al login con back
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setLoadingState(isLoading: Boolean) {
        // Deshabilitar/habilitar inputs
        binding.etCorreo.isEnabled = !isLoading
        binding.etClave.isEnabled = !isLoading
        binding.btnIniciarSesion.isEnabled = !isLoading
        binding.btnRegistrar.isEnabled = !isLoading

        // Cambiar texto del botón de login
        binding.btnIniciarSesion.text = if (isLoading) "Cargando..." else "Entrar"

    }
}