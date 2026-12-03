
package com.example.zd2_v6_melekhova.presentation

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.zd2_v6_melekhova.R
import org.json.JSONArray
import org.json.JSONObject

class AddActivityFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_add_activity,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val name = view.findViewById<EditText>(R.id.editActivityName)
        val duration = view.findViewById<EditText>(R.id.editDuration)
        val category = view.findViewById<Spinner>(R.id.spinnerCategory)

        val adapter = object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listOf("Развитие", "Релакс")
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val spinnerView = super.getView(
                    position,
                    convertView,
                    parent
                )
                (spinnerView as TextView).setTextColor(Color.WHITE)
                return spinnerView
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val spinnerView = super.getDropDownView(
                    position,
                    convertView,
                    parent
                )
                (spinnerView as TextView).setTextColor(Color.WHITE)
                spinnerView.setBackgroundColor(Color.rgb(21, 32, 54))
                return spinnerView
            }
        }

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        category.adapter = adapter

        view.findViewById<Button>(R.id.buttonSaveActivity)
            .setOnClickListener {
                val activityName = name.text.toString().trim()
                val activityDuration = duration.text.toString().trim()

                if (activityName.isEmpty() || activityDuration.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Заполните все поля",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val minutes = activityDuration.toIntOrNull()

                if (minutes == null || minutes <= 0) {
                    Toast.makeText(
                        requireContext(),
                        "Введите корректную длительность",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val context = requireContext()
                val activity = requireActivity()
                val selectedCategory = category.selectedItem.toString()

                Thread {
                    val database = DatabaseHelper.getDatabase(context)

                    database.activityDao().addActivity(
                        ActivityEntity(
                            name = activityName,
                            category = selectedCategory,
                            duration = minutes
                        )
                    )

                    val activities = database.activityDao().getActivities()
                    val jsonArray = JSONArray()

                    for (item in activities) {
                        val jsonObject = JSONObject()
                        jsonObject.put("id", item.id)
                        jsonObject.put("name", item.name)
                        jsonObject.put("category", item.category)
                        jsonObject.put("duration", item.duration)
                        jsonArray.put(jsonObject)
                    }

                    context.getSharedPreferences(
                        "user_data",
                        android.content.Context.MODE_PRIVATE
                    ).edit()
                        .putString("activities", jsonArray.toString())
                        .apply()

                    activity.runOnUiThread {
                        if (isAdded) {
                            Toast.makeText(
                                context,
                                "Занятие сохранено",
                                Toast.LENGTH_SHORT
                            ).show()

                            parentFragmentManager.popBackStack()
                        }
                    }
                }.start()
            }
    }
}
