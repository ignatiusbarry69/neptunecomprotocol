package id.co.softorb.lib.com.data

import com.pax.dal.IComm
import com.pax.dal.IComm.EConnectStatus
import com.pax.dal.IDalCommManager
import com.pax.dal.entity.EUartPort
import com.pax.dal.entity.UartParam
import com.pax.dal.exceptions.CommException
import id.co.softorb.lib.com.Constants.NOT_OK
import id.co.softorb.lib.com.Constants.OK
import id.co.softorb.lib.com.domain.ICOMManager
import id.co.softorb.lib.com.domain.model.UartPort
import id.co.softorb.lib.com.mapToUartPort
import id.co.softorb.lib.com.toEUartPort
import id.co.softorb.library.helper.logger

class COMManager(
    private val com: IDalCommManager
): ICOMManager {
    private var uartComm: IComm? = null
    private val loghelper: logger = logger.getInstance()

    override fun getUartPortList(): List<UartPort> {
        val uartPortList: List<EUartPort> = com.uartPortList
        return mapToUartPort(uartPortList)
    }

    override fun open(port: UartPort, baudRate: Int): Int {
        loghelper.PrintString(this,"port port e: "+ port.name.toString())
        val uartParam = UartParam().apply {
            setPort(port.toEUartPort())
            setAttr("$baudRate,8,n,1")
        }
        uartComm = com.getUartComm(uartParam)
        loghelper.PrintString(this,"port port: "+ uartParam.port.toString())

        if(uartComm==null){
            return NOT_OK;
        }else{
            return OK;
        }
    }

    override fun send(data: ByteArray){
        if(uartComm != null){
            try {
                connect()
                if (uartComm!!.connectStatus == EConnectStatus.CONNECTED) {
                    uartComm!!.send(data)
                    loghelper.PrintString(this, "COM success to send")
                } else {
                    loghelper.PrintString(this, "COM fail to send, connect first!")
                }
            } catch (e: CommException) {
                loghelper.PrintString(this, "COM fail to because $e")
                e.printStackTrace()
            } finally {
                // disConnect();
            }
        }
    }

    override fun recv(): ByteArray? {
        if (uartComm != null) {
            try {
                connect()
                if (uartComm!!.connectStatus == EConnectStatus.CONNECTED) {
                    val result = uartComm!!.recvNonBlocking()
//                    loghelper.PrintString(this, "COM recv success")
                    return result
                } else {
                    loghelper.PrintString(this, "COM recv fail, connect first!")
                    return null
                }
            } catch (e: CommException) {
                e.printStackTrace()
                loghelper.PrintString(this, "COM recv error $e")
                return null
            }
        }
        return null
    }

    fun connect() {
        if (uartComm != null) {
            try {
                if (uartComm!!.connectStatus == EConnectStatus.DISCONNECTED) {
                    uartComm!!.connect()

                } else {
//                    loghelper.PrintString(this, "COM success to connect")
                }
            } catch (e: CommException) {
                loghelper.PrintString(this, "COM fail to connect")
                e.printStackTrace()
            }
        }
    }

}