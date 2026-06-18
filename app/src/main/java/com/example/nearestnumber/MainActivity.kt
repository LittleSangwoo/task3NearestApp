package com.example.nearestnumber

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.TreeMap
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var etTargetNumber: EditText
    private lateinit var btnFindNearest: Button
    private lateinit var btnShowArray: Button
    private lateinit var tvArrayContent: TextView
    private lateinit var tvResult: TextView
    private lateinit var tvError: TextView

    // TreeMap для логарифмического поиска <Число, Индекс>
    private val numbersTree = TreeMap<Int, Int>()

    // Обычный массив для сохранения исходной последовательности
    private val originalArray = IntArray(ARRAY_SIZE)

    companion object {
        private const val ARRAY_SIZE = 1000
        private const val MIN_VALUE = 1
        private const val MAX_VALUE = 10000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTargetNumber = findViewById(R.id.etTargetNumber)
        btnFindNearest = findViewById(R.id.btnFindNearest)
        btnShowArray = findViewById(R.id.btnShowArray)
        tvArrayContent = findViewById(R.id.tvArrayContent)
        tvResult = findViewById(R.id.tvResult)
        tvError = findViewById(R.id.tvError)

        generateNumbers()

        btnFindNearest.setOnClickListener {
            findNearestNumber()
        }

        // Логика кнопки "Показать/Скрыть массив"
        btnShowArray.setOnClickListener {
            toggleArrayVisibility()
        }
    }

    private fun generateNumbers() {
        for (index in 0 until ARRAY_SIZE) {
            val number = Random.nextInt(MIN_VALUE, MAX_VALUE + 1)

            // Сохраняем в обычный массив для отображения
            originalArray[index] = number

            // Сохраняем в дерево для быстрого поиска (если такого числа еще нет)
            if (!numbersTree.containsKey(number)) {
                numbersTree[number] = index
            }
        }
    }

    private fun toggleArrayVisibility() {
        if (tvArrayContent.visibility == View.VISIBLE) {
            // Если текст виден, скрываем его
            tvArrayContent.visibility = View.GONE
            btnShowArray.text = "Показать сгенерированный массив"
        } else {
            // Если текст скрыт, заполняем его числами и показываем
            // joinToString(", ") красиво склеит весь массив через запятую
            tvArrayContent.text = originalArray.joinToString(", ")
            tvArrayContent.visibility = View.VISIBLE
            btnShowArray.text = "Скрыть массив"
        }
    }

    private fun findNearestNumber() {
        tvError.visibility = View.GONE
        tvResult.visibility = View.GONE

        val inputStr = etTargetNumber.text.toString().trim()
        val target = inputStr.toIntOrNull()

        if (target == null) {
            showError("Пожалуйста, введите корректное целое число.")
            return
        }

        val nearest = searchClosest(target)

        if (nearest != null) {
            // Для наглядности можно вывести не только само число, но и его оригинальный индекс
            val originalIndex = numbersTree[nearest]
            tvResult.text = "Ближайшее число: $nearest"
            tvResult.visibility = View.VISIBLE
        } else {
            showError("Массив пуст или данные не сгенерированы.")
        }
    }

    private fun searchClosest(target: Int): Int? {
        val floorEntry = numbersTree.floorEntry(target)
        val ceilingEntry = numbersTree.ceilingEntry(target)

        return when {
            floorEntry == null && ceilingEntry == null -> null
            floorEntry == null -> ceilingEntry?.key
            ceilingEntry == null -> floorEntry.key
            else -> {
                val distToFloor = target - floorEntry.key
                val distToCeiling = ceilingEntry.key - target

                when {
                    distToFloor < distToCeiling -> floorEntry.key
                    distToCeiling < distToFloor -> ceilingEntry.key
                    else -> {
                        if (floorEntry.value < ceilingEntry.value) {
                            floorEntry.key
                        } else {
                            ceilingEntry.key
                        }
                    }
                }
            }
        }
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }
}