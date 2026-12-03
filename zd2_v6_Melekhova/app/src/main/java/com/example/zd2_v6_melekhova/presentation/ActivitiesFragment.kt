
package com.example.zd2_v6_melekhova.presentation

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.zd2_v6_melekhova.R

class ActivitiesFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_activities,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        loadActivities(view)
    }

    private fun loadActivities(view: View) {
        val listView = view.findViewById<ListView>(R.id.listActivities)
        val context = requireContext()

        Thread {
            val database = DatabaseHelper.getDatabase(context)
            val activities = database.activityDao().getActivities()

            requireActivity().runOnUiThread {
                if (!isAdded) return@runOnUiThread

                val adapter = object : ArrayAdapter<ActivityEntity>(
                    context,
                    android.R.layout.simple_list_item_1,
                    activities
                ) {
                    override fun getView(
                        position: Int,
                        convertView: View?,
                        parent: ViewGroup
                    ): View {
                        val itemView = super.getView(
                            position,
                            convertView,
                            parent
                        )

                        val textView = itemView.findViewById<TextView>(
                            android.R.id.text1
                        )

                        val activity = getItem(position)

                        textView.text = "${activity?.name}\n" +
                                "${activity?.category} • " +
                                "${activity?.duration} мин."

                        textView.setTextColor(Color.WHITE)
                        textView.textSize = 14f
                        textView.setPadding(12, 12, 12, 12)

                        return itemView
                    }
                }

                listView.adapter = adapter

                listView.setOnItemClickListener { _, _, position, _ ->
                    val selectedActivity = activities[position]

                    Thread {
                        database.activityDao().deleteActivity(
                            selectedActivity.id
                        )

                        val updatedActivities =
                            database.activityDao().getActivities()

                        val jsonArray = org.json.JSONArray()

                        for (item in updatedActivities) {
                            val jsonObject = org.json.JSONObject()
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

                        requireActivity().runOnUiThread {
                            if (!isAdded) return@runOnUiThread

                            Toast.makeText(
                                context,
                                "Занятие удалено",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadActivities(view)
                        }
                    }.start()
                }
            }
        }.start()
    }
}
