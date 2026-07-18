package com.example.authgeardemo

import android.app.Application
import com.oursky.authgear.Authgear

class DemoApplication : Application() {

    lateinit var authgear: Authgear
        private set

    override fun onCreate() {
        super.onCreate()
        // Construct once per process. configure() (network) is driven by the ViewModel.
        authgear = Authgear(
            this,
            Constants.AUTHGEAR_CLIENT_ID,
            Constants.AUTHGEAR_ENDPOINT
        )
    }
}
