package com.example.rectitrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rectitrack.data.DatabaseHelper;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etEmail, etPassword;
    private Button btnLogin, btnIrARegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnIrARegistro = findViewById(R.id.btnIrARegistro);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Llena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            String rol = dbHelper.validarLogin(email, password);

            if (rol != null) {
                // GUARDAMOS LA SESIÓN DEL USUARIO
                SharedPreferences prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE);
                prefs.edit().putString("email_logueado", email).apply();

                Toast.makeText(MainActivity.this, "Bienvenido", Toast.LENGTH_SHORT).show();

                if (rol.equals("TALLER")) {
                    startActivity(new Intent(MainActivity.this, PanelTallerActivity.class));
                } else {
                    startActivity(new Intent(MainActivity.this, PanelClienteActivity.class));
                }
                finish();
            } else {
                Toast.makeText(MainActivity.this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
            }
        });

        btnIrARegistro.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, RegistroActivity.class));
        });
    }
}