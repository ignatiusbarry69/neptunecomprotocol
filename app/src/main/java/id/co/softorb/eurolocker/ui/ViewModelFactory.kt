package id.co.softorb.eurolocker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import id.co.softorb.lib.com.domain.ICOMManager

class ViewModelFactory(private val com: ICOMManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(com) as T
            }
            // Add more ViewModel cases here if needed
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

}
