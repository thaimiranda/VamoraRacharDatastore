package com.example.constraintlayout

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    // Declarações de variáveis
    private lateinit var edtConta: EditText
    private lateinit var edtPessoas: EditText
    private lateinit var tvResultado: TextView
    private lateinit var fabShare: FloatingActionButton
    private lateinit var fabSpeak: FloatingActionButton
    private var tts: TextToSpeech? = null
    private var valorPorPessoa: Double = 0.0
    private var ttsInitialized = false
    private lateinit var appPreferences: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicialização do AppPreferences
        appPreferences = AppPreferences(this)

        // Binding das views
        edtConta = findViewById(R.id.edtConta)
        edtPessoas = findViewById(R.id.edtPessoas)
        tvResultado = findViewById(R.id.tvResultado)
        fabShare = findViewById(R.id.fabShare)
        fabSpeak = findViewById(R.id.fabSpeak)

        // Configuração do TextToSpeech
        tts = TextToSpeech(this, this)

        // Carregar valores salvos
        lifecycleScope.launch {
            appPreferences.contaValue.collect { conta ->
                edtConta.setText(conta.toString())
            }

            appPreferences.pessoasValue.collect { pessoas ->
                edtPessoas.setText(pessoas.toString())
            }

            appPreferences.resultadoValue.collect { resultado ->
                valorPorPessoa = resultado.toDouble()
                tvResultado.text = String.format("R$ %.2f", valorPorPessoa)
            }
        }

        // Configurar TextWatchers
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calcularValor()
            }
        }

        edtConta.addTextChangedListener(textWatcher)
        edtPessoas.addTextChangedListener(textWatcher)

        // Configurar listeners dos FABs
        fabShare.setOnClickListener { compartilharValor() }
        fabSpeak.setOnClickListener {
            if (ttsInitialized && tts != null) {
                falarValor()
            }
        }
    }

    private fun calcularValor() {
        val valorTotal = edtConta.text.toString().toDoubleOrNull() ?: 0.0
        val numPessoas = edtPessoas.text.toString().toIntOrNull() ?: 0

        valorPorPessoa = if (numPessoas > 0) valorTotal / numPessoas else 0.0
        tvResultado.text = String.format("R$ %.2f", valorPorPessoa)

        lifecycleScope.launch {
            appPreferences.saveValues(
                valorTotal.toFloat(),
                numPessoas,
                valorPorPessoa.toFloat()
            )
        }
    }

    private fun compartilharValor() {
        val mensagem = "Valor por pessoa: R$ %.2f".format(valorPorPessoa)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, mensagem)
        }
        startActivity(Intent.createChooser(intent, "Compartilhar via"))
    }

    private fun falarValor() {
        val texto = "O valor por pessoa é ${String.format("%.2f", valorPorPessoa)} reais"
        tts?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsInitialized = tts?.setLanguage(Locale("pt", "BR"))?.let {
                it != TextToSpeech.LANG_MISSING_DATA &&
                        it != TextToSpeech.LANG_NOT_SUPPORTED
            } ?: false
        } else {
            ttsInitialized = false
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
