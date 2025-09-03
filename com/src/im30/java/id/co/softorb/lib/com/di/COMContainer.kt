package id.co.softorb.lib.com.di

import android.content.Context
import com.pax.dal.IDalCommManager
import com.pax.neptunelite.api.NeptuneLiteUser
import id.co.softorb.lib.com.data.COMManager
import id.co.softorb.lib.com.domain.ICOMManager

interface ComContainer {
    val com: ICOMManager
}

class ComContainerImpl(private val context: Context): ComContainer {
    private val im30com: IDalCommManager by lazy{
        NeptuneLiteUser.getInstance().getDal(context).commManager
    }


    override val com: ICOMManager by lazy {
        COMManager(im30com)
    }
}



