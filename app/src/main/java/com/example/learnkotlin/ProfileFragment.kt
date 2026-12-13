package com.example.learnkotlin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import com.example.learnkotlin.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: QuizDbHelper
    private var questions: List<Question> = emptyList()
    private var currentIndex = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = QuizDbHelper(requireContext())
        questions = dbHelper.getAllQuestions()
        QuizProgress.initQuestions(questions)

        currentIndex = 0
        if (questions.isNotEmpty()) {
            displayQuestion(currentIndex)
        }

        binding.btnNext.setOnClickListener {
            val checkedId = binding.rgOptions.checkedRadioButtonId
            if (checkedId == -1) {
                Toast.makeText(requireContext(), getString(R.string.toast_select_answer), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedIndex = when (checkedId) {
                R.id.rbOptionA -> 0
                R.id.rbOptionB -> 1
                R.id.rbOptionC -> 2
                R.id.rbOptionD -> 3
                else -> -1
            }

            val currentQuestion = questions[currentIndex]
            QuizProgress.recordAnswer(currentQuestion, selectedIndex)

            currentIndex++
            if (currentIndex < questions.size) {
                displayQuestion(currentIndex)
            } else {
                val score = QuizProgress.calculateScore()
                val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                prefs.edit {
                    putInt(KEY_QUIZ_SCORE, score)
                    putInt(KEY_QUIZ_TOTAL, questions.size)
                    putBoolean(KEY_QUIZ_COMPLETED, true)
                }

                (activity as? MainActivity)?.selectTab(R.id.nav_settings)
            }
        }
    }

    private fun displayQuestion(index: Int) {
        val q = questions[index]
        binding.tvProgress.text = getString(R.string.progress_format, index + 1, questions.size)
        binding.tvQuestion.text = q.questionText
        binding.rbOptionA.text = q.optionA
        binding.rbOptionB.text = q.optionB
        binding.rbOptionC.text = q.optionC
        binding.rbOptionD.text = q.optionD
        binding.rgOptions.clearCheck()

        when (QuizProgress.getSelectedAnswer(q.id)) {
            0 -> binding.rbOptionA.isChecked = true
            1 -> binding.rbOptionB.isChecked = true
            2 -> binding.rbOptionC.isChecked = true
            3 -> binding.rbOptionD.isChecked = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val PREFS_NAME = "user_prefs"
        const val KEY_QUIZ_SCORE = "quiz_score"
        const val KEY_QUIZ_TOTAL = "quiz_total"
        const val KEY_QUIZ_COMPLETED = "quiz_completed"
    }
}