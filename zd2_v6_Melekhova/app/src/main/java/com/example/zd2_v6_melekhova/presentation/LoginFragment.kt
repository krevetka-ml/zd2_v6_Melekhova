package com.example.zd2_v6_melekhova.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.zd2_v6_melekhova.R
import org.json.JSONObject

class LoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val login = view.findViewById<EditText>(R.id.editLogin)
        val password = view.findViewById<EditText>(R.id.editPassword)
        val button = view.findViewById<Button>(R.id.buttonLogin)

        button.setOnClickListener {
            val userLogin = login.text.toString().trim()
            val userPassword = password.text.toString()

            if (userLogin.isEmpty() || userPassword.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Заполните все поля",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val preferences = requireActivity()
                .getSharedPreferences("user_data", 0)

            val savedUser = preferences.getString("user", null)

            if (savedUser == null) {
                val user = JSONObject()
                user.put("login", userLogin)
                user.put("password", userPassword)

                preferences.edit()
                    .putString("user", user.toString())
                    .apply()
            } else {
                val user = JSONObject(savedUser)

                if (user.optString("login") != userLogin ||
                    user.optString("password") != userPassword
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Неверный логин или пароль",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
            }

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MenuFragment())
                .commit()
        }
    }
}
