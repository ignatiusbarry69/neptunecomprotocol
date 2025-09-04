package id.co.softorb.eurolocker.ui

import androidx.lifecycle.ViewModel
import id.co.softorb.lib.com.domain.ICOMManager
import id.co.softorb.lib.com.domain.model.UartPort

class MainViewModel(private val com: ICOMManager): ViewModel() {
    fun getUartPorts():List<UartPort> = com.getUartPortList()
    fun open(port: UartPort, baudrate: Int): Int = com.open(port, baudrate)
    fun send(data: ByteArray)= com.send(data)
    fun read():ByteArray? = com.recv();
}