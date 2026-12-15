package com.lafzai.app.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.lafzai.app.domain.model.WordEntry
import com.lafzai.app.ui.theme.DeepTechBlue
import com.lafzai.app.ui.theme.InkPrimary
import com.lafzai.app.ui.theme.InkSecondary
import com.lafzai.app.ui.theme.PureWhite
import com.lafzai.app.ui.theme.SkyBlue
import com.lafzai.app.ui.theme.SoftIceBlue
import com.lafzai.app.ui.theme.SurfaceBorder
import com.lafzai.app.voice.VoiceState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val context = LocalContext.current
    val query by viewModel.query.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val selectedWord by viewModel.selectedWord.collectAsState()
    val wordOfTheDay by viewModel.wordOfTheDay.collectAsState()
    val direction by viewModel.direction.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val favourites by viewModel.favourites.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val voiceState by viewModel.voiceManager.state.collectAsState()
    val speechRate by viewModel.ttsManager.speechRate.collectAsState()
    val fontScale by viewModel.fontScale.collectAsState()
    val notFoundMessage by viewModel.notFoundMessage.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.voiceManager.startListening()
        }
    }

    val startVoice: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.voiceManager.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Scaffold(containerColor = PureWhite) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar: Branding + Connection Indicator + Font Size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LAFZ AI",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepTechBlue
                    )
                    Text(
                        text = "One word. Instant Urdu meaning.",
                        fontSize = 12.sp,
                        color = InkSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { viewModel.adjustFontScale(0.1f) }) {
                        Text("A+", color = DeepTechBlue, fontWeight = FontWeight.SemiBold)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isOnline) Color(0xFFECFDF5) else SoftIceBlue,
                        border = BorderStroke(1.dp, if (isOnline) Color(0xFFA7F3D0) else SurfaceBorder)
                    ) {
                        Text(
                            text = if (isOnline) "Online" else "Offline",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isOnline) Color(0xFF047857) else DeepTechBlue
                        )
                    }
                }
            }

            // Language selector + Speech speed
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftIceBlue,
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier.clickable { viewModel.toggleDirection() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(direction.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DeepTechBlue)
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Switch language", tint = DeepTechBlue, modifier = Modifier.size(18.dp))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftIceBlue,
                    modifier = Modifier.clickable {
                        val next = if (speechRate >= 1.2f) 0.75f else speechRate + 0.2f
                        viewModel.ttsManager.setSpeechRate(next)
                    }
                ) {
                    Text(
                        text = "Speed ${"%.1f".format(speechRate)}x",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        fontSize = 12.sp,
                        color = DeepTechBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Text input field
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Type an English word (e.g., Revolution)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepTechBlue,
                    unfocusedBorderColor = SurfaceBorder,
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite
                ),
                leadingIcon = {
                    IconButton(onClick = { viewModel.searchWord() }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = DeepTechBlue)
                    }
                },
                trailingIcon = {
                    Row {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = InkSecondary)
                            }
                        }
                        IconButton(onClick = startVoice) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice search", tint = DeepTechBlue)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.searchWord() })
            )

            // Autocomplete suggestions
            if (suggestions.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { item ->
                        AssistChip(
                            onClick = { viewModel.searchWord(item, speakUrduMeaning = false) },
                            label = { Text(item) }
                        )
                    }
                }
            }

            // Prominent Central Voice Button
            CentralVoiceButton(
                voiceState = voiceState,
                onClick = {
                    if (voiceState is VoiceState.Listening) {
                        viewModel.voiceManager.stopListening()
                    } else {
                        startVoice()
                    }
                }
            )

            if (notFoundMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftIceBlue),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = notFoundMessage.orEmpty(),
                        modifier = Modifier.padding(16.dp),
                        color = InkSecondary,
                        fontSize = (14 * fontScale).sp
                    )
                }
            }

            // Active Word Result Card
            selectedWord?.let { entry ->
                WordResultCard(
                    entry = entry,
                    fontScale = fontScale,
                    onSpeakEnglish = { viewModel.ttsManager.speakEnglish(entry.word) },
                    onSpeakUrdu = { viewModel.ttsManager.speakUrdu(entry.simpleUrdu) },
                    onToggleFavourite = { viewModel.toggleFavourite(entry.word) }
                )
            }

            // Word of the Day
            if (selectedWord == null) {
                wordOfTheDay?.let { wotd ->
                    Text("Word of the Day", fontWeight = FontWeight.SemiBold, color = InkPrimary, fontSize = 15.sp)
                    WordResultCard(
                        entry = wotd,
                        fontScale = fontScale,
                        onSpeakEnglish = { viewModel.ttsManager.speakEnglish(wotd.word) },
                        onSpeakUrdu = { viewModel.ttsManager.speakUrdu(wotd.simpleUrdu) },
                        onToggleFavourite = { viewModel.toggleFavourite(wotd.word) }
                    )
                }
            }

            // Recent Searches
            if (recentSearches.isNotEmpty()) {
                Text("Recent Searches", fontWeight = FontWeight.SemiBold, color = InkPrimary, fontSize = 15.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentSearches.forEach { word ->
                        AssistChip(
                            onClick = { viewModel.searchWord(word) },
                            label = { Text(word) }
                        )
                    }
                }
            }

            // Favourites
            if (favourites.isNotEmpty()) {
                Text("Favourite Words", fontWeight = FontWeight.SemiBold, color = InkPrimary, fontSize = 15.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    favourites.forEach { word ->
                        AssistChip(
                            onClick = { viewModel.searchWord(word) },
                            label = { Text(word) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CentralVoiceButton(voiceState: VoiceState, onClick: () -> Unit) {
    val isListening = voiceState is VoiceState.Listening
    val transition = rememberInfiniteTransition(label = "mic_pulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.08f else 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .scale(pulse)
                .background(
                    brush = Brush.linearGradient(listOf(SkyBlue, DeepTechBlue)),
                    shape = CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Speak one English word",
                tint = PureWhite,
                modifier = Modifier.size(38.dp)
            )
        }
        val statusText = when (voiceState) {
            VoiceState.Idle -> "Tap and say one English word"
            VoiceState.Listening -> "Listening... say a word now"
            is VoiceState.Recognized -> "Heard: ${voiceState.word}"
            is VoiceState.Error -> voiceState.message
        }
        Text(text = statusText, fontSize = 13.sp, color = if (voiceState is VoiceState.Error) Color(0xFFB91C1C) else InkSecondary)
    }
}

@Composable
private fun WordResultCard(
    entry: WordEntry,
    fontScale: Float,
    onSpeakEnglish: () -> Unit,
    onSpeakUrdu: () -> Unit,
    onToggleFavourite: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SurfaceBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.word,
                        fontSize = (24 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "${entry.ipa}  •  ${entry.pronunciation}",
                        fontSize = (13 * fontScale).sp,
                        color = InkSecondary
                    )
                }
                Row {
                    IconButton(onClick = onSpeakEnglish) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Speak English", tint = DeepTechBlue)
                    }
                    IconButton(onClick = onToggleFavourite) {
                        Icon(
                            imageVector = if (entry.isFavourite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save favourite",
                            tint = DeepTechBlue
                        )
                    }
                }
            }

            // Simple Urdu Explanation (RTL)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SoftIceBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Simple Urdu Meaning", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DeepTechBlue)
                        IconButton(onClick = onSpeakUrdu, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.VolumeUp, contentDescription = "Speak Urdu", tint = DeepTechBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = entry.simpleUrdu,
                            fontSize = (18 * fontScale).sp,
                            lineHeight = (28 * fontScale).sp,
                            color = InkPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Multiple Meanings + Examples
            entry.senses.forEachIndexed { idx, sense ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${idx + 1}. [${sense.partOfSpeech}] ${sense.englishDefinition}",
                        fontSize = (13 * fontScale).sp,
                        fontWeight = FontWeight.Medium,
                        color = InkPrimary
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = sense.urduMeaning,
                            fontSize = (17 * fontScale).sp,
                            color = DeepTechBlue,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = ""${sense.exampleEnglish}"",
                        fontSize = (13 * fontScale).sp,
                        color = InkSecondary
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = sense.exampleUrdu,
                            fontSize = (15 * fontScale).sp,
                            color = InkSecondary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (entry.synonyms.isNotEmpty()) {
                Text(
                    text = "Synonyms: ${entry.synonyms.joinToString(", ")}",
                    fontSize = (12 * fontScale).sp,
                    color = InkSecondary
                )
            }

            // Source attribution badge
            Text(
                text = "${entry.resultSource.badgeText} • ${entry.sourceAttribution}",
                fontSize = 11.sp,
                color = InkSecondary
            )
        }
    }
}
