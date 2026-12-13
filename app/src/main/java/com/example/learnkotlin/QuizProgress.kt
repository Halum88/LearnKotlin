package com.example.learnkotlin

data class FinaleOutcome(
    val levelTitle: String,
    val congratulations: String,
    val scoreRangeLabel: String
)

object QuizProgress {
    private val answersByQuestionId = mutableMapOf<Int, Int>()
    private var questionsCache: List<Question> = emptyList()

    fun initQuestions(questions: List<Question>) {
        questionsCache = questions
    }

    fun recordAnswer(question: Question, selectedIndex: Int) {
        answersByQuestionId[question.id] = selectedIndex
    }

    fun getSelectedAnswer(questionId: Int): Int? = answersByQuestionId[questionId]

    fun calculateScore(): Int {
        if (questionsCache.isEmpty()) return 0
        return questionsCache.sumOf { question ->
            val picked = answersByQuestionId[question.id]
            if (picked != null && picked == question.correctAnswerIndex) 1 else 0
        }
    }

    fun getFinale(): FinaleOutcome {
        val score = calculateScore()
        return when {
            score <= 1 -> FinaleOutcome(
                levelTitle = "Финал 1: Основы впереди",
                congratulations = "Поздравляем с прохождением теста! Отличный повод освежить базовый синтаксис и функции в Kotlin.",
                scoreRangeLabel = "0–1 из ${questionsCache.size.coerceAtLeast(5)}"
            )
            score <= 3 -> FinaleOutcome(
                levelTitle = "Финал 2: Хороший результат",
                congratulations = "Поздравляем! Ты уверенно отвечаешь на многие вопросы и хорошо разбираешься в теме.",
                scoreRangeLabel = "2–3 из ${questionsCache.size.coerceAtLeast(5)}"
            )
            else -> FinaleOutcome(
                levelTitle = "Финал 3: Отличный знаток Kotlin",
                congratulations = "Поздравляем с результатом! Большинство ответов точные — так держать!",
                scoreRangeLabel = "4–5 из ${questionsCache.size.coerceAtLeast(5)}"
            )
        }
    }


    fun resetAll() {
        answersByQuestionId.clear()
    }


    fun restartFromSecondScreen() {
        answersByQuestionId.clear()
    }
}