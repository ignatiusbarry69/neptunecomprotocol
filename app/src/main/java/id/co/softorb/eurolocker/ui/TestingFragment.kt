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

    private var _tid = ByteArray(4) { 0x00 }
    private var _mid = ByteArray(8) { 0x00 }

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
                    if (!(p1[0].toInt() == 0x04 && p2[0].toInt() == 0x00)) {
                        loghelper.PrintString(this, "Device Setting Param Invalid P1 P2")
                        sendP1P2Wrong()
                    } else {
                        loghelper.PrintString(this, "Respond With Device Setting Param")
                        if (dataLen[0] > 0) {
                            // Create arrays to receive parsed tags and values
                            val tags = ByteArray(256)
                            val values = Array<ByteArray>(256) { ByteArray(256) }
                            val valueLens = IntArray(256) // Array to store the length of each value
                            val tllvCount = IntArray(1)

                            val parseResult = composer.parseTLLVComProtocol(data, dataLen[0], tags, values, valueLens, tllvCount)

                            if (parseResult == 0) {  // 0 means success
                                loghelper.PrintString(this, "Found ${tllvCount[0]} TLLVs")

                                // Log each TLLV with its actual length from valueLens
                                for (i in 0 until tllvCount[0]) {
                                    val tag = tags[i].toUByte().toString(16)
                                    loghelper.PrintString(this, "Tag: 0x$tag, Length: ${valueLens[i]}")
                                    loghelper.LogFunctionData(this, "Value for tag 0x$tag: ", values[i], valueLens[i])
                                    if(tag == "6") {
                                        _mid = values[i].copyOf(valueLens[i])
                                    }else if(tag == "7") {
                                        _tid = values[i].copyOf(valueLens[i])
                                    }
                                }
                            } else {
                                loghelper.PrintString(this, "Failed to parse TLLVs: $parseResult")
                            }
                        }
                        sendDeviceSettingParam()
                    }
//                    0xD100 Incorrect data
//                    0x6F00 Command Fail
//                    0x6985 Authentication Fail
                }

                0x90 -> {
//                    val p1Correct: Boolean = (p1[0].toInt() == 0x00 || p1[0].toInt() == 0x01 )
//                    val p2Correct: Boolean = (p2[0].toInt() == 0x01 || p2[0].toInt() == 0x02 || p2[0].toInt() == 0x03)
//                    if (!( p1Correct && p2Correct)) {
//                        loghelper.PrintString(this, "Payment Invalid P1 P2")
//                        sendP1P2Wrong()
//                    }else{
//
//                    }
                    when(p1[0].toInt()){
                        0x00 -> {
                            val p2Correct: Boolean = p2[0].toInt() == 0x00
                            if(p2Correct){
                                sendCancelPayment()
                            }else{
                                loghelper.PrintString(this, "Cancel Payment Invalid P2")
                                sendP1P2Wrong()
                            }
                        }
                        0x01 -> {
                            val p2Correct: Boolean = (p2[0].toInt() == 0x01 || p2[0].toInt() == 0x02 || p2[0].toInt() == 0x03)
                            if (!(p2Correct)) {
                                loghelper.PrintString(this, "Payment Invalid P1 P2")
                                sendP1P2Wrong()
                            }else{
                                when(p2[0].toInt()){
                                    0x01 -> {
                                        loghelper.PrintString(this, "Minta payment pake credit debit")
                                        sendDebitCredit()
                                    }
                                    0x02 -> {
                                        loghelper.PrintString(this, "Minta payment pake qris")
                                        sendQris()
                                    }
                                    0x03 -> {
                                        loghelper.PrintString(this, "Minta payment pake ewallet")
                                        sendEwallet()
                                    }
                                }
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

    private fun sendCancelPayment() {
        loghelper.LogFunction(this)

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

    private fun sendDebitCredit() {
        loghelper.LogFunction(this)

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
    private fun sendEwallet() {
        loghelper.LogFunction(this)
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
    private fun sendQris() {
        loghelper.LogFunction(this)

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
    private fun sendDeviceSettingParam() {
        loghelper.LogFunction(this)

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
        loghelper.LogFunction(this)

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
        loghelper.LogFunction(this)

        val sn = "12345678".toByteArray(Charsets.US_ASCII)
        val tagData = mapOf<Byte, ByteArray>(
            0x03.toByte() to sn,              // Status: Not active
            0x37.toByte() to byteArrayOf(0x00),              // RSN: dummy 0x00
            0x04.toByte() to ByteArray(6) { 0x00 },          // App Version: 6 bytes 0x00
            0x07.toByte() to _tid,          // TID: 8 bytes 0x00
            0x06.toByte() to _mid           // MID: 4 bytes 0x00
        )

        // Buffer to store all TLLVs
        val tllvBuffer = ByteArray(256)
        var totalLength = 0

        // Process each tag-value pair
        tagData.forEach { (tag, data) ->
            val output = ByteArray(256)
            val outputLen = IntArray(1)
            val result = composer.composeTLLVComProtocol(tag, data, data.size, output, outputLen)

            if (result == Constants.PROTOCOL_SUCCESS && outputLen[0] > 0) {
                // Copy this TLLV to our buffer
                System.arraycopy(output, 0, tllvBuffer, totalLength, outputLen[0])
                totalLength += outputLen[0]
//                loghelper.LogFunctionData(this, "TLLV for tag ${tag.toUByte().toString(16)}: ", output, outputLen[0])
            } else {
                loghelper.PrintString(this, "Failed to compose TLLV for tag ${tag.toUByte().toString(16)}")
            }
        }

        // Now use the complete TLLV buffer as response data
        val sw1sw2 = byteArrayOf(0x90.toByte(), 0x00.toByte())
        val output = ByteArray(256)
        val outputLen = IntArray(1)

        val result = composer.composeResponseComProtocol(sw1sw2, tllvBuffer, totalLength, output, outputLen)
        if (result == Constants.PROTOCOL_SUCCESS) {
            val finalData = output.copyOf(outputLen[0])
            viewModel.send(finalData)
            loghelper.LogFunctionData(this, "Final Response: ", finalData, outputLen[0])
            loghelper.PrintString(this, "composeResponse success: $result")
        } else {
            loghelper.PrintString(this, "composeResponse failed: $result")
        }
    }


    private fun sendP1P2Wrong() {
        loghelper.LogFunction(this)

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