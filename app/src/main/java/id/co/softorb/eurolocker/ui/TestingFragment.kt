package id.co.softorb.eurolocker.ui

import android.os.Bundle
import android.os.Message
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import id.co.softorb.eurolocker.databinding.FragmentTestingBinding
import id.co.softorb.lib.com.di.ComContainer
import id.co.softorb.lib.composer.Composer
import id.co.softorb.lib.composer.Constants
import id.co.softorb.lib.composer.ParseResult
import id.co.softorb.library.helper.logger

class TestingFragment : Fragment() {
    private var _binding: FragmentTestingBinding? = null
    private val binding get() = _binding!!
    private val loghelper = logger.getInstance()
    private val composer: Composer = Composer.getInstance()

    private val viewModel: MainViewModel by viewModels() {
        ViewModelFactory((requireActivity().applicationContext as ComContainer).com)
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentTestingBinding.inflate(layoutInflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ReadThread().start()
        binding.btnOpen.setOnClickListener {
            val ports = viewModel.getUartPorts()
            val iRet = viewModel.open(ports[2], 9600)
            if(iRet == 0){
                loghelper.PrintString(this, "open success")
            } else {
                loghelper.PrintString(this, "open failed")
            }
        }

        binding.btnSend.setOnClickListener {
            sendDeviceInfo()
        }
    }

    fun parseCommand(input: ByteArray){
        val cla = ByteArray(1)
        val ins = ByteArray(1)
        val p1 = ByteArray(1)
        val p2 = ByteArray(1)
        val p3 = ByteArray(1)
        val data = ByteArray(256)
        val dataLen = IntArray(1)

        val iRet: Int = composer.parseCommandComProtocol(input, input.size, cla, ins, p1, p2, p3, data, dataLen)
        if (iRet == Constants.PROTOCOL_SUCCESS) {
            loghelper.LogFunctionData(this,"data: ",data, dataLen[0])
            when (ins[0].toInt() and 0xFF) {
                0x80 -> {
                    if (!(p1[0].toInt() == 0x00 && p2[0].toInt() == 0x00)) {
                        loghelper.PrintString(this, "Device Info Invalid P1 P2")
                        sendP1P2Wrong()
                    }else{
                        sendDeviceInfo()
                        loghelper.PrintString(this, "Respond With Device Info")
                    }
                }

                0x81 -> {
                    if (!(p1[0].toInt() == 0x01 && p2[0].toInt() == 0x02)) {
                        loghelper.PrintString(this, "Device Setting Param Invalid P1 P2")
                        sendP1P2Wrong()
                    }else{
                        loghelper.PrintString(this, "Respond With Device Setting Param")
                        sendDeviceSettingParam()
                    }
//                    0xD100 Incorrect data
//                    0x6F00 Command Fail
//                    0x6985 Authentication Fail
                }

                0x90 -> {
                    if (!((p1[0].toInt() == 0x01 || p1[0].toInt() == 0x02 || p1[0].toInt() == 0x03) && p2[0].toInt() == 0x00)) {
                        loghelper.PrintString(this, "Payment Invalid P1 P2")
                        sendP1P2Wrong()
                    }else{
                        when(p1[0].toInt()){
                            0x01 -> {
                                loghelper.PrintString(this, "Minta payment pake credit debit")

//                                Credit/Debit card
                            }
                            0x02 -> {
                                loghelper.PrintString(this, "Minta payment pake qris")
//                                QRIS
                            }
                            0x03 -> {
                                loghelper.PrintString(this, "Minta payment pake ewallet")
//                                    Ewallet (BCA, BNI, Mandiri, BRI, Bank DKI)
                            }
                        }
                    }
//                    0xD100 Incorrect data
//                    0x6F00 Command Fail
//                    0x6985 Authentication Fail
                    loghelper.PrintString(this, "Respond With Device Setting Param")
                }

                else -> {
                    loghelper.PrintString(this, "Unknown Command")
                }
            }

        } else {
            loghelper.PrintString(this, "Something went wrong during protocol parsing")
            val r = ParseResult.fromCode(iRet)
            when(r) {
                ParseResult.ERROR_COMMAND_TOO_SHORT -> {

                }
                ParseResult.ERROR_P3_MISMATCH -> {
                    loghelper.PrintString(this, r.name)
                    sendP3Wrong()
                }
                else -> {
                    loghelper.PrintString(this, r.name)
                }
            }
        }
    }

    private fun sendDeviceSettingParam() {
        //TODO for now just 9000
        val sw1sw2 = byteArrayOf(0x90.toByte(), 0x00.toByte())
        val data = ByteArray(0)
        val output = ByteArray(256)
        val outputLen = IntArray(1)
        val result = composer.composeResponseComProtocol(sw1sw2, data, data.size, output, outputLen)
        if (result == Constants.PROTOCOL_SUCCESS) {
            viewModel.send(output.copyOf(outputLen[0]))
        } else {
            loghelper.PrintString(this, "composeResponse failed: $result")
        }

    }

    private fun sendP3Wrong() {
        val sw1sw2 = byteArrayOf(0x67.toByte(), 0x00.toByte())
        val data = ByteArray(0)
        val output = ByteArray(256)
        val outputLen = IntArray(1)
        val result = composer.composeResponseComProtocol(sw1sw2, data, data.size, output, outputLen)
        if (result == Constants.PROTOCOL_SUCCESS) {
            viewModel.send(output.copyOf(outputLen[0]))
        } else {
            loghelper.PrintString(this, "composeResponse failed: $result")
        }
    }

    private fun sendDeviceInfo() {
        val tagData = mapOf<Byte, ByteArray>(
            0x37.toByte() to byteArrayOf(0x00),              // Status: Not active
            0x03.toByte() to byteArrayOf(0x00),              // RSN: dummy 0x00
            0x04.toByte() to ByteArray(6) { 0x00 },          // App Version: 6 bytes 0x00
            0x07.toByte() to ByteArray(8) { 0x00 },          // TID: 8 bytes 0x00
            0x06.toByte() to ByteArray(4) { 0x00 }           // MID: 4 bytes 0x00
        )

        val data = ByteArray(6) { 0x00 }
        val output = ByteArray(256)
        val outputLen = IntArray(1)
        composer.composeTLLVComProtocol(0x04, data, 6, output, outputLen)
        loghelper.LogFunctionData(this,"tllv 0x04: ",output, outputLen[0])
//        val dataTLLV = composer.getTllvList(tagData) ?: run {
//            loghelper.PrintString(this, "getTllvList failed")
//            return
//        }
//
//        val sw1sw2 = byteArrayOf(0x90.toByte(), 0x00.toByte())
//
//        val output = ByteArray(256)
//        val outputLen = IntArray(1)
//
//        val result = composer.composeResponseComProtocol(sw1sw2, dataTLLV, dataTLLV.size, output, outputLen)
//        if (result == Constants.PROTOCOL_SUCCESS) {
//            val finalData = output.copyOf(outputLen[0])
//            viewModel.send(finalData)
//            loghelper.LogFunctionData(this, "composeResponse: ", finalData, outputLen[0])
//            loghelper.PrintString(this, "composeResponse success: $result")
//        } else {
//            loghelper.PrintString(this, "composeResponse failed: $result")
//        }
    }


    private fun sendP1P2Wrong() {
        val sw1sw2 = byteArrayOf(0x6A.toByte(), 0x85.toByte())
        val data = ByteArray(0)
        val output = ByteArray(256)
        val outputLen = IntArray(1)
        val result = composer.composeResponseComProtocol(sw1sw2, data, data.size, output, outputLen)
        if (result == Constants.PROTOCOL_SUCCESS) {
            viewModel.send(output.copyOf(outputLen[0]))
        } else {
            loghelper.PrintString(this, "composeResponse failed: $result")
        }
    }

    inner class ReadThread : Thread() {
        var datacompleted: Boolean = false
        override fun run() {
            super.run()
            while (!isInterrupted) {
                var size: Int
                try {
                    datacompleted = false
                    var readbuffer = viewModel.read();

                    if (readbuffer != null && readbuffer.size > 0) {
                        loghelper.LogFunctionData(this, "readbuffer", readbuffer, readbuffer.size)
                        parseCommand(readbuffer)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    return
                }
            }
        }
    }


}