package id.lumio.tokomedan

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize

class TokoMedanApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Firebase.initialize(this)
        // Workshop setup: run once, copy the debug token from Logcat
        // (filter "DebugAppCheckProvider") into Firebase console > App Check > Manage debug tokens.
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
    }
}
