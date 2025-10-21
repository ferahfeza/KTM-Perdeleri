package com.example.ahenk

import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ahenk.ui.theme.AhenkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.InputStreamReader
import kotlin.math.pow
import kotlin.math.sin

// --- ViewModel ---
class MainViewModel : ViewModel() {

    val ahenkFrequencies = mapOf(
        "Bolahenk" to 440.0, "Sipürde" to 391.1419, "Müstahzen" to 371.2061, "Yıldız" to 352.2854, "Kız" to 329.987,
        "Kız Mabeyn" to 313.1681, "Mansur" to 293.3449, "Mansur Mabeyn" to 278.3936, "Şah" to 260.7716, "Davud" to 247.4805, "Davud Mabeyn" to 234.8569
    )
    val perdeKoma1 = mapOf(
        "Yegâh" to 0, "Kaba Nim Hisar" to 4, "Kaba Hisar" to 5, "Kaba Dik Hisar" to 8, "Hüsynî Aşîran" to 9, "Acemaşîran" to 13, "Dik Acemaşîran" to 14, "Irak" to 17,
        "Geveşt" to 18, "Dik Geveşt" to 21, "Rast" to 22, "Nim Zirgüle" to 26, "Zirgüle" to 27, "Dik Zirgüle" to 30, "Dügâh" to 31, "Kürdî" to 35, "Dik Kürdî" to 36,
        "Uşşak" to 38, "Segâh" to 39, "Buselik" to 40, "Dik Buselik" to 43, "Çargâh" to 44, "Nim Hicaz" to 48, "Hicaz" to 49, "Dik Hicaz" to 52, "Neva" to 53
    )
    val perdeKoma2 = mapOf(
        "Neva" to 53, "Nim Hisar" to 57, "Hisar" to 58, "Karcığar" to 59, "Hüzzam" to 60, "Dik Hisar" to 61, "Hüseynî" to 62, "Acem" to 65, "Dik Acem" to 66,
        "Eviç" to 70, "Mahur" to 71, "Dik Mahur" to 74, "Gerdaniye" to 75, "Dik Şehnaz" to 78, "Nim Şehnaz" to 79, "Şehnaz" to 80, "Muhayyer" to 84,
        "Sünbüle" to 88, "Dik Sünbüle" to 89, "Dik Segâh" to 92, "Tiz Bûselik" to 93, "Tiz Dik Bûselik" to 96, "Tiz Çargâh" to 97, "Tiz Nim Hicaz" to 101,
        "Tiz Hicaz" to 102, "Tiz Dik Hicaz" to 105, "Tiz Neva" to 106
    )

    val isLoading = mutableStateOf(true)
    val frequencyResultText = mutableStateOf("")
    val isFrequencyCalculated = mutableStateOf(false)
    val isPlaying = mutableStateOf(false)
    private var currentFrequency = 0.0
    private var audioJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private val _errorChannel = Channel<String>()
    val errorFlow = _errorChannel.receiveAsFlow()

    init {
        viewModelScope.launch { delay(1000); isLoading.value = false }
    }

    fun calculateFrequency(selectedAhenk: String, selectedPerde1: String, selectedPerde2: String) {
        stopSound()
        viewModelScope.launch {
            val komaN: Int = when {
                selectedPerde1.isNotBlank() && selectedPerde2.isNotBlank() -> {
                    _errorChannel.send("Aynı anda iki oktavdan seçim yapılamaz.")
                    isFrequencyCalculated.value = false
                    return@launch
                }
                selectedPerde2.isNotBlank() -> perdeKoma2[selectedPerde2] ?: -1
                selectedPerde1.isNotBlank() -> perdeKoma1[selectedPerde1] ?: -1
                else -> { _errorChannel.send("Geçerli bir perde seçiniz."); isFrequencyCalculated.value = false; return@launch }
            }
            if (komaN == -1) { _errorChannel.send("Seçilen perde listede bulunamadı."); return@launch }
            val tfFrequency = ahenkFrequencies[selectedAhenk]
            if (tfFrequency == null) { _errorChannel.send("Geçerli bir Ahenk seçiniz."); return@launch }
            val calculatedFrequency = tfFrequency * (2.0.pow(komaN.toDouble() / 53.0))
            currentFrequency = calculatedFrequency
            val perde = if (selectedPerde2.isNotBlank()) selectedPerde2 else selectedPerde1
            frequencyResultText.value = "$selectedAhenk ahenginde $perde perdesinin frekansı: ${String.format("%.4f", currentFrequency)} Hz"
            isFrequencyCalculated.value = true
        }
    }

