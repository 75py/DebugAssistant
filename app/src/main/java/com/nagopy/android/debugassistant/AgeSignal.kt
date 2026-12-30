package com.nagopy.android.debugassistant

import android.app.Activity
import android.util.Log
import com.google.android.play.agesignals.AgeSignalsAccessRequest
import com.google.android.play.agesignals.AgeSignalsManager
import com.google.android.play.agesignals.AgeSignalsManagerFactory
import com.google.android.play.agesignals.AgeSignalsRequest
import com.google.android.play.agesignals.ApplicableAgeFeaturesRequest
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature

/*
 * Age signal request for California's Digital Age Assurance Act (Civil Code 1798.501).
 *
 * The law makes every developer ask the app store for the user's age range at launch, even when
 * the app does the same thing for everyone. The answer is discarded: it is never stored, sent or
 * used. Nothing is requested where sharing is not mandatory, and every failure is ignored.
 *
 * Why it exists, when to review it and how to remove it: "Age signal" in README.md.
 * The same file is used in all of the 75py apps that have this section.
 */
@Suppress("TooGenericExceptionCaught") // An optional request must never crash the app
internal fun requestAgeSignal(activity: Activity) {
    try {
        requestAgeSignal(activity, AgeSignalsManagerFactory.create(activity.applicationContext))
    } catch (e: RuntimeException) {
        Log.w(TAG, "Age signal is unavailable", e)
    }
}

internal fun requestAgeSignal(activity: Activity, manager: AgeSignalsManager) {
    manager.getApplicableAgeFeatures(ApplicableAgeFeaturesRequest.builder().build())
        .onSuccessTask { result ->
            check(ApplicableAgeFeature.MANDATORY_SHARING in result.features()) { "Not mandatory here" }
            manager.requestAgeSignalsAccess(
                AgeSignalsAccessRequest.builder().setActivity(activity).build(),
            )
        }
        .onSuccessTask { access ->
            check(access.ageSignalsStatus() == AgeSignalsStatus.SHARED) { "Not shared" }
            manager.checkAgeSignals(AgeSignalsRequest.builder().build())
        }
        .addOnSuccessListener { Log.i(TAG, "Age signal received and discarded") }
        .addOnFailureListener { Log.i(TAG, "No age signal: ${it.message}") }
}

private const val TAG = "AgeSignal"
