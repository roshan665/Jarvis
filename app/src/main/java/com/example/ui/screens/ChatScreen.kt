package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ChatMessage
import com.example.ui.components.MarkdownText
import com.example.viewmodel.JarvisViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import coil.compose.rememberAsyncImagePainter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: JarvisViewModel,
    onTriggerVoiceInput: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val messages by viewModel.messages.collectAsState()
    val isThinking by viewModel.isThinking.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val selectedBitmap by viewModel.selectedBitmap.collectAsState()
    val selectedFileName by viewModel.selectedFileName.collectAsState()
    val voiceResponseEnabled by viewModel.voiceResponseEnabled.collectAsState()

    var textInput by remember { mutableStateOf("") }

    // Launcher for attaching image
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = if (Build.VERSION.SDK_INT < 28) {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                }
                // Resize for efficiency if needed
                val scaledBitmap = Bitmap.createScaledBitmap(
                    bitmap, 
                    (bitmap.width * 0.5).toInt(), 
                    (bitmap.height * 0.5).toInt(), 
                    true
                )
                viewModel.selectBitmap(scaledBitmap)
                Toast.makeText(context, "Image matrix attached successfully.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load visual asset: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Scroll to bottom on new messages
    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisBackground)
            .safeDrawingPadding()
    ) {
        // Chat Header
        CenterAlignedTopAppBar(
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "COGNITIVE CHANNEL",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = JarvisCyan,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = if (isThinking) "J.A.R.V.I.S. IS COMPILING..." else "J.A.R.V.I.S. CHIP LINK SECURE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = if (isThinking) JarvisPurple else Color.Green
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = JarvisBackground
            ),
            actions = {
                // Voice playback output toggle
                IconButton(
                    onClick = { viewModel.updateVoiceEnabled(!voiceResponseEnabled) }
                ) {
                    Icon(
                        imageVector = if (voiceResponseEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = "Voice Response Toggle",
                        tint = JarvisCyan
                    )
                }
                
                if (isSpeaking) {
                    IconButton(onClick = { viewModel.stopSpeaking() }) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Stop speech",
                            tint = JarvisError
                        )
                    }
                }
            }
        )

        // Chat Bubble list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = JarvisCyan.copy(alpha = 0.3f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "J.A.R.V.I.S. LINK ACTIVE",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Sir, I am online and fully prepared to assist you. Ask me to compile code, summarize articles, perform calculations, or scan images.",
                        fontFamily = FontFamily.SansSerif,
                        color = JarvisTextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(messages) { message ->
                        ChatBubble(message = message, context = context)
                    }
                }
            }
        }

        // Processing/Thinking Indicator
        if (isThinking) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = JarvisCyan,
                trackColor = Color.Transparent
            )
        }

        // Active attachments bar
        if (selectedBitmap != null || selectedFileName != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JarvisSurface)
                    .border(1.dp, JarvisCyan.copy(alpha = 0.2f))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Attachment,
                        contentDescription = null,
                        tint = JarvisCyan,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    if (selectedBitmap != null) {
                        Image(
                            bitmap = selectedBitmap!!.asImageBitmap(),
                            contentDescription = "Attached visual matrix",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Visual Asset attached.",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    } else if (selectedFileName != null) {
                        Text(
                            text = "Doc: $selectedFileName",
                            color = JarvisCyan,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = {
                        viewModel.selectBitmap(null)
                        viewModel.selectFile(null, null)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear attachment",
                        tint = JarvisError
                    )
                }
            }
        }

        // TextInput Control Panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(JarvisSurface)
                .padding(horizontal = 8.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Attach button
            IconButton(
                onClick = { imageLauncher.launch("image/*") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = "Attach image asset",
                    tint = JarvisCyan
                )
            }

            // Input field
            TextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = {
                    Text(
                        text = "Vocalize command or type here...",
                        color = JarvisTextMuted,
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(max = 120.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, JarvisCyan.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = JarvisOnBackground,
                    unfocusedTextColor = JarvisOnBackground,
                    focusedContainerColor = JarvisBackground,
                    unfocusedContainerColor = JarvisBackground,
                    disabledContainerColor = JarvisBackground,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.width(4.dp))

            // Action: Voice Mic / Send
            if (textInput.trim().isEmpty() && selectedBitmap == null && selectedFileName == null) {
                // Mic Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(JarvisPurple, Color.Transparent)))
                        .border(1.dp, JarvisPurple, CircleShape)
                        .clickable(onClick = onTriggerVoiceInput),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice input protocol",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                // Send Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(JarvisCyan, Color.Transparent)))
                        .border(1.dp, JarvisCyan, CircleShape)
                        .clickable {
                            viewModel.sendMessage(textInput)
                            textInput = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Transmit command",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, context: Context) {
    val isUser = message.sender == "user"
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            // J.A.R.V.I.S. avatar placeholder
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, JarvisCyan.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = JarvisCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            // Optional Skill indicator
            if (!isUser && message.skillUsed != null) {
                Text(
                    text = "MATRIX: ${message.skillUsed.uppercase()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    color = JarvisCyan.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            // Message Bubble Card
            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) JarvisCyan.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f)
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isUser) JarvisCyan.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f)
                ),
                modifier = Modifier.widthIn(max = 300.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Optional attachment rendering in bubble
                    if (message.attachmentPath != null) {
                        if (message.attachmentType == "image") {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .size(180.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = "Visual attached asset",
                                    tint = JarvisCyan.copy(alpha = 0.4f),
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        } else if (message.attachmentType == "text") {
                            Row(
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(JarvisBackground)
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Article,
                                    contentDescription = null,
                                    tint = JarvisCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = message.attachmentPath,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Standard markdown message content
                    MarkdownText(text = message.text)

                    // Bubble control: Copy button for Jarvis
                    if (!isUser) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy message",
                                tint = JarvisCyan.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Jarvis Response", message.text)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Response compiled to clipboard.", Toast.LENGTH_SHORT).show()
                                    }
                            )
                        }
                    }
                }
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            // User Avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(JarvisCyan.copy(alpha = 0.2f))
                    .border(1.dp, JarvisCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = JarvisBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
