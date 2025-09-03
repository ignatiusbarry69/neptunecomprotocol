package id.co.softorb.lib.com.domain

import id.co.softorb.lib.com.domain.model.UartPort

interface ICOMManager {
    fun getUartPortList():List<UartPort>
    fun open(port: UartPort, baudRate: Int): Int
    fun send(data: ByteArray)
    fun recv(len: Int):ByteArray?
}