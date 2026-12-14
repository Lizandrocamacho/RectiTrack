package com.example.rectitrack;

import android.util.Log;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class FirebaseSync {

    private static final String TAG = "FirebaseSync";
    private FirebaseFirestore db;

    public FirebaseSync() {
        // Inicializamos la base de datos de Firestore
        db = FirebaseFirestore.getInstance();
    }

    // Método para subir un motor a la nube
    public void subirMotor(String codigo, String modelo, String piezas, String trabajo, String explicacion, String estado, String fecha) {
        Map<String, Object> motor = new HashMap<>();
        motor.put("codigo", codigo);
        motor.put("modelo", modelo);
        motor.put("piezas", piezas);
        motor.put("trabajo", trabajo);
        motor.put("explicacion", explicacion);
        motor.put("estado", estado);
        motor.put("fecha_ingreso", fecha);

        // Guardamos el documento en la colección "motores" usando el código como ID
        db.collection("motores").document(codigo)
                .set(motor)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Motor subido a la nube con éxito: " + codigo))
                .addOnFailureListener(e -> Log.w(TAG, "Error al subir el motor a la nube", e));
    }

    // Método para subir un usuario a la nube
    public void subirUsuario(String nombre, String email, String rol) {
        Map<String, Object> usuario = new HashMap<>();
        usuario.put("nombre", nombre);
        usuario.put("email", email);
        usuario.put("rol", rol);

        db.collection("usuarios").document(email)
                .set(usuario)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Usuario subido a la nube: " + email))
                .addOnFailureListener(e -> Log.w(TAG, "Error al subir usuario", e));
    }
}