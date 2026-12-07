package com.anditakaesar.pamankasir.data.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.ui.state.loadAppLanguage
import com.anditakaesar.pamankasir.ui.state.withAppLocale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.UUID

data class PairedPrinterDevice(
    val name: String,
    val address: String,
)

class BluetoothPrinterManager(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun localizedContext(): Context = context.withAppLocale(loadAppLanguage(context))

    fun hasBluetoothPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getSavedPrinter(): PairedPrinterDevice? {
        val address = prefs.getString(KEY_ADDRESS, null) ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: localizedContext().getString(R.string.printer_default_name)
        return PairedPrinterDevice(name = name, address = address)
    }

    fun savePrinter(device: PairedPrinterDevice) {
        prefs.edit()
            .putString(KEY_NAME, device.name)
            .putString(KEY_ADDRESS, device.address)
            .apply()
    }

    fun clearSavedPrinter() {
        prefs.edit().remove(KEY_NAME).remove(KEY_ADDRESS).apply()
    }

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): Result<List<PairedPrinterDevice>> {
        val lctx = localizedContext()
        if (!hasBluetoothPermission()) {
            return Result.failure(IllegalStateException(lctx.getString(R.string.printer_permission_required)))
        }
        val adapter = getBluetoothAdapter()
            ?: return Result.failure(IllegalStateException(lctx.getString(R.string.printer_bt_unsupported)))
        if (!adapter.isEnabled) {
            return Result.failure(IllegalStateException(lctx.getString(R.string.printer_bt_turn_on)))
        }

        val devices = adapter.bondedDevices
            ?.map { device ->
                PairedPrinterDevice(
                    name = device.name?.takeIf { it.isNotBlank() } ?: lctx.getString(R.string.printer_unknown_device),
                    address = device.address,
                )
            }
            ?.sortedBy { it.name.lowercase() }
            ?: emptyList()

        return Result.success(devices)
    }

    @SuppressLint("MissingPermission")
    suspend fun printReceipt(receipt: ReceiptData): Result<Unit> = withContext(Dispatchers.IO) {
        val lctx = localizedContext()
        if (!hasBluetoothPermission()) {
            return@withContext Result.failure(IllegalStateException(lctx.getString(R.string.printer_permission_required)))
        }
        val saved = getSavedPrinter()
            ?: return@withContext Result.failure(IllegalStateException(lctx.getString(R.string.printer_bt_none_configured)))
        val adapter = getBluetoothAdapter()
            ?: return@withContext Result.failure(IllegalStateException(lctx.getString(R.string.printer_bt_unsupported)))
        if (!adapter.isEnabled) {
            return@withContext Result.failure(IllegalStateException(lctx.getString(R.string.printer_bt_turn_on)))
        }

        runCatching {
            val device = adapter.getRemoteDevice(saved.address)
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.use { rfcomm ->
                rfcomm.connect()
                delay(CONNECT_SETTLE_DELAY_MS)
                val bytes = ReceiptFormatter.buildEscPosBytes(receipt, ReceiptLabels.fromContext(lctx))
                val output = rfcomm.outputStream
                var offset = 0
                while (offset < bytes.size) {
                    val count = minOf(WRITE_CHUNK_SIZE_BYTES, bytes.size - offset)
                    output.write(bytes, offset, count)
                    output.flush()
                    offset += count
                    if (offset < bytes.size) {
                        delay(CHUNK_WRITE_DELAY_MS)
                    }
                }
                // Allow the Bluetooth RFCOMM stack to finish transmitting before closing the socket.
                delay(POST_FLUSH_DRAIN_DELAY_MS)
            }
        }
    }

    private fun getBluetoothAdapter(): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    companion object {
        private const val PREFS_NAME = "paman_kasir_printer"
        private const val KEY_NAME = "printer_name"
        private const val KEY_ADDRESS = "printer_address"
        private const val CONNECT_SETTLE_DELAY_MS = 100L
        private const val WRITE_CHUNK_SIZE_BYTES = 512
        private const val CHUNK_WRITE_DELAY_MS = 20L
        private const val POST_FLUSH_DRAIN_DELAY_MS = 500L
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }
}
