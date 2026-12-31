package io.github.information89.solstice

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import io.github.information89.solstice.weather.Samples

/** Tests run on samples, so they never touch the network. */
class SampleApp : SolsticeApp() {
    override val weather = Samples
}

class SampleRunner : AndroidJUnitRunner() {
    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application =
        super.newApplication(cl, SampleApp::class.java.name, context)
}
