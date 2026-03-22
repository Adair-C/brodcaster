package com.example.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import android.util.Log

class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

            Log.d("CallReceiver", "Estado: $state, Número: $incomingNumber")

            if (state == TelephonyManager.EXTRA_STATE_RINGING && incomingNumber != null) {
                val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val targetNumber = prefs.getString("target_number", "")
                val message = prefs.getString("sms_message", "Respuesta automática.")

                // Verificamos si el número entrante contiene el número guardado
                if (targetNumber?.isNotEmpty() == true && incomingNumber.contains(targetNumber)) {
                    try {
                        val smsManager = context.getSystemService(SmsManager::class.java)
                        smsManager.sendTextMessage(incomingNumber, null, message, null, null)
                        Log.d("CallReceiver", "SMS Enviado a $incomingNumber")
                    } catch (e: Exception) {
                        Log.e("CallReceiver", "Error al enviar SMS: ${e.message}")
                    }
                }
            }
        }
    }
}

    private fun checkAndSendSms(context: Context, incomingNumber: String) {
        val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val targetNumber = prefs.getString("target_number", "")
        val message = prefs.getString("sms_message", "Lo siento, no puedo contestar.")

        // Limpiamos los números para comparar (quitar espacios o guiones)
        if (incomingNumber.contains(targetNumber ?: "NOMATCH") && targetNumber?.isNotEmpty() == true) {
            val smsManager = context.getSystemService(SmsManager::class.java)
            smsManager.sendTextMessage(incomingNumber, null, message, null, null)
        }
    }
