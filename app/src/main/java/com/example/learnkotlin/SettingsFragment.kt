package com.example.learnkotlin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.learnkotlin.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences(ProfileFragment.PREFS_NAME, Context.MODE_PRIVATE)
        val isCompleted = prefs.getBoolean(ProfileFragment.KEY_QUIZ_COMPLETED, false)

        if (isCompleted) {
            val score = prefs.getInt(ProfileFragment.KEY_QUIZ_SCORE, 0)
            val total = prefs.getInt(ProfileFragment.KEY_QUIZ_TOTAL, 0)
            binding.tvQuizCompletedInfo.text = getString(R.string.quiz_result_format, score, total)
        } else {
            binding.tvQuizCompletedInfo.text = getString(R.string.quiz_completed_info)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}