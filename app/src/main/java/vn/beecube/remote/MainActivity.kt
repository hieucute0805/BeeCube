package vn.beecube.remote

import android.app.Activity
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private var irManager: ConsumerIrManager? = null
    private lateinit var statusMessage: TextView
    private lateinit var irStatus: TextView

    // Mã NEC lấy nguyên văn từ CSV người dùng cung cấp.
    private val commands = mapOf(
        "up" to "807FA05F",
        "down" to "807F20DF",
        "left" to "807F40BF",
        "right" to "807F50AF",
        "ok" to "807F609F",
        "settings" to "807F30CF",
        "exit" to "807FC03F",
        "zoom_in" to "807F906F",
        "zoom_out" to "807F807F",
        "power" to "807F00FF",
        "other" to "807F02FD"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusMessage = findViewById(R.id.statusMessage)
        irStatus = findViewById(R.id.irStatus)
        irManager = getSystemService(CONSUMER_IR_SERVICE) as? ConsumerIrManager

        updateIrStatus()
        bind(R.id.btnUp, "up", "Lên")
        bind(R.id.btnDown, "down", "Xuống")
        bind(R.id.btnLeft, "left", "Trái")
        bind(R.id.btnRight, "right", "Phải")
        bind(R.id.btnOk, "ok", "OK")
        bind(R.id.btnSettings, "settings", "Cài đặt")
        bind(R.id.btnExit, "exit", "Thoát")
        bind(R.id.btnZoomIn, "zoom_in", "Zoom +")
        bind(R.id.btnZoomOut, "zoom_out", "Zoom -")
        bind(R.id.btnPower, "power", "Tắt nguồn")

        findViewById<TextView>(R.id.btnOther).setOnClickListener {
            sendCommand("other", "Lệnh khác")
        }
    }

    private fun updateIrStatus() {
        val hasEmitter = irManager?.hasIrEmitter() == true
        irStatus.text = if (hasEmitter) "● IR sẵn sàng" else "● Không có IR"
        statusMessage.text = if (hasEmitter) {
            "Đã phát hiện bộ phát hồng ngoại trên điện thoại."
        } else {
            "Không phát hiện mắt hồng ngoại. Bạn cần điện thoại có IR blaster hoặc bộ phát IR ngoài tương thích."
        }
    }

    private fun bind(viewId: Int, commandKey: String, label: String) {
        findViewById<Button>(viewId).setOnClickListener {
            sendCommand(commandKey, label)
        }
    }

    private fun sendCommand(commandKey: String, label: String) {
        val code = commands[commandKey]
        if (code.isNullOrBlank()) {
            showStatus("$label: CSV không có mã lệnh.")
            return
        }

        val manager = irManager
        if (manager == null || !manager.hasIrEmitter()) {
            showStatus("Không có bộ phát IR trên thiết bị. Mã $code chưa được gửi.")
            Toast.makeText(this, "Thiết bị không hỗ trợ phát hồng ngoại", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val pattern = buildNecPattern(code)
            manager.transmit(38_000, pattern)
            showStatus("Đã gửi: $label  •  $code")
        } catch (exception: Exception) {
            showStatus("Gửi lệnh thất bại: ${exception.message ?: "Lỗi không xác định"}")
        }
    }

    // NEC: header 9000/4500 us, 32 bit LSB-first, mark 560 us.
    private fun buildNecPattern(hexCode: String): IntArray {
        val value = hexCode.toLong(16)
        val pattern = ArrayList<Int>(68)
        pattern.add(9000)
        pattern.add(4500)

        for (bitIndex in 0 until 32) {
            val bit = (value shr bitIndex) and 1L
            pattern.add(560)
            pattern.add(if (bit == 1L) 1690 else 560)
        }

        pattern.add(560)
        return pattern.toIntArray()
    }

    private fun showStatus(message: String) {
        statusMessage.text = message
    }
}
