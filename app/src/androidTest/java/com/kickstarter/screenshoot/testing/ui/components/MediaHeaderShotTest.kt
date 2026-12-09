package com.kickstarter.screenshoot.testing.ui.components

import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.test.platform.app.InstrumentationRegistry
import com.karumi.shot.ScreenshotTest
import com.kickstarter.ApplicationComponent
import com.kickstarter.R
import com.kickstarter.screenshoot.testing.InstrumentedApp
import com.kickstarter.ui.views.MediaHeader
import org.junit.Before
import org.junit.Test

class MediaHeaderShotTest : ScreenshotTest {

    lateinit var mediaHeader: MediaHeader
    lateinit var component: ApplicationComponent

    @Before
    fun setup() {
        // - Test Application
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as InstrumentedApp
        // - Test Dagger component for injecting on environment Mock Objects
        app.component()?.let {
            component = it
        }

        // - Inflate on the main thread: media3's PlayerControlView (inside MediaHeader) creates a
        // Handler for the current Looper in its constructor, and the instrumentation thread has none.
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            mediaHeader = (
                LayoutInflater.from(InstrumentationRegistry.getInstrumentation().targetContext).inflate(
                    R.layout.item_media_header, null
                ) as ConstraintLayout
                ).findViewById(R.id.media_header)

            mediaHeader.inputs.setProjectMedia(null)
        }
    }

    @Test
    fun playButton_whenVisibilityFalse_isGone() {
        mediaHeader.inputs.setPlayButtonVisibility(false)

        compareScreenshot(mediaHeader)
    }

    @Test
    fun playButton_whenVisibilityTrue_isVisible() {
        mediaHeader.inputs.setPlayButtonVisibility(true)

        compareScreenshot(mediaHeader)
    }
}
