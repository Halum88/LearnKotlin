package com.example.learnkotlin

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Question(
    val id: Int,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswerIndex: Int,
)

class QuizDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_QUESTIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_QUESTION TEXT NOT NULL,
                $COLUMN_OPTION_A TEXT NOT NULL,
                $COLUMN_OPTION_B TEXT NOT NULL,
                $COLUMN_OPTION_C TEXT NOT NULL,
                $COLUMN_OPTION_D TEXT NOT NULL,
                $COLUMN_CORRECT_ANSWER INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)

        insertInitialQuestions(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_QUESTIONS")
        onCreate(db)
    }

    private fun insertInitialQuestions(db: SQLiteDatabase) {
        val questions = listOf(
            Question(
                id = 0,
                questionText = "В строчке кода Kotlin представлена общая форма (синтаксис) объявления переменной, предназначенной только для чтения:",
                optionA = "с начальной инициализацией",
                optionB = "без начальной инициализации",
                optionC = "с инициализацией по мере объявления переменной",
                optionD = "с частичной инициализацией",
                correctAnswerIndex = 0,
            ),
            Question(
                id = 0,
                questionText = "Что подразумевает разбиение функции многих переменных в последовательность вызовов нескольких функций одного аргумента (пример с sum2ints.curried() и curried(2)(4))?",
                optionA = "Каррирование",
                optionB = "Мемоизация",
                optionC = "Делегирование",
                optionD = "Перегрузка операторов",
                correctAnswerIndex = 0,
            ),
            Question(
                id = 0,
                questionText = "Укажите верное утверждение о языке Kotlin:",
                optionA = "Компилируется в байткод JVM или в JavaScript посредством LLVM",
                optionB = "Поддерживается повышение функциональности любых классов без необходимости описания новых классов",
                optionC = "Более громоздкий программный код, по сравнению с языками-предшественниками",
                optionD = "Kotlin можно интегрировать с Maven, Gradle и другими системами сборки",
                correctAnswerIndex = 3,
            ),
            Question(
                id = 0,
                questionText = "Как называется подход к описанию функций, который позволяет зафиксировать некоторые параметры функции и получить функцию с меньшим количеством аргументов (Kotlin)?",
                optionA = "Частичное применение функции",
                optionB = "Каррирование",
                optionC = "Рекурсия",
                optionD = "Делегирование свойств",
                correctAnswerIndex = 0,
            ),
            Question(
                id = 0,
                questionText = "Какой вариант кода на Kotlin соответствует императивной реализации цикла?",
                optionA = "Вариант 1 (tailrec-функция)",
                optionB = "Вариант 2 (цикл while с изменяемой переменной)",
                optionC = "Оба варианта",
                optionD = "Ни один вариант",
                correctAnswerIndex = 1,
            ),
        )

        for (q in questions) {
            val values = ContentValues().apply {
                put(COLUMN_QUESTION, q.questionText)
                put(COLUMN_OPTION_A, q.optionA)
                put(COLUMN_OPTION_B, q.optionB)
                put(COLUMN_OPTION_C, q.optionC)
                put(COLUMN_OPTION_D, q.optionD)
                put(COLUMN_CORRECT_ANSWER, q.correctAnswerIndex)
            }
            db.insert(TABLE_QUESTIONS, null, values)
        }
    }

    fun getAllQuestions(): List<Question> {
        val questionList = mutableListOf<Question>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_QUESTIONS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_ID ASC",
        )

        cursor.use { c ->
            val idIndex = c.getColumnIndexOrThrow(COLUMN_ID)
            val questionIndex = c.getColumnIndexOrThrow(COLUMN_QUESTION)
            val aIndex = c.getColumnIndexOrThrow(COLUMN_OPTION_A)
            val bIndex = c.getColumnIndexOrThrow(COLUMN_OPTION_B)
            val cIndex = c.getColumnIndexOrThrow(COLUMN_OPTION_C)
            val dIndex = c.getColumnIndexOrThrow(COLUMN_OPTION_D)
            val correctIndex = c.getColumnIndexOrThrow(COLUMN_CORRECT_ANSWER)

            while (c.moveToNext()) {
                val question = Question(
                    id = c.getInt(idIndex),
                    questionText = c.getString(questionIndex),
                    optionA = c.getString(aIndex),
                    optionB = c.getString(bIndex),
                    optionC = c.getString(cIndex),
                    optionD = c.getString(dIndex),
                    correctAnswerIndex = c.getInt(correctIndex),
                )
                questionList.add(question)
            }
        }
        return questionList
    }

    companion object {
        private const val DATABASE_NAME = "quiz.db"
        private const val DATABASE_VERSION = 8

        private const val TABLE_QUESTIONS = "questions"
        private const val COLUMN_ID = "id"
        private const val COLUMN_QUESTION = "question"
        private const val COLUMN_OPTION_A = "option_a"
        private const val COLUMN_OPTION_B = "option_b"
        private const val COLUMN_OPTION_C = "option_c"
        private const val COLUMN_OPTION_D = "option_d"
        private const val COLUMN_CORRECT_ANSWER = "correct_answer"
    }
}