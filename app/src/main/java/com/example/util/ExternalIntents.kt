package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

object ExternalIntents {

    fun openWhatsApp(context: Context, rawPhone: String, message: String) {
        val digits = rawPhone.filter { it.isDigit() }
        val normalized = if (digits.length == 10) "91$digits" else digits
        if (normalized.isEmpty()) {
            Toast.makeText(context, "Shop WhatsApp number is not configured.", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = Uri.parse("https://wa.me/$normalized?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No browser or WhatsApp app found to open chat.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUpiPayment(
        context: Context,
        upiId: String,
        payeeName: String,
        amountRupees: Long,
        transactionNote: String
    ): Boolean {
        if (upiId.isBlank()) {
            Toast.makeText(context, "Shop UPI ID is not configured.", Toast.LENGTH_SHORT).show()
            return false
        }
        val uri = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", upiId.trim())
            .appendQueryParameter("pn", payeeName.ifBlank { "Naveen Mobiles" })
            .appendQueryParameter("tn", transactionNote.take(80))
            .appendQueryParameter("am", amountRupees.toString())
            .appendQueryParameter("cu", "INR")
            .build()
        val intent = Intent(Intent.ACTION_VIEW, uri)
        return try {
            context.startActivity(Intent.createChooser(intent, "Pay with UPI App"))
            true
        } catch (_: Exception) {
            Toast.makeText(context, "No UPI app installed on this device. Enter UPI ref or use COD.", Toast.LENGTH_LONG).show()
            false
        }
    }
}

fun formatInr(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

fun formatTimestamp(ts: Timestamp?): String {
    val date = (ts ?: Timestamp.now()).toDate()
    val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return fmt.format(date)
}
