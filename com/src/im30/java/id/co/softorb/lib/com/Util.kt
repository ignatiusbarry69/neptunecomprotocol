package id.co.softorb.lib.com

import com.pax.dal.entity.EUartPort
import id.co.softorb.lib.com.domain.model.UartPort



fun mapToUartPort( ports: List<EUartPort>): List<UartPort> {
    val uartPorts = ports.map { port ->
        UartPort(
            channel = port.channel,
            name = port.name
        )
    }
    return uartPorts;
}

fun UartPort.toEUartPort(): EUartPort = EUartPort.valuesOf(this.channel.toInt())