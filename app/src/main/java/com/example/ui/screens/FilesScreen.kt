package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.JarvisViewModel
import com.example.ui.theme.*

data class LocalDoc(
    val id: String,
    val title: String,
    val text: String,
    val fileSize: String,
    val docType: String = "TXT"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
    viewModel: JarvisViewModel,
    onNavigateToChat: () -> Unit
) {
    val context = LocalContext.current
    val selectedFileName by viewModel.selectedFileName.collectAsState()

    var docTitleInput by remember { mutableStateOf("") }
    var docContentInput by remember { mutableStateOf("") }
    var isCreatingDoc by remember { mutableStateOf(false) }

    // Preloaded document list in local state
    val staticDocs = remember {
        mutableStateListOf(
            LocalDoc(
                id = "doc1",
                title = "Quantum Physics Thesis.pdf",
                text = "The quantum measurement problem concerns how (or if) wave function collapse occurs. The standard Copenhagen interpretation suggests collapse happens during observations. Hugh Everett's Many-Worlds theory asserts the wave function never collapses; instead, all possible outcomes occur in parallel branches of the multiverse.",
                fileSize = "1.2 MB",
                docType = "PDF"
            ),
            LocalDoc(
                id = "doc2",
                title = "Project Stark-Core Specs.txt",
                text = "The Arc Reactor uses palladium core decay combined with particle acceleration rings to output approximately 3 gigajoules per second of electricity. The plasma thermal exhaust requires magnetic containment matrices using super-conducting coils operating at critical temperatures under 15 Kelvin.",
                fileSize = "45 KB",
                docType = "TXT"
            ),
            LocalDoc(
                id = "doc3",
                title = "Global Climate Briefing.pdf",
                text = "Global average surface temperature changes show anomalies between 1.1 and 1.25 degrees Celsius above pre-industrial lines. Feedback loops including arctic albedo reduction and sub-permafrost methane release are accelerating warming curves beyond typical exponential projections.",
                fileSize = "3.1 MB",
                docType = "PDF"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisBackground)
            .safeDrawingPadding()
    ) {
        // Files Header
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "SEMANTIC DOCUMENT MATRIX",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = JarvisCyan,
                    letterSpacing = 2.sp
                )
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = JarvisBackground
            )
        )

        if (isCreatingDoc) {
            // New Document Creator Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, JarvisCyan.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "REGISTER NEW DOCUMENT CORES",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = JarvisCyan
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = docTitleInput,
                    onValueChange = { docTitleInput = it },
                    placeholder = { Text("Document name (e.g. Thesis.txt)", color = JarvisTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = JarvisOnBackground,
                        unfocusedTextColor = JarvisOnBackground,
                        focusedContainerColor = JarvisBackground,
                        unfocusedContainerColor = JarvisBackground
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = docContentInput,
                    onValueChange = { docContentInput = it },
                    placeholder = { Text("Paste text or content details here...", color = JarvisTextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = JarvisOnBackground,
                        unfocusedTextColor = JarvisOnBackground,
                        focusedContainerColor = JarvisBackground,
                        unfocusedContainerColor = JarvisBackground
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { isCreatingDoc = false }) {
                        Text("CANCEL", color = JarvisTextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (docTitleInput.trim().isNotEmpty()) {
                                val bytes = docContentInput.trim().length
                                val formattedSize = if (bytes > 1024) "${bytes / 1024} KB" else "$bytes B"
                                staticDocs.add(
                                    LocalDoc(
                                        id = "doc_${System.currentTimeMillis()}",
                                        title = docTitleInput.trim(),
                                        text = docContentInput.trim(),
                                        fileSize = formattedSize
                                    )
                                )
                                isCreatingDoc = false
                                docTitleInput = ""
                                docContentInput = ""
                                Toast.makeText(context, "Document added to database.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan)
                    ) {
                        Text("REGISTER", color = Color.Black)
                    }
                }
            }
        } else {
            // Document List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AVAILABLE DATABASE LOGS",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = JarvisCyan
                        )
                        Button(
                            onClick = { isCreatingDoc = true },
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ADD DOC", fontSize = 11.sp)
                        }
                    }
                }

                items(staticDocs) { doc ->
                    val isSelected = selectedFileName == doc.title
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (isSelected) JarvisCyan else JarvisCyan.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) JarvisCyan.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (doc.docType == "PDF") Icons.Default.PictureAsPdf else Icons.Default.Article,
                                        contentDescription = null,
                                        tint = if (doc.docType == "PDF") JarvisError else JarvisCyan,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = doc.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${doc.docType} • ${doc.fileSize}",
                                            fontSize = 11.sp,
                                            color = JarvisTextMuted,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) {
                                            viewModel.selectFile(null, null)
                                        } else {
                                            viewModel.selectFile(doc.title, doc.text)
                                        }
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = JarvisCyan)
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = doc.text,
                                fontSize = 12.sp,
                                color = JarvisOnBackground.copy(alpha = 0.8f),
                                maxLines = 3,
                                lineHeight = 16.sp
                            )

                            if (isSelected) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.sendMessage("Summarize this document and present an Executive Briefing.")
                                            onNavigateToChat()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCyan),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Summarize, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SUMMARIZE", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    
                                    Button(
                                        onClick = {
                                            viewModel.sendMessage("Analyze this document and help me compile code based on it.")
                                            onNavigateToChat()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = JarvisPurple),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Code, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("COMPILE CODE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(48.dp)) // Padding for bottom navbar
    }
}
