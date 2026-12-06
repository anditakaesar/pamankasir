package com.anditakaesar.pamankasir.data.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

data class PairedPrinterDevice(
    val name: String,
    val address: String,
)

class BluetoothPrinterManager(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasBluetoothPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getSavedPrinter(): PairedPrinterDevice? {
        val address = prefs.getString(KEY_ADDRESS, null) ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: "Thermal Printer"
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
        if (!hasBluetoothPermission()) {
            return Result.failure(IllegalStateException("Bluetooth permission is required"))
        }
        val adapter = getBluetoothAdapter()
            ?: return Result.failure(IllegalStateException("Bluetooth is not supported on this device"))
        if (!adapter.isEnabled) {
            return Result.failure(IllegalStateException("Please turn on Bluetooth"))
        }

        val devices = adapter.bondedDevices
            ?.map { device ->
                PairedPrinterDevice(
                    name = device.name?.takeIf { it.isNotBlank() } ?: "Unknown Device",
                    address = device.address,
                )
            }
            ?.sortedBy { it.name.lowercase() }
            ?: emptyList()

        return Result.success(devices)
    }

    @SuppressLint("MissingPermission")
    suspend fun printReceipt(receipt: ReceiptData): Result<Unit> = withContext(Dispatchers.IO) {
        if (!hasBluetoothPermission()) {
            return@withContext Result.failure(IllegalStateException("Bluetooth permission is required"))
        }
        val saved = getSavedPrinter()
            ?: return@withContext Result.failure(IllegalStateException("No printer selected. Configure one in More → Thermal Printer"))
        val adapter = getBluetoothAdapter()
            ?: return@withContext Result.failure(IllegalStateException("Bluetooth is not supported on this device"))
        if (!adapter.isEnabled) {
            return@withContext Result.failure(IllegalStateException("Please turn on Bluetooth"))
        }

        runCatching {
            val device = adapter.getRemoteDevice(saved.address)
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.use { rfcomm ->
                rfcomm.connect()
                val bytes = ReceiptFormatter.buildEscPosBytes(receipt)
                rfcomm.outputStream.write(bytes)
                rfcomm.outputStream.flush()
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
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }
}
