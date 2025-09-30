package com.example.accessapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etNombre, etEmail, etPassword1, etPassword2;
    Button btnRegistrarse;
    TextView tvVolverLogin;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword1 = findViewById(R.id.etPassword1);
        etPassword2 = findViewById(R.id.etPassword2);
        btnRegistrarse = findViewById(R.id.btnRegistrarse);
        tvVolverLogin = findViewById(R.id.tvVolverLogin);

        btnRegistrarse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre = etNombre.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String password1 = etPassword1.getText().toString().trim();
                String password2 = etPassword2.getText().toString().trim();

                if (nombre.isEmpty()) {
                    etNombre.setError("Ingresa tu nombre");
                    etNombre.requestFocus();
                    return;
                }

                if (email.isEmpty()) {
                    etEmail.setError("Ingresa tu email");
                    etEmail.requestFocus();
                    return;
                }

                if (password1.isEmpty()) {
                    etPassword1.setError("Ingresa una contraseña");
                    etPassword1.requestFocus();
                    return;
                }

                if (password2.isEmpty()) {
                    etPassword2.setError("Confirma tu contraseña");
                    etPassword2.requestFocus();
                    return;
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError("Email inválido");
                    etEmail.requestFocus();
                    return;
                }

                if (password1.length() < 6) {
                    etPassword1.setError("Mínimo 6 caracteres");
                    etPassword1.requestFocus();
                    return;
                }

                if (!password1.equals(password2)) {
                    etPassword2.setError("Las contraseñas no coinciden");
                    etPassword2.requestFocus();
                    return;
                }

                if (db.checkEmailExists(email)) {
                    etEmail.setError("Este email ya está registrado");
                    etEmail.requestFocus();
                    return;
                }

                User newUser = new User(nombre, email, password1);
                boolean success = db.addUser(newUser);

                if (success) {
                    Toast.makeText(RegisterActivity.this, "¡Registro exitoso! Ya puedes iniciar sesión", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Error al registrar usuario", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvVolverLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}