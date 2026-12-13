package com.example.learnkotlin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.edit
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
        val total = prefs.getInt(ProfileFragment.KEY_QUIZ_TOTAL, 5)
        val score = if (QuizProgress.calculateScore() > 0 || isCompleted) {
            QuizProgress.calculateScore().takeIf { it > 0 } ?: prefs.getInt(ProfileFragment.KEY_QUIZ_SCORE, 0)
        } else {
            0
        }

        if (isCompleted || score > 0) {
            val finale = QuizProgress.getFinale()
            binding.tvSettingsTitle.text = finale.levelTitle
            binding.tvQuizCompletedInfo.text =
                "${finale.congratulations}\n\nБаллы: $score из $total (${finale.scoreRangeLabel})"
        } else {
            binding.tvSettingsTitle.text = getString(R.string.title_settings)
            binding.tvQuizCompletedInfo.text = getString(R.string.quiz_completed_info)
        }

        binding.btnRestartQuiz.setOnClickListener {
            QuizProgress.restartFromSecondScreen()
            prefs.edit {
                putInt(ProfileFragment.KEY_QUIZ_SCORE, 0)
                putBoolean(ProfileFragment.KEY_QUIZ_COMPLETED, false)
            }
            (activity as? MainActivity)?.selectTab(R.id.nav_profile)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}