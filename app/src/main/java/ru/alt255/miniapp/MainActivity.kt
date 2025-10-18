package ru.alt255.miniapp

import android.graphics.Color
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var textView: TextView
    private lateinit var counterTextView: TextView
    private lateinit var imageButton: ImageButton
    private lateinit var switchModeButton: Button
    private lateinit var rootLayout: LinearLayout

    // Для среднего уровня
    private val mediumTexts = listOf(
        "Привет! Я зам stone kitty",
        "Поставьте пж максимальный балл",
        "Не забудьте погладить кошечку!"
    )
    private var mediumClickCount = 0
    private var currentMediumIndex = 0

    // Для сложного уровня
    private val hardTexts = listOf(
        "Окак",
        "СДАТЬ ДЗ!",
        "stone kitty"
    )
    private var hardClickCount = 0
    private var currentHardIndex = 0
    private var isHardMode = false
    private var currentBackgroundColor = Color.WHITE

    private val random = Random()
    private val colors = listOf(
        Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA,
        Color.CYAN, Color.YELLOW, Color.BLACK, Color.GRAY
    )
    private val textSizes = listOf(14f, 16f, 18f, 20f, 22f, 24f)

    private lateinit var sharedPreferences: SharedPreferences
    private val PREFS_NAME = "AppPrefs"
    private val KEY_MEDIUM_CLICKS = "medium_clicks"
    private val KEY_HARD_CLICKS = "hard_clicks"
    private val KEY_IS_HARD_MODE = "is_hard_mode"
    private val KEY_MEDIUM_INDEX = "medium_index"
    private val KEY_HARD_INDEX = "hard_index"
    private val KEY_BG_COLOR = "background_color"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        loadSavedState()

        initViews()
        setupClickListeners()
        updateUIForCurrentMode()
    }

    private fun initViews() {
        textView = findViewById(R.id.textView)
        counterTextView = findViewById(R.id.counterTextView)
        imageButton = findViewById(R.id.imageButton)
        switchModeButton = findViewById(R.id.switchModeButton)
        rootLayout = findViewById(R.id.rootLayout)

        rootLayout.setBackgroundColor(currentBackgroundColor)
    }

    private fun setupClickListeners() {
        imageButton.setOnClickListener {
            if (isHardMode) {
                handleHardModeClick()
            } else {
                handleMediumModeClick()
            }
            saveState()
        }

        switchModeButton.setOnClickListener {
            isHardMode = !isHardMode
            updateUIForCurrentMode()
            saveState()
        }
    }

    private fun handleMediumModeClick() {
        mediumClickCount++
        currentMediumIndex = (currentMediumIndex + 1) % mediumTexts.size
        textView.text = mediumTexts[currentMediumIndex]
        updateCounterText()
    }

    private fun handleHardModeClick() {
        hardClickCount++
        currentHardIndex = (currentHardIndex + 1) % hardTexts.size

        textView.text = hardTexts[currentHardIndex]
        textView.setTextColor(colors[random.nextInt(colors.size)])
        textView.textSize = textSizes[random.nextInt(textSizes.size)]

        // textView.rotation = (random.nextFloat() * 10 - 5) // от -5 до 5 градусов

        currentBackgroundColor = Color.rgb(
            random.nextInt(256),
            random.nextInt(256),
            random.nextInt(256)
        )
        rootLayout.setBackgroundColor(currentBackgroundColor)

        updateCounterText()
    }

    private fun updateCounterText() {
        val count = if (isHardMode) hardClickCount else mediumClickCount
        val times = when {
            count % 10 == 1 && count % 100 != 11 -> "раз"
            count % 10 in 2..4 && count % 100 !in 12..14 -> "раза"
            else -> "раз"
        }
        counterTextView.text = "Вы нажали $count $times"

        if (isHardMode) {
            counterTextView.setTextColor(colors[random.nextInt(colors.size)])
        } else {
            counterTextView.setTextColor(Color.BLACK)
        }
    }

    private fun updateUIForCurrentMode() {
        if (isHardMode) {
            switchModeButton.text = "Переключить на средний уровень"
            textView.text = hardTexts[currentHardIndex]

            rootLayout.setBackgroundColor(currentBackgroundColor)
        } else {
            switchModeButton.text = "Переключить на сложный уровень"
            textView.text = mediumTexts[currentMediumIndex]
            textView.setTextColor(Color.BLACK)
            textView.textSize = 18f
            textView.rotation = 0f

            rootLayout.setBackgroundColor(Color.WHITE)
            currentBackgroundColor = Color.WHITE
        }
        updateCounterText()
    }

    private fun saveState() {
        with(sharedPreferences.edit()) {
            putInt(KEY_MEDIUM_CLICKS, mediumClickCount)
            putInt(KEY_HARD_CLICKS, hardClickCount)
            putBoolean(KEY_IS_HARD_MODE, isHardMode)
            putInt(KEY_MEDIUM_INDEX, currentMediumIndex)
            putInt(KEY_HARD_INDEX, currentHardIndex)
            putInt(KEY_BG_COLOR, currentBackgroundColor)
            apply()
        }
    }

    private fun loadSavedState() {
        mediumClickCount = sharedPreferences.getInt(KEY_MEDIUM_CLICKS, 0)
        hardClickCount = sharedPreferences.getInt(KEY_HARD_CLICKS, 0)
        isHardMode = sharedPreferences.getBoolean(KEY_IS_HARD_MODE, false)
        currentMediumIndex = sharedPreferences.getInt(KEY_MEDIUM_INDEX, 0)
        currentHardIndex = sharedPreferences.getInt(KEY_HARD_INDEX, 0)
        currentBackgroundColor = sharedPreferences.getInt(KEY_BG_COLOR, Color.WHITE)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        saveState()
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
    }
}