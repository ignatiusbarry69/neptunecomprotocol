package id.co.softorb.app.coindispenser

import android.hardware.usb.UsbDevice
import id.co.softorb.eurolocker.usbserial.driver.UsbSerialDriver

data class ListItem(
    val device: UsbDevice,
    val port: Int,
    val driver: UsbSerialDriver?,
    var clicked: Boolean
)
