package com.ward.pingchecker

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

class MainActivity : AppCompatActivity() {

    // ✅ TCP ping (работает с VPN)
    suspend fun tcpPing(host: String, port: Int): String = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        return@withContext try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), 3000)
            }
            val time = System.currentTimeMillis() - start
            "Ping: $time ms"
        } catch (e: Exception) {
            "Error"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 🔽 FIX под вырез (notch)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1️⃣ UI элементы
        val button = findViewById<Button>(R.id.btnPing)
        val text = findViewById<TextView>(R.id.txtResult)
        val recycler = findViewById<RecyclerView>(R.id.recyclerView)

        // 2️⃣ Список серверов (с портами!)
        val servers = mutableListOf(
            // 🇷🇺 локальные / почти всегда доступны
            Server("Poland [*CIDR]", "46.235.189.248", 443),
            Server("Russia [*CIDR] VK", "5.188.143.49", 443),
            Server("Yandex", "yandex.ru", 80),
            Server("VK", "vk.com", 80),
            Server("Mail", "mail.ru", 80),
            Server("Ozon", "ozon.ru", 80),
            Server("Sberbank", "sberbank.ru", 80),
            Server("Gosuslugi", "gosuslugi.ru", 80),
            Server("MTS", "mts.ru", 80),

            // 🌍 глобальные (часто требуют VPN)
            Server("Google", "google.com", 80),
            Server("YouTube", "youtube.com", 80),
            Server("Wikipedia", "wikipedia.org", 80),
            Server("Instagram", "instagram.com", 80),
            Server("SmartMath", "smartmath.rf.gd", 80),

            // 🌐 инфраструктура
            Server("Cloudflare DNS", "1.1.1.1", 53),
            Server("Google DNS", "8.8.8.8", 53),
                
            // 🧪 дополнительные тесты
            Server("GitHub", "github.com", 80),
        )

        // 3️⃣ RecyclerView
        val adapter = ServerAdapter(servers)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // 4️⃣ Кнопка
        button.setOnClickListener {
            lifecycleScope.launch {
                text.text = "Testing..."
        
                val jobs = servers.mapIndexed { index, server ->
                    async {
                        withContext(Dispatchers.Main) {
                            server.result = "Testing..."
                            adapter.notifyItemChanged(index)
                        }
                
                        val result = tcpPing(server.host, server.port)
                
                        withContext(Dispatchers.Main) {
                            server.result = result
                            server.isAvailable = !result.contains("Error")
                            adapter.notifyItemChanged(index)
                        }
                    }
                }
        
                jobs.awaitAll()
        
                text.text = "Done"
            }
        }
    }
}

data class Server(
    val name: String,
    val host: String,
    val port: Int,
    var result: String = "...",
    var isAvailable: Boolean? = null
)