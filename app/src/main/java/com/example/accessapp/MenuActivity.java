package com.example.accessapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MenuActivity extends AppCompatActivity {

    TextView tvBienvenida, tvTotalUsuarios, tvEmailActual;
    Button btnVerUsuarios, btnBuscarUsuario, btnActualizarPerfil, btnEliminarUsuario, btnCerrarSesion;
    DatabaseHelper db;
    String userEmail, userNombre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("user_email");
        userNombre = getIntent().getStringExtra("user_nombre");

        tvBienvenida = findViewById(R.id.tvBienvenida);
        tvTotalUsuarios = findViewById(R.id.tvTotalUsuarios);
        tvEmailActual = findViewById(R.id.tvEmailActual);
        btnVerUsuarios = findViewById(R.id.btnVerUsuarios);
        btnBuscarUsuario = findViewById(R.id.btnBuscarUsuario);
        btnActualizarPerfil = findViewById(R.id.btnActualizarPerfil);
        btnEliminarUsuario = findViewById(R.id.btnEliminarUsuario);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        tvBienvenida.setText("¡Bienvenido " + userNombre + "!");
        tvEmailActual.setText("Sesión: " + userEmail);
        actualizarContador();

        btnVerUsuarios.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarTodosLosUsuarios();
            }
        });

        btnBuscarUsuario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buscarUsuario();
            }
        });

        btnActualizarPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarPerfil();
            }
        });

        btnEliminarUsuario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eliminarUsuario();
            }
        });

        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void actualizarContador() {
        int total = db.getUserCount();
        tvTotalUsuarios.setText("Total usuarios: " + total);
    }

    private void mostrarTodosLosUsuarios() {
        List<User> users = db.getAllUsers();
        StringBuilder message = new StringBuilder();
        if (users.isEmpty()) {
            message.append("No hay usuarios registrados");
        } else {
            for (User user : users) {
                message.append("ID: ").append(user.getId()).append("\n");
                message.append("Nombre: ").append(user.getNombre()).append("\n");
                message.append("Email: ").append(user.getEmail()).append("\n");
                message.append("-------------------\n");
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("Lista de Usuarios")
                .setMessage(message.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void buscarUsuario() {
        final EditText input = new EditText(this);
        input.setHint("Ingresa el email a buscar");
        new AlertDialog.Builder(this)
                .setTitle("Buscar Usuario")
                .setView(input)
                .setPositiveButton("Buscar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String email = input.getText().toString().trim();
                        if (email.isEmpty()) {
                            Toast.makeText(MenuActivity.this, "Ingresa un email", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        User user = db.getUser(email);
                        if (user != null) {
                            String message = "ID: " + user.getId() + "\n" +
                                    "Nombre: " + user.getNombre() + "\n" +
                                    "Email: " + user.getEmail();
                            new AlertDialog.Builder(MenuActivity.this)
                                    .setTitle("Usuario Encontrado")
                                    .setMessage(message)
                                    .setPositiveButton("OK", null)
                                    .show();
                        } else {
                            Toast.makeText(MenuActivity.this, "Usuario no encontrado", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarPerfil() {
        User currentUser = db.getUser(userEmail);
        final EditText inputNombre = new EditText(this);
        inputNombre.setHint("Nuevo nombre");
        inputNombre.setText(currentUser.getNombre());
        final EditText inputPassword = new EditText(this);
        inputPassword.setHint("Nueva contraseña");
        inputPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        layout.addView(inputNombre);
        layout.addView(inputPassword);
        new AlertDialog.Builder(this)
                .setTitle("Actualizar Mi Perfil")
                .setView(layout)
                .setPositiveButton("Actualizar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nuevoNombre = inputNombre.getText().toString().trim();
                        String nuevaPassword = inputPassword.getText().toString().trim();
                        if (nuevoNombre.isEmpty()) {
                            Toast.makeText(MenuActivity.this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        User updatedUser = new User(
                                currentUser.getId(),
                                nuevoNombre,
                                currentUser.getEmail(),
                                nuevaPassword.isEmpty() ? currentUser.getPassword() : nuevaPassword
                        );
                        if (db.updateUser(updatedUser)) {
                            Toast.makeText(MenuActivity.this, "Perfil actualizado", Toast.LENGTH_SHORT).show();
                            userNombre = nuevoNombre;
                            tvBienvenida.setText("¡Bienvenido " + userNombre + "!");
                        } else {
                            Toast.makeText(MenuActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarUsuario() {
        final EditText input = new EditText(this);
        input.setHint("ID del usuario a eliminar");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Usuario")
                .setMessage("ADVERTENCIA: Acción irreversible")
                .setView(input)
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String idStr = input.getText().toString().trim();
                        if (idStr.isEmpty()) {
                            Toast.makeText(MenuActivity.this, "Ingresa un ID", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        int id = Integer.parseInt(idStr);
                        if (db.deleteUser(id)) {
                            Toast.makeText(MenuActivity.this, "Usuario eliminado", Toast.LENGTH_SHORT).show();
                            actualizarContador();
                        } else {
                            Toast.makeText(MenuActivity.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}