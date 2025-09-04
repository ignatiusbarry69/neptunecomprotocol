package id.co.softorb.eurolocker

import android.app.Application
import id.co.softorb.lib.com.di.ComContainer
import id.co.softorb.lib.com.di.ComContainerImpl
import id.co.softorb.lib.com.domain.ICOMManager


class EurolockerApplication:Application(), ComContainer {
    private lateinit var wire: ComContainer

    override fun onCreate() {
        super.onCreate()
        wire = ComContainerImpl(applicationContext)
    }

    override val com: ICOMManager
        get() = wire.com
}
