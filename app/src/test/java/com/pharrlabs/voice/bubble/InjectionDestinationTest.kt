package com.pharrlabs.voice.bubble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InjectionDestinationTest {
    private val own = "com.pharrlabs.voice"
    private val app = "example.app"
    @Test fun knownPasswordFocusDoesNotFallBackToOldField() {
        assertNull(selectInjectionDestination(FocusCandidate("password", app, true, true), app, own))
    }

    @Test fun nonEditableFocusIsRejected() {
        assertNull(selectInjectionDestination(FocusCandidate("button", app, false, false), app, own))
    }

    @Test fun focusInAnotherAppIsRejected() {
        assertNull(selectInjectionDestination(FocusCandidate("other", "other.app", true, false), app, own))
    }

    @Test fun pipelineKeepsOriginWhenTrackedAppChanges() {
        // Check the pipeline boundary as well as the policy: the mutable service field must not
        // be read later by the coroutine after hideBubble/showFor has changed it.
        val source = java.io.File("src/main/java/com/pharrlabs/voice/bubble/BubbleService.kt").readText()
        val pipeline = source.substringAfter("private fun runPipeline(").substringBefore("private suspend fun runPipelineBody(")
        val body = source.substringAfter("private suspend fun runPipelineBody(").substringBefore("private class RecentInsert")
        org.junit.Assert.assertTrue(pipeline.contains("val originatingPkg = focusedPkg"))
        org.junit.Assert.assertTrue(pipeline.indexOf("val originatingPkg = focusedPkg") < pipeline.indexOf("scope.launch"))
        org.junit.Assert.assertTrue(pipeline.contains("runPipelineBody(source, rawOverride, streamed, originatingPkg)"))
        org.junit.Assert.assertTrue(body.contains("selectInjectionDestination(candidate(currentFocus), originatingPkg, packageName)"))

        var trackedPkg: String? = app
        val origin = trackedPkg
        trackedPkg = null // hideBubble
        trackedPkg = "other.app" // showFor
        assertNull(selectInjectionDestination(FocusCandidate("other", trackedPkg, true, false), origin, own))
        assertEquals("original", selectInjectionDestination(FocusCandidate("original", app, true, false), origin, own))
    }

    @Test fun missingFocusIsRejected() {
        assertNull(selectInjectionDestination<String>(null, app, own))
    }

    @Test fun missingPackageIsRejected() {
        assertNull(selectInjectionDestination(FocusCandidate("unknown", null, true, false), null, own))
    }

    @Test fun eligibleCurrentFieldInSameAppWins() {
        assertEquals("new", selectInjectionDestination(FocusCandidate("new", app, true, false), app, own))
    }

    @Test fun excludedOwnFieldIsRejected() {
        assertNull(selectInjectionDestination(FocusCandidate("settings", own, true, false), own, own))
    }

    @Test fun eligibleOwnFeedbackFieldIsSelected() {
        val field = FocusCandidate("feedback", own, true, false, viewId = "$own:id/feedback_message")
        assertEquals("feedback", selectInjectionDestination(field, own, own))
    }
}
