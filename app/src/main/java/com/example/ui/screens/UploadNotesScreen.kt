package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.StudyNote
import com.example.ui.components.DashedUploadZone
import com.example.ui.components.ErrorBanner
import com.example.ui.components.IconBadgeBox
import com.example.ui.components.PillBadge
import com.example.ui.components.StudyCard
import com.example.ui.theme.AcademicBlue
import com.example.ui.theme.AcademicBlueContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSoftSurface
import com.example.viewmodel.AsyncStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UploadNotesScreen(
    notes: List<StudyNote>,
    stagedFileName: String?,
    stagedFileType: String,
    stagedTitle: String,
    stagedText: String,
    uploadStatus: AsyncStatus,
    uploadSuccessNoteId: Long?,
    onDocumentPicked: (android.net.Uri) -> Unit,
    onTitleChanged: (String) -> Unit,
    onTextChanged: (String) -> Unit,
    onAnalyzeAndSave: () -> Unit,
    onDismissStatus: () -> Unit,
    onConfigureQuiz: (Long) -> Unit,
    onExplainTopic: (StudyNote, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onLoadSample: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onDocumentPicked(uri)
        }
    }

    var expandedNoteId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(uploadSuccessNoteId) {
        if (uploadSuccessNoteId != null) {
            expandedNoteId = uploadSuccessNoteId
            onDismissStatus()
        }
    }

    val isBusy = uploadStatus is AsyncStatus.Loading

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Upload Your Materials",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Upload PDF, TXT, or DOCX files—or paste notes. AI builds quizzes strictly from your content.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Upload Dropzone Card (Notate inspired)
        item {
            StudyCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DashedUploadZone(
                        onBrowseClick = {
                            filePicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "text/plain",
                                    "text/markdown",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                )
                            )
                        },
                        selectedFileName = stagedFileName,
                        isBusy = isBusy
                    )

                    if (uploadStatus is AsyncStatus.Loading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(IndigoSoftSurface)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.5.dp,
                                color = IndigoPrimary
                            )
                            Text(
                                text = uploadStatus.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IndigoPrimary
                            )
                        }
                    }

                    if (uploadStatus is AsyncStatus.Error) {
                        ErrorBanner(
                            message = uploadStatus.message,
                            onDismiss = onDismissStatus
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Or Paste Study Notes",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        androidx.compose.material3.TextButton(
                            onClick = onLoadSample,
                            modifier = Modifier.testTag("load_sample_note_button")
                        ) {
                            Text("Load Sample", color = IndigoPrimary)
                        }
                    }

                    OutlinedTextField(
                        value = stagedTitle,
                        onValueChange = onTitleChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_title_input"),
                        label = { Text("Note Title") },
                        placeholder = { Text("e.g. Biology Ch. 4 – Cell Division") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IndigoPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    OutlinedTextField(
                        value = stagedText,
                        onValueChange = onTextChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .testTag("note_body_input"),
                        label = { Text(if (stagedFileType != "PASTE") "Extracted Preview ($stagedFileType)" else "Study Notes") },
                        placeholder = { Text("Paste lecture notes, definitions, key facts, or textbook excerpts…") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IndigoPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stagedText.length} characters",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (stagedText.isNotEmpty() || stagedFileName != null) {
                            PillBadge(
                                text = stagedFileType,
                                backgroundColor = AcademicBlueContainer,
                                contentColor = AcademicBlue
                            )
                        }
                    }

                    Button(
                        onClick = onAnalyzeAndSave,
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("analyze_save_notes_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Analyze & Save Notes",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Saved Documents List (Your Documents)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Documents",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                PillBadge(
                    text = "${notes.size} saved",
                    backgroundColor = IndigoContainer,
                    contentColor = IndigoPrimary
                )
            }
        }

        if (notes.isEmpty()) {
            item {
                StudyCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Uploaded and pasted notes will appear here with extracted previews, topics, and key definitions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(notes, key = { it.id }) { note ->
                SavedNoteDocumentCard(
                    note = note,
                    expanded = expandedNoteId == note.id,
                    onToggleExpand = {
                        expandedNoteId = if (expandedNoteId == note.id) null else note.id
                    },
                    onConfigureQuiz = { onConfigureQuiz(note.id) },
                    onExplainTopic = { topic -> onExplainTopic(note, topic) },
                    onDelete = { onDeleteNote(note.id) }
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedNoteDocumentCard(
    note: StudyNote,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onConfigureQuiz: () -> Unit,
    onExplainTopic: (String) -> Unit,
    onDelete: () -> Unit
) {
    val (bg, tint, icon) = when (note.fileType.uppercase()) {
        "PDF" -> Triple(AcademicBlueContainer, AcademicBlue, Icons.Rounded.PictureAsPdf)
        "DOCX" -> Triple(IndigoContainer, IndigoPrimary, Icons.Rounded.Description)
        else -> Triple(EmeraldContainer, EmeraldTeal, Icons.Rounded.Description)
    }
    val dateStr = SimpleDateFormat("M/d/yyyy", Locale.getDefault()).format(Date(note.createdAt))

    StudyCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_note_card_${note.id}"),
        onClick = onToggleExpand
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                IconBadgeBox(
                    icon = icon,
                    backgroundColor = bg,
                    iconTint = tint,
                    size = 42.dp,
                    cornerRadius = 12.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${note.fileName} • $dateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                PillBadge(text = note.fileType, backgroundColor = bg, contentColor = tint)
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse details" else "Expand details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (note.topics.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    note.topics.take(if (expanded) 10 else 3).forEach { topic ->
                        Surface(
                            onClick = { onExplainTopic(topic) },
                            shape = RoundedCornerShape(999.dp),
                            color = IndigoSoftSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = IndigoPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = topic,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IndigoPrimary
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (note.summary.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = IndigoSoftSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "AI Summary",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IndigoPrimary
                                )
                                Text(
                                    text = note.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (note.concepts.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Key Concepts & Definitions",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            note.concepts.take(5).forEach { c ->
                                Text(
                                    text = "• ${c.term}: ${c.definition}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Extracted Text Preview",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = note.contentText.take(450) +
                                    if (note.contentText.length > 450) "…" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onConfigureQuiz,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("note_configure_quiz_${note.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Configure Quiz", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onExplainTopic(note.topics.firstOrNull() ?: note.title) },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Explain")
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_note_${note.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete note",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
