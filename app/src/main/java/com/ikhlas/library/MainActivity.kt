
package com.ikhlas.library

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    companion object {
        private const val ADMIN_PIN = "2580"
        private const val PICK_PDF = 1001
    }

    private val green = Color.rgb(25, 110, 65)
    private val light = Color.rgb(245, 250, 245)

    private var selectedCategory: Category? = null
    private var isAdmin = false
    private var pendingCategory: Category? = null

    data class Category(
        val name: String,
        val folder: String,
        val pashto: String
    )

    data class Book(
        val name: String,
        val assetPath: String? = null,
        val localFile: File? = null
    )

    private val categories = listOf(
        Category("Anatomy 1", "anatomy", "اناتومي"),
        Category("Microbiology 1", "microbiology", "مایکروبیولوژي"),
        Category("Nursing Fundamentals 1", "fundamentals", "د نرسنګ اساسات"),
        Category("Community Health 1", "community", "عامه روغتیا"),
        Category("Applications 1", "applications", "اپلېکېشنز"),
        Category("Islamic Studies 1", "islamic", "اسلامي زده کړې")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    // اصلي پاڼه

    private fun showHome() {
        selectedCategory = null

        val root = createRoot()
        addHeader(root)

        addText(root, "د کتابونو کټګورۍ", 21f, green, true)

        categories.forEach { category ->
            val button = makeButton(
                "${category.pashto}\n${category.name}"
            )

            button.setOnClickListener {
                showBooks(category)
            }

            root.addView(button)
        }

        root.addView(space(15))

        val adminButton = makeButton("🔐 د مدیر برخه")

        adminButton.setOnClickListener {
            showAdminLogin()
        }

        root.addView(adminButton)

        addFooter(root)
        setScreen(root)
    }

    // د مدیر امنیتي ننوتل

    private fun showAdminLogin() {

        val input = EditText(this).apply {
            hint = "امنیتي کوډ"
            inputType = 2 or 128
            gravity = Gravity.CENTER
            textSize = 20f
        }

        AlertDialog.Builder(this)
            .setTitle("د مدیر ننوتل")
            .setMessage("د مدیر امنیتي کوډ ولیکئ")
            .setView(input)
            .setPositiveButton("داخلېدل") { _, _ ->

                if (input.text.toString() == ADMIN_PIN) {
                    isAdmin = true
                    showAdminPanel()
                } else {
                    Toast.makeText(
                        this,
                        "امنیتي کوډ ناسم دی!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("لغوه", null)
            .show()
    }

    // د مدیر مدیریت پاڼه

    private fun showAdminPanel() {

        val root = createRoot()
        addHeader(root)

        addText(
            root,
            "د مدیر مدیریت سیستم",
            23f,
            green,
            true
        )

        addText(
            root,
            "د کتابونو د مدیریت لپاره مضمون وټاکئ",
            15f,
            Color.DKGRAY,
            false
        )

        categories.forEach { category ->

            val button = makeButton(
                "${category.pashto}\n${category.name}"
            )

            button.setOnClickListener {
                showAdminBooks(category)
            }

            root.addView(button)
        }

        val logout = makeButton("له مدیر برخې وتل")

        logout.setOnClickListener {
            isAdmin = false
            showHome()
        }

        root.addView(logout)
        setScreen(root)
    }

    // د مدیر له خوا د کتابونو مدیریت

    private fun showAdminBooks(category: Category) {

        val root = createRoot()

        addBackButton(root) {
            showAdminPanel()
        }

        addHeader(root)

        addText(
            root,
            category.pashto,
            23f,
            green,
            true
        )

        val addButton = makeButton("＋ نوی PDF کتاب زیاتول")

        addButton.setOnClickListener {
            pendingCategory = category
            pickPdf()
        }

        root.addView(addButton)

        addText(
            root,
            "د کتابونو لېست",
            18f,
            green,
            true
        )

        val books = getBooks(category)

        if (books.isEmpty()) {
            addText(
                root,
                "تر اوسه کتاب نشته.",
                16f,
                Color.DKGRAY,
                false
            )
        }

        books.forEach { book ->

            val card = createCard()

            val name = TextView(this).apply {
                text = "📖 ${book.name}"
                textSize = 15f
                setTextColor(green)
                setPadding(dp(8), dp(12), dp(8), dp(12))
            }

            card.addView(name)

            val open = makeButton("کتاب پرانیستل")

            open.setOnClickListener {
                openBook(book)
            }

            card.addView(open)

            if (book.localFile != null) {

                val delete = makeButton("🗑 کتاب حذفول")
                delete.setTextColor(Color.RED)

                delete.setOnClickListener {

                    AlertDialog.Builder(this)
                        .setTitle("د کتاب حذفول")
                        .setMessage("ایا دا کتاب حذف کړئ؟")
                        .setPositiveButton("هو") { _, _ ->

                            val deleted = book.localFile.delete()

                            Toast.makeText(
                                this,
                                if (deleted) "کتاب حذف شو" else "حذف ناکام شو",
                                Toast.LENGTH_SHORT
                            ).show()

                            showAdminBooks(category)
                        }
                        .setNegativeButton("نه", null)
                        .show()
                }

                card.addView(delete)
            }

            root.addView(card)
        }

        setScreen(root)
    }

    // د PDF انتخاب

    private fun pickPdf() {

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
        }

        startActivityForResult(intent, PICK_PDF)
    }

    @Deprecated("Legacy activity result API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_PDF && resultCode == RESULT_OK) {

            val uri = data?.data ?: return
            val category = pendingCategory ?: return

            try {

                val folder = File(
                    filesDir,
                    "books/${category.folder}"
                )

                if (!folder.exists()) {
                    folder.mkdirs()
                }

                var fileName = getFileName(uri)
                    .replace(
                        Regex("[^\\p{L}\\p{N}._ -]"),
                        "_"
                    )

                if (!fileName.endsWith(".pdf", true)) {
                    fileName += ".pdf"
                }

                val outputFile = File(
                    folder,
                    "${System.currentTimeMillis()}_$fileName"
                )

                contentResolver.openInputStream(uri).use { input ->

                    requireNotNull(input) {
                        "د فایل لوستل ممکن نه دي"
                    }

                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }

                Toast.makeText(
                    this,
                    "کتاب په بریالیتوب زیات شو",
                    Toast.LENGTH_LONG
                ).show()

                showAdminBooks(category)

            } catch (e: Exception) {

                Toast.makeText(
                    this,
                    "د کتاب زیاتولو کې ستونزه رامنځته شوه",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // د فایل نوم معلومول

    private fun getFileName(uri: Uri): String {

        var name = "Book.pdf"

        contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->

            if (cursor.moveToFirst()) {

                val index = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )

                if (index >= 0) {
                    name = cursor.getString(index) ?: name
                }
            }
        }

        return name
    }

    // د ټولو کتابونو لېست

    private fun getBooks(category: Category): List<Book> {

        val books = mutableListOf<Book>()

        val assetFiles = assets.list(
            "pdfs/${category.folder}"
        ) ?: emptyArray()

        assetFiles
            .filter { it.endsWith(".pdf", true) }
            .forEach { file ->

                books.add(
                    Book(
                        name = file,
                        assetPath = "pdfs/${category.folder}/$file"
                    )
                )
            }

        val folder = File(
            filesDir,
            "books/${category.folder}"
        )

        folder.listFiles()
            ?.filter {
                it.isFile && it.name.endsWith(".pdf", true)
            }
            ?.forEach { file ->

                books.add(
                    Book(
                        name = file.name.substringAfter("_"),
                        localFile = file
                    )
                )
            }

        return books
    }

    // د کتابونو د کاروونکو پاڼه

    private fun showBooks(category: Category) {

        selectedCategory = category

        val root = createRoot()

        addBackButton(root) {
            showHome()
        }

        addHeader(root)

        addText(
            root,
            category.pashto,
            23f,
            green,
            true
        )

        addText(
            root,
            category.name,
            16f,
            Color.DKGRAY,
            false
        )

        val books = getBooks(category)

        if (books.isEmpty()) {

            addText(
                root,
                "په دې کټګورۍ کې کتاب نشته.",
                16f,
                Color.DKGRAY,
                false
            )
        }

        books.forEach { book ->

            val button = makeButton("📖 ${book.name}")

            button.setOnClickListener {
                openBook(book)
            }

            root.addView(button)
        }

        addFooter(root)
        setScreen(root)
    }

    // د PDF کتاب پرانیستل

    private fun openBook(book: Book) {

        try {

            val file = book.localFile ?: File(
                cacheDir,
                "library_${book.name}"
            ).also { outputFile ->

                assets.open(book.assetPath!!).use { input ->

                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }

            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(
                Intent.createChooser(
                    intent,
                    "PDF کتاب پرانیستل"
                )
            )

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "PDF نه پرانیستل کېږي. د PDF لوستونکی نصب کړئ.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // د ډیزاین او عمومي برخو دندې

    private fun createRoot(): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(18),
                dp(20),
                dp(18),
                dp(20)
            )

            setBackgroundColor(light)
        }
    }

    private fun setScreen(root: LinearLayout) {

        val scroll = ScrollView(this)

        scroll.isFillViewport = true
        scroll.addView(root)

        setContentView(scroll)
    }

    private fun addHeader(root: LinearLayout) {

        val title = TextView(this).apply {

            text = "اخلاص کتابتون"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            gravity = Gravity.CENTER

            setPadding(
                0,
                dp(15),
                0,
                dp(12)
            )
        }

        root.addView(title)

        addText(
            root,
            "د پښتو او انګلیسي کتابونو افلاین کتابتون",
            16f,
            Color.DKGRAY,
            false
        )

        root.addView(space(20))
    }

    private fun addFooter(root: LinearLayout) {

        root.addView(space(25))

        addText(
            root,
            "ترتیب کوونکی",
            15f,
            green,
            true
        )

        addText(
            root,
            "محمد ایوب شینواری",
            17f,
            Color.DKGRAY,
            true
        )
    }

    private fun addText(
        root: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ) {

        val text = TextView(this).apply {

            this.text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER

            setPadding(
                dp(5),
                dp(10),
                dp(5),
                dp(10)
            )

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }
        }

        root.addView(text)
    }

    private fun addBackButton(
        root: LinearLayout,
        action: () -> Unit
    ) {

        val button = makeButton("← بېرته")

        button.setOnClickListener {
            action()
        }

        root.addView(button)
    }

    private fun createCard(): LinearLayout {

        return LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            background = roundedBackground(Color.WHITE)
            elevation = dp(3).toFloat()

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(
                0,
                dp(7),
                0,
                dp(7)
            )

            layoutParams = params
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
    }

    private fun makeButton(value: String): TextView {

        return TextView(this).apply {

            text = value
            textSize = 16f
            setTextColor(green)
            gravity = Gravity.CENTER

            setPadding(
                dp(12),
                dp(16),
                dp(12),
                dp(16)
            )

            background = roundedBackground(Color.WHITE)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(
                0,
                dp(7),
                0,
                dp(7)
            )

            layoutParams = params
        }
    }

    private fun roundedBackground(color: Int): GradientDrawable {

        return GradientDrawable().apply {

            setColor(color)
            cornerRadius = dp(14).toFloat()

            setStroke(
                dp(1),
                Color.rgb(220, 235, 220)
            )
        }
    }

    private fun space(value: Int): View {

        return View(this).apply {

            layoutParams = LinearLayout.LayoutParams(
                1,
                dp(value)
            )
        }
    }

    private fun dp(value: Int): Int {

        return (
            value * resources.displayMetrics.density
        ).toInt()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {

        if (isAdmin) {
            showAdminPanel()
        } else if (selectedCategory != null) {
            showHome()
        } else {
            super.onBackPressed()
        }
    }
}
