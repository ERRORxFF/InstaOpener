package com.errorxff.instaopener

import android.app.AlertDialog
import android.app.DownloadManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.errorxff.instaopener.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ShortcutAdapter
    private var shortcuts = mutableListOf<ShortcutModel>()

    private val homeUrl = "https://www.instagram.com/"
    private var backPressedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWebView()
        setupShortcutBar()
        setupToolbar()

        binding.webView.loadUrl(homeUrl)
    }

    // ---------- WebView setup ----------

    private fun setupWebView() {
        val webView: WebView = binding.webView
        val settings: WebSettings = webView.settings

        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.setSupportZoom(true)
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT

        // Mobile user agent so Instagram serves its proper mobile web layout
        settings.userAgentString =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36 Instagram"

        // Keep login sessions / cookies persistent across app restarts
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.swipeRefresh.isRefreshing = false
                updateNavButtons()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                binding.progressBar.progress = newProgress
                binding.progressBar.visibility =
                    if (newProgress in 1..99) android.view.View.VISIBLE else android.view.View.GONE
            }
        }

        // Handle downloads (photos/videos/reels the user tries to save)
        webView.setDownloadListener { url, _, contentDisposition, mimeType, _ ->
            try {
                val request = DownloadManager.Request(Uri.parse(url))
                request.setMimeType(mimeType)
                val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                val dm = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                dm.enqueue(request)
                Toast.makeText(this, "Downloading $fileName", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Download failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Pull-to-refresh
        binding.swipeRefresh.setOnRefreshListener {
            webView.reload()
        }
    }

    // ---------- Top toolbar (back / forward / home / refresh) ----------

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener {
            if (binding.webView.canGoBack()) binding.webView.goBack()
        }
        binding.btnForward.setOnClickListener {
            if (binding.webView.canGoForward()) binding.webView.goForward()
        }
        binding.btnHome.setOnClickListener {
            binding.webView.loadUrl(homeUrl)
        }
        binding.btnRefresh.setOnClickListener {
            binding.webView.reload()
        }
        updateNavButtons()
    }

    private fun updateNavButtons() {
        binding.btnBack.alpha = if (binding.webView.canGoBack()) 1f else 0.4f
        binding.btnForward.alpha = if (binding.webView.canGoForward()) 1f else 0.4f
    }

    // ---------- Bottom shortcut bar (your instant link opener buttons) ----------

    private fun setupShortcutBar() {
        shortcuts = ShortcutStore.load(this)

        adapter = ShortcutAdapter(
            shortcuts,
            onClick = { shortcut -> binding.webView.loadUrl(shortcut.url) },
            onLongClick = { shortcut, position -> confirmDelete(shortcut, position) }
        )

        binding.shortcutRecycler.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.shortcutRecycler.adapter = adapter

        binding.btnAddShortcut.setOnClickListener { showAddShortcutDialog() }
    }

    private fun showAddShortcutDialog() {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_add_shortcut, null)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etUrl = dialogView.findViewById<EditText>(R.id.etUrl)

        AlertDialog.Builder(this)
            .setTitle(R.string.add_shortcut)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = etName.text.toString().trim()
                var url = etUrl.text.toString().trim()

                if (name.isEmpty() || url.isEmpty()) {
                    Toast.makeText(this, "Name and URL are required", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://$url"
                }

                shortcuts.add(ShortcutModel(name, url))
                ShortcutStore.save(this, shortcuts)
                adapter.updateData(shortcuts)
                binding.shortcutRecycler.scrollToPosition(shortcuts.size - 1)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirmDelete(shortcut: ShortcutModel, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Remove shortcut?")
            .setMessage("Delete \"${shortcut.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                if (position in shortcuts.indices) {
                    shortcuts.removeAt(position)
                    ShortcutStore.save(this, shortcuts)
                    adapter.updateData(shortcuts)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    // ---------- Back button: navigate WebView history, then confirm exit ----------

    override fun onBackPressed() {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack()
            return
        }
        if (backPressedOnce) {
            super.onBackPressed()
            return
        }
        backPressedOnce = true
        Toast.makeText(this, R.string.exit_confirm, Toast.LENGTH_SHORT).show()
        binding.webView.postDelayed({ backPressedOnce = false }, 2000)
    }
}
