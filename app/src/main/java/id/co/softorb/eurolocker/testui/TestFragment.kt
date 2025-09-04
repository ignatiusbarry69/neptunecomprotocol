package id.co.softorb.eurolocker.testui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import id.co.softorb.eurolocker.R
import id.co.softorb.lib.composer.Composer
import id.co.softorb.lib.composer.Constants
import id.co.softorb.lib.composer.ParseResult
import id.co.softorb.library.helper.logger

class TestFragment : Fragment() {
    var loghelper: logger = logger.getInstance()
    val composer: Composer = Composer.getInstance()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_test, container, false)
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
            when (ins[0].toInt() and 0xFF) {
                0x80 -> {
                    if (!(p1[0].toInt() == 0x00 && p2[0].toInt() == 0x00)) {
                        loghelper.PrintString(this, "Device Info Invalid P1 P2")

                    }
                    loghelper.PrintString(this, "Respond With Device Info")
                }

                0x81 -> {
                    if (!(p1[0].toInt() == 0x01 && p2[0].toInt() == 0x02)) {
                        loghelper.PrintString(this, "Device Setting Param Invalid P1 P2")

                    }
//                    0xD100 Incorrect data
//                    0x6F00 Command Fail
//                    0x6985 Authentication Fail
                    loghelper.PrintString(this, "Respond With Device Setting Param")
                }

                0x90 -> {
                    if (!((p1[0].toInt() == 0x01 || p1[0].toInt() == 0x02 || p1[0].toInt() == 0x03) && p2[0].toInt() == 0x00)) {
                        loghelper.PrintString(this, "Device Setting Param Invalid P1 P2")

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
                }
                else -> {
                    loghelper.PrintString(this, r.name)
                }
            }
        }
    }
    companion object {

    }
}