package com.example.loginybbddfirebase

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var etEmail_login: EditText
    private lateinit var etPassword_login: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnRegistrar: Button
    private lateinit var auth: FirebaseAuth

    private lateinit var btnOlvidar : Button

    @SuppressLint("MissingInflatedId", "SuspiciousIndentation")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        etEmail_login=findViewById(R.id.etEmail_login)
        etPassword_login=findViewById(R.id.etPass)
        btnLogin=findViewById(R.id.btnIniciarSesion)
        btnRegistrar=findViewById(R.id.btnRegistrar)
        btnOlvidar=findViewById(R.id.btnOlvidarpass)


        auth = FirebaseAuth.getInstance()


        btnLogin.setOnClickListener {
            val user = etEmail_login.text.toString().trim()
            val pass = etPassword_login.text.toString().trim()

            if(user.isEmpty() || pass.isEmpty()){
                Toast.makeText(this, "Completa los datos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            auth.signInWithEmailAndPassword(user, pass)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {

                        Toast.makeText(this, "Bienvenido", Toast.LENGTH_SHORT).show()
                        ToHome()
                    } else {

                        Toast.makeText(this, "ERROR AL INICIAR SESION", Toast.LENGTH_SHORT).show()
                    }
                }


        }

        btnRegistrar.setOnClickListener {
            val user = etEmail_login.text.toString().trim()
            val pass = etPassword_login.text.toString().trim()

            if(user.isEmpty() || pass.isEmpty()){
                Toast.makeText(this, "Completa los datos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            auth.createUserWithEmailAndPassword(user, pass)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {

                        Toast.makeText(this, "Usuario registrado", Toast.LENGTH_SHORT).show()
                    } else {

                        Toast.makeText(this, "ERROR AL INICIAR SESION", Toast.LENGTH_SHORT).show()
                    }
                }


        }

        btnOlvidar.setOnClickListener {
            val useremail = etEmail_login.text.toString().trim()

            if(useremail.isEmpty()){
                Toast.makeText(this, "Ingresa el correo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            auth.sendPasswordResetEmail(useremail).addOnCompleteListener {
                    task ->
                if(task.isSuccessful){
                    Toast.makeText(this,""+"Correo Enviado $useremail",Toast.LENGTH_SHORT).show()

                }
                else{
                    Toast.makeText(this,""+"Error ${task.exception?.message}",Toast.LENGTH_SHORT).show()
                }
            }


        }

    }
    private fun ToHome(){
        val u= FirebaseAuth.getInstance().currentUser
        val intent = Intent(this, HomeActivity::class.java).apply{
            putExtra("EXTRA_UID",u?.uid)
            putExtra("EXTRA_EMAIL",u?.email)
        }
        startActivity(intent)
        finish()
    }
}