package com.example.rectitrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rectitrack.data.DatabaseHelper;

public class RegistroActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private FirebaseSync firebaseSync; // Variable para sincronizar con la nube
    private EditText etNombre, etEmail, etPassword;
    private Button btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        // Inicializamos las herramientas
        dbHelper = new DatabaseHelper(this);
        firebaseSync = new FirebaseSync(); // Inicializamos Firebase

        // Enlazamos las variables con los IDs del XML
        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmailRegistro);
        etPassword = findViewById(R.id.etPasswordRegistro);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Validación
            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Guardar en SQLite (Local) - Por defecto se registran como CLIENTE
            boolean exito = dbHelper.registrarUsuario(nombre, email, password, "CLIENTE");

            if (exito) {
                // 2. Guardar en Firestore (Nube)
                firebaseSync.subirUsuario(nombre, email, "CLIENTE");

                Toast.makeText(this, "¡Usuario registrado con éxito!", Toast.LENGTH_SHORT).show();
                finish(); // Cierra esta pantalla y regresa al Login
            } else {
                Toast.makeText(this, "Error al registrar. Intenta de nuevo.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}