package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream

sealed interface ExtractedDocument {
    data class TextContent(
        val fileName: String,
        val fileType: String, // "TXT" or "DOCX"
        val text: String
    ) : ExtractedDocument

    data class PdfContent(
        val fileName: String,
        val bytes: ByteArray,
        val localExtractedText: String = ""
    ) : ExtractedDocument

    data class Error(val message: String) : ExtractedDocument
}

object DocumentExtractor {
    private const val MAX_FILE_SIZE_BYTES = 15L * 1024L * 1024L // 15 MB

    suspend fun extract(context: Context, uri: Uri): ExtractedDocument =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val (fileName, fileSize) = queryFileMeta(context, uri)
                if (fileSize > MAX_FILE_SIZE_BYTES) {
                    return@withContext ExtractedDocument.Error(
                        "File is too large (${fileSize / (1024 * 1024)} MB). Please select a file under 15 MB."
                    )
                }

                val mime = resolver.getType(uri).orEmpty().lowercase()
                val lowerName = fileName.lowercase()

                val isPdf = mime == "application/pdf" || lowerName.endsWith(".pdf")
                val isDocx = mime.contains("wordprocessingml") || lowerName.endsWith(".docx")
                val isTxt = mime.startsWith("text/") || lowerName.endsWith(".txt") ||
                    lowerName.endsWith(".md") || lowerName.endsWith(".csv")

                if (!isPdf && !isDocx && !isTxt) {
                    return@withContext ExtractedDocument.Error(
                        "Unsupported file format. Please upload a PDF, TXT, MD, or DOCX file."
                    )
                }

                resolver.openInputStream(uri)?.use { stream ->
                    val bytes = readBoundedBytes(stream, MAX_FILE_SIZE_BYTES)
                        ?: return@withContext ExtractedDocument.Error(
                            "File exceeds the 15 MB limit."
                        )

                    if (bytes.isEmpty()) {
                        return@withContext ExtractedDocument.Error("The selected file is empty.")
                    }

                    when {
                        isPdf -> ExtractedDocument.PdfContent(
                            fileName = fileName,
                            bytes = bytes,
                            localExtractedText = extractPdfTextBestEffort(bytes)
                        )
                        isDocx -> {
                            val text = extractDocxText(bytes)
                            if (text.isBlank()) {
                                ExtractedDocument.Error("Could not find readable text inside this DOCX file.")
                            } else {
                                ExtractedDocument.TextContent(fileName, "DOCX", text)
                            }
                        }
                        else -> {
                            val text = String(bytes, StandardCharsets.UTF_8).trim()
                            if (text.isBlank()) {
                                ExtractedDocument.Error("This text file appears to be empty.")
                            } else {
                                ExtractedDocument.TextContent(fileName, "TXT", text)
                            }
                        }
                    }
                } ?: ExtractedDocument.Error("Unable to open the selected file.")
            } catch (e: Exception) {
                ExtractedDocument.Error(
                    e.localizedMessage ?: "Failed to read the selected document."
                )
            }
        }

    private fun queryFileMeta(context: Context, uri: Uri): Pair<String, Long> {
        var name = "study_notes"
        var size = -1L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }

    private fun readBoundedBytes(stream: InputStream, maxBytes: Long): ByteArray? {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0L
        while (true) {
            val read = stream.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) return null
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun extractDocxText(docxBytes: ByteArray): String {
        val xmlBytes = docxBytes.inputStream().use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name.equals("word/document.xml", ignoreCase = true)) {
                        val out = ByteArrayOutputStream()
                        val buf = ByteArray(4096)
                        var len = zip.read(buf)
                        while (len != -1) {
                            out.write(buf, 0, len)
                            len = zip.read(buf)
                        }
                        return@use out.toByteArray()
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
                null
            }
        } ?: return ""

        val sb = StringBuilder()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(xmlBytes.inputStream(), "UTF-8")

        var eventType = parser.eventType
        var insideTextNode = false
        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tagName = parser.name.orEmpty()
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when {
                        tagName.endsWith(":t") || tagName == "t" -> insideTextNode = true
                        tagName.endsWith(":tab") || tagName == "tab" -> sb.append('\t')
                        tagName.endsWith(":br") || tagName == "br" -> sb.append('\n')
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideTextNode) {
                        sb.append(parser.text)
                    }
                }
                XmlPullParser.END_TAG -> {
                    when {
                        tagName.endsWith(":t") || tagName == "t" -> insideTextNode = false
                        tagName.endsWith(":p") || tagName == "p" -> {
                            if (sb.isNotEmpty() && sb.last() != '\n') {
                                sb.append('\n')
                            }
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return sb.toString().replace(Regex("\n{3,}"), "\n\n").trim()
    }

    /**
     * Lightweight pure-Kotlin PDF text-stream extractor for uncompressed and FlateDecode text streams.
     * Falls back cleanly to empty string for scanned/encrypted PDFs so Gemini multimodal can read them.
     */
    private fun extractPdfTextBestEffort(pdfBytes: ByteArray): String {
        return try {
            val rawLatin = String(pdfBytes, StandardCharsets.ISO_8859_1)
            val collected = StringBuilder()

            val streamRegex = Regex("stream\\r?\\n([\\s\\S]*?)\\r?\\nendstream")
            streamRegex.findAll(rawLatin).forEach { match ->
                val slice = match.groupValues[1].toByteArray(StandardCharsets.ISO_8859_1)
                val decoded = tryInflate(slice) ?: slice
                val content = String(decoded, StandardCharsets.ISO_8859_1)
                if (content.contains("BT") && content.contains("ET")) {
                    // Extract literal strings inside (...) preceding Tj / TJ
                    Regex("\\(([^()\\\\]*(?:\\\\.[^()\\\\]*)*)\\)").findAll(content).forEach { strMatch ->
                        val cleaned = strMatch.groupValues[1]
                            .replace("\\n", "\n")
                            .replace("\\r", " ")
                            .replace("\\t", " ")
                            .replace("\\(", "(")
                            .replace("\\)", ")")
                            .replace("\\\\", "\\")
                        if (cleaned.any { it.isLetterOrDigit() }) {
                            collected.append(cleaned).append(' ')
                        }
                    }
                    collected.append('\n')
                }
            }
            val result = collected.toString()
                .replace(Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]"), " ")
                .replace(Regex(" {2,}"), " ")
                .replace(Regex("\n{3,}"), "\n\n")
                .trim()
            if (result.length >= 40) result else ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun tryInflate(data: ByteArray): ByteArray? = try {
        val inflater = java.util.zip.Inflater()
        inflater.setInput(data)
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        while (!inflater.finished()) {
            val count = inflater.inflate(buf)
            if (count == 0) {
                if (inflater.needsInput() || inflater.needsDictionary()) break
            } else {
                out.write(buf, 0, count)
            }
        }
        inflater.end()
        out.toByteArray().takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
        null
    }
}
