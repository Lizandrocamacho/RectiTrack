package com.example.rectitrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rectitrack.data.DatabaseHelper;

public class AltaProductoActivity extends AppCompatActivity {

    private EditText etModeloMotor, etPiezasTrabajo, etTrabajoRealizar, etExplicacion, etFechaEntrada;
    private Button btnGuardarMotor;
    private DatabaseHelper dbHelper;
    private FirebaseSync firebaseSync; // Variable para sincronizar con la nube

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alta_producto);

        // Inicializamos las herramientas
        dbHelper = new DatabaseHelper(this);
        firebaseSync = new FirebaseSync(); // Inicializamos Firebase

        // Enlazamos los campos del XML
        etModeloMotor = findViewById(R.id.etModeloMotor);
        etPiezasTrabajo = findViewById(R.id.etPiezasTrabajo);
        etTrabajoRealizar = findViewById(R.id.etTrabajoRealizar);
        etExplicacion = findViewById(R.id.etExplicacion);
        etFechaEntrada = findViewById(R.id.etFechaEntrada);
        btnGuardarMotor = findViewById(R.id.btnGuardarMotor);

        btnGuardarMotor.setOnClickListener(v -> {
            // Obtenemos los datos de los campos
            String modelo = etModeloMotor.getText().toString().trim();
            String piezas = etPiezasTrabajo.getText().toString().trim();
            String trabajo = etTrabajoRealizar.getText().toString().trim();
            String explicacion = etExplicacion.getText().toString().trim();
            String fechaManual = etFechaEntrada.getText().toString().trim();

            // Validación
            if (modelo.isEmpty() || piezas.isEmpty() || trabajo.isEmpty()) {
                Toast.makeText(this, "Llena los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            // Si la fecha está vacía, tomamos la fecha actual del sistema
            String fechaActual = fechaManual.isEmpty() ?
                    new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(new java.util.Date()) :
                    fechaManual;

            // Generamos un ID único para el motor
            String idProducto = "MTR-" + (System.currentTimeMillis() % 10000);

            // 1. Guardamos en SQLite (Local)
            boolean exito = dbHelper.registrarProducto(idProducto, modelo, piezas, trabajo, explicacion, "Entrada", fechaActual);

            if (exito) {
                // 2. Guardamos en Firestore (Nube)
                firebaseSync.subirMotor(idProducto, modelo, piezas, trabajo, explicacion, "Entrada", fechaActual);

                Toast.makeText(this, "¡Motor guardado en local y en la nube!\nID: " + idProducto, Toast.LENGTH_LONG).show();
                finish(); // Cerramos la pantalla y volvemos al panel
            } else {
                Toast.makeText(this, "Error al guardar en local", Toast.LENGTH_SHORT).show();
            }
        });
    }
}