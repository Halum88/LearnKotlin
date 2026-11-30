package com.example.learnkotlin

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvGreeting = view.findViewById<TextView>(R.id.tvGreeting)
        val btnAction = view.findViewById<Button>(R.id.btnAction)

        var counter = 0
        btnAction.setOnClickListener {
            counter++
            tvGreeting.text = getString(R.string.click_counter, counter)
        }
    }
}