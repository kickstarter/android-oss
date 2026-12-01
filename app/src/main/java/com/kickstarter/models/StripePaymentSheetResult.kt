package com.kickstarter.models

import com.google.firebase.crashlytics.CustomKeysAndValues
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.stripe.android.exception.CardException
import com.stripe.android.paymentsheet.PaymentSheetResult

sealed class StripePaymentSheetResult {
    object Completed : StripePaymentSheetResult()
    object Canceled : StripePaymentSheetResult()
    data class Failed(val error: Throwable) : StripePaymentSheetResult()
}

fun PaymentSheetResult.toStripePaymentSheetResult() =
    when (this) {
        is PaymentSheetResult.Canceled -> StripePaymentSheetResult.Canceled
        is PaymentSheetResult.Failed -> StripePaymentSheetResult.Failed(error)
        is PaymentSheetResult.Completed -> StripePaymentSheetResult.Completed
    }

/* See:
 * - https://docs.stripe.com/error-codes
 * - https://docs.stripe.com/declines/codes */
fun PaymentSheetResult.Failed.recordNonFatal(
    flow: String,
    paymentMethodType: String?
) {
    val cardError = error as? CardException
    val cardErrorCode = cardError?.code
    val code = when (cardErrorCode) {
        null -> "undefined"
        "card_declined" -> cardError.declineCode ?: cardErrorCode
        else -> cardErrorCode
    }

    val keys = CustomKeysAndValues.Builder()
        .putString("payment_sheet_flow", flow)
        .putString("payment_method_type", paymentMethodType ?: "undefined")
        .putString("code", code)
        .build()

    FirebaseCrashlytics.getInstance().recordException(PaymentSheetFailureException(error::class.java.simpleName), keys)
}

private class PaymentSheetFailureException(message: String) : Exception(message)
