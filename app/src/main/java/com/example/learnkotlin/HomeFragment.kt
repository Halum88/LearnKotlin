package com.example.learnkotlin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import com.example.learnkotlin.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val savedLogin = prefs.getString(KEY_LOGIN, "")
        val savedPassword = prefs.getString(KEY_PASSWORD, "")

        binding.etLogin.setText(savedLogin)
        binding.etPassword.setText(savedPassword)

        binding.btnSave.setOnClickListener {
            val login = binding.etLogin.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString()?.trim().orEmpty()

            prefs.edit {
                putString(KEY_LOGIN, login)
                putString(KEY_PASSWORD, password)
            }

            binding.tvStatus.text = getString(R.string.status_saved)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val PREFS_NAME = "user_prefs"
        private const val KEY_LOGIN = "saved_login"
        private const val KEY_PASSWORD = "saved_password"
    }
}