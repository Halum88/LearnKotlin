package com.example.learnkotlin

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etInput = view.findViewById<TextInputEditText>(R.id.etInput)
        val btnShowText = view.findViewById<MaterialButton>(R.id.btnShowText)
        val tvOutput = view.findViewById<TextView>(R.id.tvOutput)

        btnShowText.setOnClickListener {
            val inputText = etInput.text?.toString().orEmpty()
            tvOutput.text = getString(R.string.output_text, inputText)
        }
    }
}