    fun startSound() {
        if (currentFrequency == 0.0) { viewModelScope.launch { _errorChannel.send("Önce bir frekans hesaplayınız.") }; return }
        if (isPlaying.value) return
        audioJob = viewModelScope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 44100
                val bufferSize = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
                audioTrack = AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(bufferSize).setTransferMode(AudioTrack.MODE_STREAM).build()
                val buffer = ShortArray(bufferSize)
                val angularFrequency = 2.0 * Math.PI * currentFrequency / sampleRate
                var angle = 0.0
                audioTrack?.play()
                isPlaying.value = true
                while (isActive) {
                    for (i in buffer.indices) { buffer[i] = (sin(angle) * Short.MAX_VALUE).toInt().toShort(); angle += angularFrequency }
                    audioTrack?.write(buffer, 0, buffer.size)
                }
            } catch (e: Exception) { _errorChannel.send("Ses çalınırken bir hata oluştu: ${e.message}"); isPlaying.value = false }
        }
    }

    fun stopSound() { audioJob?.cancel(); audioTrack?.stop(); audioTrack?.release(); audioTrack = null; isPlaying.value = false }
    override fun onCleared() { super.onCleared(); stopSound() }
}

// --- App Entry Point ---
class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<MainViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen().apply { setKeepOnScreenCondition { viewModel.isLoading.value } }
        enableEdgeToEdge()
        setContent { AhenkApp(viewModel) }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AhenkApp(viewModel: MainViewModel) {
    val pages = listOf("Ana Sayfa", "Teori", "Hakkında")
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.errorFlow.collect { message -> scope.launch { snackbarHostState.showSnackbar(message) } } }

    AhenkTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(title = { Text("Türk Mûsıkîsi Perdeleri") })
                    TabRow(selectedTabIndex = pagerState.currentPage) {
                        pages.forEachIndexed { index, title ->
                            Tab(
                                text = { Text(title) },
                                selected = pagerState.currentPage == index,
                                onClick = { scope.launch { pagerState.animateScrollToPage(index) } }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.padding(innerPadding).fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> MainPage(viewModel)
                    1 -> TeoriPage()
                    2 -> AboutPage()
                }
            }
        }
    }
}

// --- Pages ---
@Composable
fun MainPage(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        var selectedAhenk by remember { mutableStateOf(viewModel.ahenkFrequencies.keys.first()) }
        var selectedPerde1 by remember { mutableStateOf("") }
        var selectedPerde2 by remember { mutableStateOf("") }
        val freqResult by viewModel.frequencyResultText
        val isFrequencyAvailable by viewModel.isFrequencyCalculated
        val isPlaying by viewModel.isPlaying

        Dropdown(label = "Ahenk Seçiniz", options = viewModel.ahenkFrequencies.keys.toList(), selectedOption = selectedAhenk, onOptionSelected = { selectedAhenk = it })
        Spacer(modifier = Modifier.height(16.dp))
        Dropdown(label = "1. Oktav", options = viewModel.perdeKoma1.keys.toList(), selectedOption = selectedPerde1, onOptionSelected = { selectedPerde1 = it; selectedPerde2 = "" })
        Spacer(modifier = Modifier.height(16.dp))
        Dropdown(label = "2. Oktav", options = viewModel.perdeKoma2.keys.toList(), selectedOption = selectedPerde2, onOptionSelected = { selectedPerde2 = it; selectedPerde1 = "" })
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { viewModel.calculateFrequency(selectedAhenk, selectedPerde1, selectedPerde2) }) { Text("Frekans Hesapla") }
        Spacer(modifier = Modifier.height(16.dp))
        if (freqResult.isNotBlank()) { Text(text = freqResult) }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { viewModel.startSound() }, enabled = isFrequencyAvailable && !isPlaying, modifier = Modifier.weight(1f)) { Text("Seslendir") }
            Button(onClick = { viewModel.stopSound() }, enabled = isPlaying, modifier = Modifier.weight(1f)) { Text("Durdur") }
        }
    }
}

@Composable
fun TeoriPage() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Teori sayfası içeriği buraya gelecek.", textAlign = TextAlign.Center)
    }
}

@Composable
fun AboutPage() {
    val context = LocalContext.current
    val annotatedText = buildAnnotatedString {
        append("Bu uygulama, Klasik Türk Müziği perdelerinin frekanslarını hesaplamak için tasarlanmıştır. \n\nUygulama, Studio Gemini tarafından geliştirilmiştir.\n\nSorularınız ve tavsiyeleriniz için ")

        pushStringAnnotation(tag = "EMAIL", annotation = "mailto:aihsan.canakoglu@dpu.tr")
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline)) {
            append("aihsan.canakoglu@dpu.tr")
        }
        pop()

        append(" adresinden iletişime geçebilirsiniz.")
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        ClickableText(
            text = annotatedText,
            style = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
            onClick = { offset ->
                annotatedText.getStringAnnotations(tag = "EMAIL", start = offset, end = offset)
                    .firstOrNull()?.let {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse(it.item)
                        }
                        context.startActivity(intent)
                    }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dropdown(label: String, options: List<String>, selectedOption: String, onOptionSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        TextField(modifier = Modifier.menuAnchor().fillMaxWidth(), readOnly = true, value = selectedOption, onValueChange = { }, label = { Text(label) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, colors = ExposedDropdownMenuDefaults.textFieldColors())
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { selectionOption ->
                DropdownMenuItem(text = { Text(selectionOption) }, onClick = { onOptionSelected(selectionOption); expanded = false }, contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainPagePreview() {
    AhenkTheme { MainPage(viewModel = MainViewModel()) }
}
