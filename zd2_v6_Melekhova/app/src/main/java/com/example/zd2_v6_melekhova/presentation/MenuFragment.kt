package com.example.zd2_v6_melekhova.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.zd2_v6_melekhova.R
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MenuFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val textQuote = view.findViewById<TextView>(R.id.textQuote)
        val buttonAdd = view.findViewById<ImageButton>(R.id.buttonAdd)
        val buttonActivities = view.findViewById<ImageButton>(R.id.buttonActivities)

        textQuote.text = "Загружаем цитату..."

        Thread {
            try {
                val connection = URL(
                    "https://dummyjson.com/quotes/random"
                ).openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                connection.disconnect()

                val json = JSONObject(response)
                val quote = json.getString("quote")
                val author = json.getString("author")

                if (isAdded) {
                    requireActivity().runOnUiThread {
                        textQuote.text = "$quote\n\n— $author"
                    }
                }
            } catch (e: Exception) {
                if (isAdded) {
                    requireActivity().runOnUiThread {
                        textQuote.text = "Не удалось загрузить цитату."
                    }
                }
            }
        }.start()

        buttonAdd.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddActivityFragment())
                .addToBackStack(null)
                .commit()
        }

        buttonActivities.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ActivitiesFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
