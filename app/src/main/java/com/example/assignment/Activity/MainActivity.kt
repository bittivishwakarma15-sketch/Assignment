package com.example.assignment.Activity

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.UnderlineSpan
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.assignment.R
import java.util.Stack

class MainActivity : AppCompatActivity() {

    private lateinit var canvascontainer : FrameLayout
    private lateinit var undobtn : Button
    private lateinit var redobtn : Button
    private lateinit var font : Spinner
    private lateinit var desctxt : TextView
    private lateinit var insctxt : TextView
    private lateinit var boldbtn : TextView
    private lateinit var italicbtn : TextView
    private lateinit var alignbtn : TextView
    private lateinit var underlinebtn : TextView
    private lateinit var addTxtbtn : Button

    private val undoStack = Stack<List<TextElementState>>()
    private val redoStack = Stack<List<TextElementState>>()
    private var selectedTextView: TextView? = null

    data class TextElementState(
        val id: Int,
        val text: String,
        val x: Float,
        val y: Float,
        val size: Float,
        val typefaceStyle: Int,
        val gravity: Int,
        val isUnderlined: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        init()
        saveState()

        addTxtbtn.setOnClickListener {
            saveState()
            addNewTextView()
        }

        undobtn.setOnClickListener {
            if (undoStack.size > 1) {
                val lastState = undoStack.pop()
                redoStack.push(lastState)
                restoreState(undoStack.peek())
            }
        }

        redobtn.setOnClickListener {
            if (redoStack.isNotEmpty()) {
                val nextState = redoStack.pop()
                undoStack.push(nextState)
                restoreState(nextState)
            }
        }

        boldbtn.setOnClickListener {
            selectedTextView?.let { textView ->
                saveState()
                val currentTypeface = textView.typeface
                val newStyle = if (currentTypeface.isBold) {
                    currentTypeface.style and Typeface.BOLD.inv()
                } else {
                    currentTypeface.style or Typeface.BOLD
                }
                textView.typeface = Typeface.create(currentTypeface, newStyle)
            }
        }

        italicbtn.setOnClickListener {
            selectedTextView?.let { textView ->
                saveState()
                val currentTypeface = textView.typeface
                val newStyle = if (currentTypeface.isItalic) {
                    currentTypeface.style and Typeface.ITALIC.inv()
                } else {
                    currentTypeface.style or Typeface.ITALIC
                }
                textView.typeface = Typeface.create(currentTypeface, newStyle)
            }
        }

        underlinebtn.setOnClickListener {
            selectedTextView?.let { textView ->
                saveState()
                val isUnderlined = getIsUnderlined(textView)
                if (isUnderlined) {
                    val spannableString = SpannableString(textView.text)
                    val spans = spannableString.getSpans(0, spannableString.length, UnderlineSpan::class.java)
                    for (span in spans) {
                        spannableString.removeSpan(span)
                    }
                    textView.text = spannableString
                } else {
                    val spannableString = SpannableString(textView.text)
                    spannableString.setSpan(UnderlineSpan(), 0, spannableString.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    textView.text = spannableString
                }
            }
        }

        alignbtn.setOnClickListener {

        }
    }

    fun init(){
        canvascontainer = findViewById(R.id.canvas_container)
        undobtn = findViewById(R.id.undo_btn)
        redobtn = findViewById(R.id.redo_btn)
        font = findViewById(R.id.font_spinner)
        desctxt = findViewById(R.id.desc_txt)
        insctxt = findViewById(R.id.insc_txt)
        boldbtn = findViewById(R.id.bold_btn)
        italicbtn = findViewById(R.id.italic_btn)
        alignbtn = findViewById(R.id.align_btn)
        underlinebtn = findViewById(R.id.underline_btn)
        addTxtbtn = findViewById(R.id.add_text)
    }

    private fun saveState() {
        val currentState = mutableListOf<TextElementState>()
        for (i in 0 until canvascontainer.childCount) {
            val child = canvascontainer.getChildAt(i)
            if (child is TextView) {
                val state = TextElementState(
                    id = child.id,
                    text = child.text.toString(),
                    x = child.x,
                    y = child.y,
                    size = child.textSize,
                    typefaceStyle = child.typeface.style,
                    gravity = child.gravity,
                    isUnderlined = getIsUnderlined(child)
                )
                currentState.add(state)
            }
        }
        undoStack.push(currentState)
        redoStack.clear()
    }

    private fun restoreState(state: List<TextElementState>) {
        canvascontainer.removeAllViews()
        for (elementState in state) {
            val textView = TextView(this).apply {
                id = elementState.id
                text = elementState.text
                x = elementState.x
                y = elementState.y
                textSize = elementState.size
                typeface = Typeface.create(Typeface.DEFAULT, elementState.typefaceStyle)
                gravity = elementState.gravity

                if (elementState.isUnderlined) {
                    val spannableString = SpannableString(text)
                    spannableString.setSpan(UnderlineSpan(), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    this.text = spannableString
                }
                setPadding(16, 16, 16, 16)
                setTextColor(resources.getColor(android.R.color.black, theme))
                setTouchListener(this)
                setOnClickListener { selectedTextView = it as TextView }
                setOnLongClickListener {
                    showTextEditDialog(it as TextView)
                    true
                }
            }
            canvascontainer.addView(textView)
        }
    }

    private fun addNewTextView() {
        val txt = ""
        val newTextView = TextView(this).apply {
            id = View.generateViewId()
            text = txt.toString()
            textSize = 20f
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            x = (canvascontainer.width / 2 - width / 2).toFloat()
            y = (canvascontainer.height / 2 - height / 2).toFloat()
            setPadding(16, 16, 16, 16)
            setTextColor(resources.getColor(android.R.color.black, theme))
            setTouchListener(this)
            setOnClickListener {
                selectedTextView = it as TextView
            }
            setOnLongClickListener {
                showTextEditDialog(it as TextView)
                true
            }
        }
        canvascontainer.addView(newTextView)
        showTextEditDialog(newTextView)
        selectedTextView = newTextView
    }

    private fun setTouchListener(textView: TextView) {
        var dX = 0f
        var dY = 0f

        textView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dX = view.x - event.rawX
                    dY = view.y - event.rawY
                    selectedTextView = view as TextView
                    saveState()
                }
                MotionEvent.ACTION_MOVE -> {
                    view.x = event.rawX + dX
                    view.y = event.rawY + dY
                }
                MotionEvent.ACTION_UP -> {
                    // State is already saved on ACTION_DOWN, no need to save again
                }
            }
            true
        }
    }

    private fun showTextEditDialog(textView: TextView) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Edit Text")

        val input = EditText(this)
        input.setText(textView.text)
        builder.setView(input)

        builder.setPositiveButton("OK") { _, _ ->
            saveState()
            textView.text = input.text.toString()
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.cancel()
        }

        builder.show()
    }

    private fun getIsUnderlined(textView: TextView): Boolean {
        val spannableString = SpannableString(textView.text)
        val spans = spannableString.getSpans(0, spannableString.length, UnderlineSpan::class.java)
        return spans.isNotEmpty()
    }

}