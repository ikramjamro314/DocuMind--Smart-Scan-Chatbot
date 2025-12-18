package com.example.documind.data.Repository

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.IntentSender
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.net.toUri
import com.example.documind.data.local.Repository.DocumentRepository
import com.example.documind.data.local.model.Document
import com.example.documind.domain.Model.PdfPage
import com.example.documind.domain.Repository.HomeRepository
import com.example.documind.presentation.viewModels.ChatViewModel
import com.google.ai.client.generativeai.GenerativeModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions.SCANNER_MODE_FULL
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.toString


class HomeRepositoryImpl @Inject constructor(
    private val context: Context,
    private val docRepo: DocumentRepository
) : HomeRepository {

    override suspend fun scanDocument(activity: Activity): Result<IntentSender> {
        return try {
            suspendCancellableCoroutine { cont ->

                val options = GmsDocumentScannerOptions.Builder()
                    .setPageLimit(1)
                    .setGalleryImportAllowed(true)
                    .setResultFormats(
                        GmsDocumentScannerOptions.RESULT_FORMAT_JPEG
                    )
                    .setScannerMode(SCANNER_MODE_FULL)
                    .build()

                val scanner = GmsDocumentScanning.getClient(options)

                scanner.getStartScanIntent(activity)
                    .addOnSuccessListener { intentSender ->
                        cont.resume(Result.success(intentSender))
                    }
                    .addOnFailureListener {
                        cont.resume(Result.failure(Exception("Document Scan Failed!")))
                    }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Document Scan Failed!"))
        }
    }

    @SuppressLint("UseKtx")
    override fun extractPagesFromPdf(fileUri: Uri): Flow<List<PdfPage>> = flow {

        val imageUris = mutableListOf<PdfPage>()
        val pdfName = getPdfNameFromPicker(fileUri)
        val safeName = pdfName.removeSuffix(".pdf")

        val parcel = context.contentResolver.openFileDescriptor(fileUri, "r") ?: return@flow

        val renderer = PdfRenderer(parcel)

        try {

            for (i in 0 until renderer.pageCount) {
                val bitmap = withContext(Dispatchers.IO) {
                    val page = renderer.openPage(i)

                    val bmp = Bitmap.createBitmap(
                        page.width,
                        page.height,
                        Bitmap.Config.ARGB_8888
                    )

                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()

                    bmp
                }
                // 🔹 Save bitmap to cache & get URI
                val imageUri = saveBitmapToCache(bitmap, "pdf_${safeName}_page_${i + 1}")

                val pageModel = PdfPage(
                    imageUri = imageUri,
                    displayName = "$safeName – Page ${i + 1}"
                )

                imageUris.add(pageModel)

                emit(imageUris.toList())
            }
        } finally {
            renderer.close()
            parcel.close()
        }
    }
    private fun getPdfNameFromPicker(uri: Uri): String {
        var fileName = "document.pdf"

        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                fileName = cursor.getString(0)
            }
        }

        return fileName
    }

    private fun saveBitmapToCache(bitmap: Bitmap, fileName: String): Uri {
        val cacheDir = File(context.cacheDir, "pdf_pages")
        if (!cacheDir.exists()) cacheDir.mkdirs()

        val file = File(cacheDir, "$fileName.png")

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        return file.toUri()
    }


    override suspend fun extractTextFromScannedDoc(
        imageUri: Uri,
        onProgress: (Int) -> Unit,
        docName: String,
        profileId: String,
    ): Result<String> {
        return suspendCancellableCoroutine { cont ->
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val bitmap = BitmapFactory.decodeStream(inputStream)

                if (profileId.isEmpty()) {
                    cont.resume(Result.failure(Exception("Incorrect ProfileId")))
                    return@suspendCancellableCoroutine
                }

                if (bitmap == null) {
                    cont.resume(Result.failure(Exception("Unable to decode image")))
                    return@suspendCancellableCoroutine
                }

                val image = InputImage.fromBitmap(bitmap, 0)

                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

                onProgress(10)

                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        val blocks = visionText.textBlocks
                        val totalBlocks = maxOf(blocks.size, 1)

                        onProgress(40)

                        val sb = StringBuilder()

                        blocks.forEachIndexed { index, block ->
                            sb.append(formatText(block.text))
                            sb.append("\n\n")

                            val pct = 40 + ((index + 1) * 60 / totalBlocks)
                            onProgress(pct)
                        }

                        onProgress(100)
                        val current = getSimpleDateString(System.currentTimeMillis())
                        val doc = Document(
                            ownerProfileId = profileId,
                            title = docName,
                            txt = sb.toString(),
                            createdAt = current
                        )
                        CoroutineScope(Dispatchers.IO).launch {
                            docRepo.saveDoc(doc)
                        }
                        if (cont.isActive) {
                            cont.resume(Result.success(sb.toString()))
                        }
                    }
                    .addOnFailureListener { e ->
                        if (cont.isActive) cont.resume(Result.failure(e))
                    }

            } catch (e: Exception) {
                if (cont.isActive) cont.resume(Result.failure(e))
            }
        }
    }


    private fun getSimpleDateString(timestamp: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp

        val dayFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        return "${dayFormat.format(cal.time)} " +
                " • ${timeFormat.format(cal.time)}"
    }

    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = "AIzaSyCkXlXFNSZ4nKCpinmGbF1V-5HTaCvIsW0"
    )

    override suspend fun handleChat(
        documentText: String,
        question: String
    ): Result<String> {
        return try {
            val safeDoc = documentText
                .take(4000)
                .replace(Regex("[^\\p{ASCII}\\n]"), "")
                .replace("\"", "\\\"")

            val prompt = """
            You are an AI assistant helping the user understand a document.
            You may use:
            - The document content
             - Your own general knowledge

Only for these purposes:
- Summarizing the document or its sections
- Explaining or clarifying concepts mentioned in the document
- Defining terms that appear in the document
- Rewriting content for clarity
- Extracting insights that are directly derived from the document

Rules:
1. Do NOT invent any new factual information that is not directly related to the document.
2. If the user asks about something completely outside the document, reply with:
   "Note: This question is outside the document's scope, but here is a general explanation."
   → then give a short, general, safe explanation (no fabricated facts).
3. If the answer cannot be inferred or reasonably supported using the document and general knowledge, reply:
   "This information is not available in the document."

Document content: safe Content
${safeDoc}

User question:
${question}
""".trimIndent()

            val response = withContext(Dispatchers.IO) { model.generateContent(prompt) }

            Log.d("CHAT_RESPONSE", response.toString())
            Result.success(response.text ?: "No response")
        } catch (e: Exception) {
            Log.d("CHAT_RESPONSE", e.message.toString())
            Result.failure(Exception("Failed to Chat! ${e.message}"))
        }
    }

    override suspend fun deleteDoc(id: Int) {
        docRepo.deleteDoc(id)
    }

    override fun getCount(profileId: String): Flow<Int> {
        return docRepo.getCount(profileId)
    }

    override fun getAllDoc(profileId: String): Flow<List<Document>> {
        return docRepo.getAllDoc(profileId)
    }

    private fun formatText(text: String): String {
        return text
            // Fix "1.\ntext" → "1. text"
            .replace(Regex("(\\d+)\\.\\s*\n"), "$1. ")
            // Fix bullet "\n•\ntext" → "• text"
            .replace(Regex("•\\s*\n"), "• ")
            // Remove double newlines
            .replace(Regex("\n{2,}"), "\n")
    }

}

