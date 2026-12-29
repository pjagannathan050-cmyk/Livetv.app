package com.example.livetv

import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private val PLAYLIST_URL = "https://iptv-org.github.io/iptv/languages/tam.m3u"

    private var player: ExoPlayer? = null
    private val names = ArrayList<String>()
    private val urls = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.HORIZONTAL

        val list = ListView(this)
        val listWidth = (360 * resources.displayMetrics.density).toInt()
        list.layoutParams = LinearLayout.LayoutParams(listWidth, ViewGroup.LayoutParams.MATCH_PARENT)

        val playerView = PlayerView(this)
        playerView.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)

        root.addView(list)
        root.addView(playerView)
        setContentView(root)

        val exo = ExoPlayer.Builder(this).build()
        player = exo
        playerView.player = exo

        list.setOnItemClickListener { _, _, position, _ ->
            exo.setMediaItem(MediaItem.fromUri(urls[position]))
            exo.prepare()
            exo.play()
        }

        thread {
            try {
                val text = URL(PLAYLIST_URL).readText()
                parse(text)
                runOnUiThread {
                    list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
                    list.requestFocus()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Playlist load failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun parse(text: String) {
        var currentName: String? = null
        for (raw in text.lines()) {
            val line = raw.trim()
            if (line.startsWith("#EXTINF")) {
                currentName = line.substringAfterLast(",").trim()
            } else if (line.isNotEmpty() && !line.startsWith("#") && currentName != null) {
                names.add(currentName)
                urls.add(line)
                currentName = null
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
    }
}
