package com.example.rectitrack.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "RectiTrack.db";
    private static final int DATABASE_VERSION = 5; // Versión 5 por la tabla de vínculos

    public static final String TABLE_USERS = "usuarios";
    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_ROL = "rol";

    public static final String TABLE_PRODUCTOS = "productos";
    public static final String COL_PROD_ID = "id";
    public static final String COL_PROD_CODIGO = "codigo";
    public static final String COL_PROD_MODELO = "modelo";
    public static final String COL_PROD_PIEZAS = "piezas";
    public static final String COL_PROD_TRABAJO = "trabajo";
    public static final String COL_PROD_EXPLICACION = "explicacion";
    public static final String COL_PROD_ESTADO = "estado";
    public static final String COL_PROD_FECHA = "fecha_ingreso";
    public static final String COL_PROD_PAPELERA = "en_papelera";
    public static final String COL_PROD_FECHA_BORRADO = "fecha_borrado";

    // Tabla para vincular clientes con motores
    public static final String TABLE_VINCULOS = "vinculos";
    public static final String COL_VINCULO_EMAIL = "email_cliente";
    public static final String COL_VINCULO_CODIGO = "codigo_motor";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOMBRE + " TEXT, " +
                COL_EMAIL + " TEXT, " +
                COL_PASSWORD + " TEXT, " +
                COL_ROL + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_PRODUCTOS + " (" +
                COL_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PROD_CODIGO + " TEXT, " +
                COL_PROD_MODELO + " TEXT, " +
                COL_PROD_PIEZAS + " TEXT, " +
                COL_PROD_TRABAJO + " TEXT, " +
                COL_PROD_EXPLICACION + " TEXT, " +
                COL_PROD_ESTADO + " TEXT, " +
                COL_PROD_FECHA + " TEXT, " +
                COL_PROD_PAPELERA + " INTEGER DEFAULT 0, " +
                COL_PROD_FECHA_BORRADO + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_VINCULOS + " (" +
                COL_VINCULO_EMAIL + " TEXT, " +
                COL_VINCULO_CODIGO + " TEXT)");

        // Datos de prueba
        db.execSQL("INSERT INTO usuarios (nombre, email, password, rol) VALUES ('Lizandro', 'admin@rectitrack.com', '123456', 'TALLER')");
        db.execSQL("INSERT INTO usuarios (nombre, email, password, rol) VALUES ('Paola', 'paola@test.com', '123456', 'CLIENTE')");
        db.execSQL("INSERT INTO productos (codigo, modelo, piezas, trabajo, explicacion, estado, fecha_ingreso, en_papelera) VALUES ('MTR-1001', 'Nissan 2.4L', 'Cabeza, cigüeñal', 'Cepillado y rectificación', 'Motor con desgaste severo', 'Entrada', '04/06/2026', 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VINCULOS);
        onCreate(db);
    }

    // --- MÉTODOS DE USUARIO ---
    public boolean registrarUsuario(String nombre, String email, String password, String rol) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOMBRE, nombre);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        values.put(COL_ROL, rol);
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public String validarLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String rol = null;
        Cursor cursor = db.rawQuery("SELECT " + COL_ROL + " FROM " + TABLE_USERS +
                " WHERE " + COL_EMAIL + "=? AND " + COL_PASSWORD + "=?", new String[]{email, password});
        if (cursor.moveToFirst()) {
            rol = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return rol;
    }

    // --- MÉTODOS DE MOTORES ---
    public boolean registrarProducto(String codigo, String modelo, String piezas, String trabajo, String explicacion, String estado, String fechaIngreso) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PROD_CODIGO, codigo);
        values.put(COL_PROD_MODELO, modelo);
        values.put(COL_PROD_PIEZAS, piezas);
        values.put(COL_PROD_TRABAJO, trabajo);
        values.put(COL_PROD_EXPLICACION, explicacion);
        values.put(COL_PROD_ESTADO, estado);
        values.put(COL_PROD_FECHA, fechaIngreso);
        values.put(COL_PROD_PAPELERA, 0);
        long result = db.insert(TABLE_PRODUCTOS, null, values);
        db.close();
        return result != -1;
    }

    public List<String> obtenerTodosLosMotores() {
        List<String> listaMotores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_PROD_CODIGO + ", " + COL_PROD_MODELO + ", " + COL_PROD_ESTADO +
                " FROM " + TABLE_PRODUCTOS + " WHERE " + COL_PROD_PAPELERA + " = 0", null);
        if (cursor.moveToFirst()) {
            do {
                listaMotores.add(cursor.getString(0) + " | " + cursor.getString(1) + " | Estado: " + cursor.getString(2));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return listaMotores;
    }

    public String buscarMotorPorCodigo(String codigo) {
        SQLiteDatabase db = this.getReadableDatabase();
        String infoMotor = null;
        Cursor cursor = db.rawQuery("SELECT " + COL_PROD_MODELO + ", " + COL_PROD_PIEZAS + ", " + COL_PROD_TRABAJO + ", " + COL_PROD_EXPLICACION + ", " + COL_PROD_ESTADO + ", " + COL_PROD_FECHA +
                " FROM " + TABLE_PRODUCTOS + " WHERE " + COL_PROD_CODIGO + "=? AND " + COL_PROD_PAPELERA + " = 0", new String[]{codigo});
        if (cursor.moveToFirst()) {
            infoMotor = "Modelo: " + cursor.getString(0) + "\nPiezas: " + cursor.getString(1) +
                    "\nTrabajo: " + cursor.getString(2) + "\nExplicación: " + cursor.getString(3) +
                    "\nEstado: " + cursor.getString(4) + "\nFecha de ingreso: " + cursor.getString(5);
        }
        cursor.close();
        db.close();
        return infoMotor;
    }

    public boolean moverAPapelera(String codigo, String fechaBorrado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PROD_PAPELERA, 1);
        values.put(COL_PROD_FECHA_BORRADO, fechaBorrado);
        int result = db.update(TABLE_PRODUCTOS, values, COL_PROD_CODIGO + "=?", new String[]{codigo});
        db.close();
        return result > 0;
    }

    public boolean restaurarMotor(String codigo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PROD_PAPELERA, 0);
        values.putNull(COL_PROD_FECHA_BORRADO);
        int result = db.update(TABLE_PRODUCTOS, values, COL_PROD_CODIGO + "=?", new String[]{codigo});
        db.close();
        return result > 0;
    }

    public List<String> obtenerMotoresPapelera() {
        List<String> listaMotores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_PROD_CODIGO + ", " + COL_PROD_MODELO +
                " FROM " + TABLE_PRODUCTOS + " WHERE " + COL_PROD_PAPELERA + " = 1", null);
        if (cursor.moveToFirst()) {
            do {
                listaMotores.add(cursor.getString(0) + " | " + cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return listaMotores;
    }

    // --- MÉTODOS DE VINCULACIÓN CLIENTE-MOTOR ---
    public boolean vincularMotorACliente(String email, String codigo) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_VINCULOS + " WHERE " + COL_VINCULO_EMAIL + "=? AND " + COL_VINCULO_CODIGO + "=?", new String[]{email, codigo});
        if (cursor.getCount() > 0) {
            cursor.close();
            db.close();
            return true;
        }
        cursor.close();

        ContentValues values = new ContentValues();
        values.put(COL_VINCULO_EMAIL, email);
        values.put(COL_VINCULO_CODIGO, codigo);
        long result = db.insert(TABLE_VINCULOS, null, values);
        db.close();
        return result != -1;
    }

    public List<String> obtenerMotoresDeCliente(String email) {
        List<String> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_VINCULO_CODIGO + " FROM " + TABLE_VINCULOS + " WHERE " + COL_VINCULO_EMAIL + "=?", new String[]{email});
        if (cursor.moveToFirst()) {
            do {
                lista.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public boolean desvincularMotor(String email, String codigo) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_VINCULOS, COL_VINCULO_EMAIL + "=? AND " + COL_VINCULO_CODIGO + "=?", new String[]{email, codigo});
        db.close();
        return result > 0;
    }
}