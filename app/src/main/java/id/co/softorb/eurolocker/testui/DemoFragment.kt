package id.co.softorb.eurolocker.testui

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import id.co.softorb.app.coindispenser.ListItem
import id.co.softorb.app.coindispenser.USBTypeListAdapter
import id.co.softorb.eurolocker.R
import id.co.softorb.eurolocker.databinding.FragmentDemoBinding
import id.co.softorb.eurolocker.usbserial.driver.UsbSerialDriver
import id.co.softorb.eurolocker.usbserial.driver.UsbSerialPort
import id.co.softorb.eurolocker.usbserial.driver.UsbSerialProber
import id.co.softorb.eurolocker.usbserial.util.HexDump
import id.co.softorb.eurolocker.usbserial.util.SerialInputOutputManager
import id.co.softorb.lib.composer.Composer
import id.co.softorb.lib.composer.Constants
import id.co.softorb.lib.composer.ParseResult
import id.co.softorb.library.helper.Hex
import java.io.IOException
import id.co.softorb.library.helper.logger
import kotlin.math.log

class DemoFragment : Fragment(), SerialInputOutputManager.Listener {
    private var _binding: FragmentDemoBinding? = null
    private val binding get() = _binding!!
    private val loghelper = logger.getInstance()
    private lateinit var usbTypeListAdapter: USBTypeListAdapter
    val composer: Composer = Composer.getInstance()

    private var baudrate = 38400
    private var port: Int = 0
    private var deviceId: Int = 0
    private var WRITE_WAIT_MILLIS: Int = 2000
    private var READ_WAIT_MILLIS: Int = 2000

    private var broadcastReceiver: BroadcastReceiver? = null
    private enum class UsbPermission {
        Unknown, Requested, Granted, Denied
    }
    val INTENT_ACTION_GRANT_USB: String = "id.co.softorb.app.coindispenser.GRANT_USB"


    private var usbPermission = UsbPermission.Unknown
    private var usbIoManager: SerialInputOutputManager? = null
    private var usbSerialPort: UsbSerialPort? = null
    private var connected = false
    private lateinit var mainLooper: Handler


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDemoBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        val composer = Composer()
//        val input = byteArrayOf(
//            0x02, 0x00, 0x05, 0x00,
//            0x81.toByte(), 0x00, 0x00, 0x00,
//            0x84.toByte()
//        )
//        composer.parseCommand(input)

        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (INTENT_ACTION_GRANT_USB == intent.action) {
                    usbPermission =
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                        ) UsbPermission.Granted else UsbPermission.Denied
                    connect()
                }
            }
        }
        mainLooper = Handler(Looper.getMainLooper())
        binding.swipeToRefresh.setOnRefreshListener {
            refreshAvailableUSB()
            binding.swipeToRefresh.isRefreshing = false
            Toast.makeText(requireContext(),"Refreshed", Toast.LENGTH_SHORT).show()
        }
        usbTypeListAdapter=USBTypeListAdapter()
        usbTypeListAdapter.onItemClick={ usb ->
            usb.clicked=true
            this.port=usb.port
            this.deviceId=usb.device.deviceId
            usbTypeListAdapter.notifyDataSetChanged()
        }
        binding.rvUsb.apply {
            layoutManager=LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            adapter=usbTypeListAdapter
        }
        refreshAvailableUSB()
        binding.btnOpenReader.setOnClickListener {
            if (!connected && (usbPermission == UsbPermission.Unknown || usbPermission == UsbPermission.Granted)) mainLooper.post(
                    Runnable { this.connect() }
                )
        }
        binding.btnCloseReader.setOnClickListener {
            if(connected) {
                status("disconnected")
                /*mainLooper.post(
                    Runnable { this.disconnect() }
                )*/
                disconnect()
            }
        }
        binding.btnGetBalance.setOnClickListener {
//            send(getBalance())
        }
    }

    private fun connect() {
        val drivers: ArrayList<UsbSerialDriver> = arrayListOf()
        val connections: ArrayList<UsbDeviceConnection> = arrayListOf()
        var device: UsbDevice? = null
        val usbManager = requireContext().getSystemService(Context.USB_SERVICE) as UsbManager
        for (v in usbManager.deviceList.values) {
            loghelper.PrintString(this,"dvc: "+v.deviceName)
            if (v.deviceId == deviceId) device = v
        }
        if (device == null) {
            status("connection failed: device not found")
            return
        }
        /*if(usbManager.deviceList.values.size<1){
            status("connection failed: device not found")
            return
        }else{
            for(usb in usbManager.deviceList.values){
                val driver = UsbSerialProber.getDefaultProber().probeDevice(usb)
                if (driver == null) {
                    status("connection failed: no driver for device")
                    return
                }else if (driver.ports.size < port) {
                    status("connection failed: not enough ports at device")
                    return
                }else{
                    drivers.add(driver)
                }
            }
            for(driver in drivers){
                connections.add(usbManager.openDevice(driver.device))
            }
            for(i in 0..drivers.size){
                val openport = drivers[i].ports[0]
                openport.open(connections[i])
                openport.setParameters(baudrate, 8, 1, UsbSerialPort.PARITY_NONE)
            }
        }*/
        var driver = UsbSerialProber.getDefaultProber().probeDevice(device)
//        if (driver == null) {
//            driver = CustomProber.getCustomProber().probeDevice(device)
//        }
        if (driver == null) {
            status("connection failed: no driver for device")
            return
        }
        if (driver.ports.size < port) {
            status("connection failed: not enough ports at device")
            return
        }
        usbSerialPort = driver.ports[port]
        val usbConnection = usbManager.openDevice(driver.device)
        if (usbConnection == null && usbPermission == UsbPermission.Unknown && !usbManager.hasPermission(driver.device)) {
            usbPermission =
                UsbPermission.Requested
            val flags =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_MUTABLE else 0
            val intent: Intent =
                Intent(INTENT_ACTION_GRANT_USB)
            intent.setPackage(requireContext().packageName)
            val usbPermissionIntent = PendingIntent.getBroadcast(requireContext(), 0, intent, flags)
            usbManager.requestPermission(driver.device, usbPermissionIntent)
            return
        }
        if (usbConnection == null) {
            if (!usbManager.hasPermission(driver.device)) status("connection failed: permission denied")
            else status("connection failed: open failed")
            return
        }

        try {
            usbSerialPort!!.open(usbConnection)
            try {
                usbSerialPort!!.setParameters(baudrate, 8, 1, UsbSerialPort.PARITY_NONE)
            } catch (e: UnsupportedOperationException) {
                status("unsupport setparameters")
            }
            usbIoManager = SerialInputOutputManager(usbSerialPort, this)
            usbIoManager!!.start()
            status("connected")
            connected = true
//            val init = init()
//            send(init())
//            controlLines.start()
        } catch (e: Exception) {
            status("connection failed: " + e.message)
            disconnect()
        }
    }

    fun status(str: String) {
        val spn = SpannableStringBuilder(str + '\n')
        spn.setSpan(
            ForegroundColorSpan(resources.getColor(R.color.colorStatusText)),
            0,
            spn.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        binding.tvReceiveText.append(spn)
    }

    fun refreshAvailableUSB(){
        val refreshedList = getRefreshedList(arrayListOf<ListItem>())
        usbTypeListAdapter.differ.submitList(refreshedList)
    }



    fun getRefreshedList(usbs: ArrayList<ListItem>): ArrayList<ListItem> {
        val usbManager = requireContext().getSystemService(Context.USB_SERVICE) as UsbManager
        val usbDefaultProber: UsbSerialProber = UsbSerialProber.getDefaultProber()
        val usbCustomProber: UsbSerialProber = CustomProber.getCustomProber()
        usbs.clear()
        for (device in usbManager.deviceList.values) {
            var driver: UsbSerialDriver? = usbDefaultProber.probeDevice(device)
            if (driver == null) {
                driver = usbCustomProber.probeDevice(device)
            }
            if (driver != null) {
                for (port in 0 until driver.getPorts().size) usbs.add(
                    ListItem(
                        device,
                        port,
                        driver,
                        false
                    )
                )
            } else {
                usbs.add(
                    ListItem(
                        device,
                        0,
                        null,
                        false
                    )
                )
            }
        }
        return usbs
    }
    private fun receive(data: ByteArray) {
        /* SpannableStringBuilder spn = new SpannableStringBuilder();
        spn.append("receive " + data.length + " bytes\n");
        if(data.length > 0)
            spn.append(HexDump.dumpHexString(data)).append("\n");
        receiveText.append(spn);*/
        val spn = SpannableStringBuilder()
        spn.append("receive " + data.size + " bytes\n")
        if (data.size > 0) spn.append(HexDump.dumpHexString(data)).append("\n")
        binding.tvReceiveText.append(Hex.bytesToHexString(data))

//        parseCommand(data)
    }


    /*
    public static byte[] StringToByteArray(String s)
    {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
*/
    private fun send(data: ByteArray) {
        if (!connected) {
            Toast.makeText(activity, "not connected", Toast.LENGTH_SHORT).show()
            return
        }
        try {
//        byte[] data = (str + '\n').getBytes();
//            val data = Hex.StringToByteArray(str)
            val spn = SpannableStringBuilder()
            spn.append("send " + data.size + " bytes\n")
            spn.append(HexDump.dumpHexString(data)).append("\n")
            spn.setSpan(
                ForegroundColorSpan(resources.getColor(R.color.colorSendText)),
                0,
                spn.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            binding.tvReceiveText.append(spn)
            usbSerialPort!!.write(
                data,
                WRITE_WAIT_MILLIS
            )
        } catch (e: java.lang.Exception) {
            onRunError(e)
        }
    }
    private fun disconnect() {
        connected = false
//        controlLines.stop()
        if (usbIoManager != null) {
            usbIoManager!!.listener = null
            usbIoManager!!.stop()
        }
        usbIoManager = null
        try {
            usbSerialPort!!.close()
        } catch (ignored: IOException) {
        }
        usbSerialPort = null
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            requireContext(),
            broadcastReceiver,
            IntentFilter(INTENT_ACTION_GRANT_USB),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        requireContext().unregisterReceiver(broadcastReceiver)
        super.onStop()
    }

    override fun onNewData(data: ByteArray?) {
        mainLooper.post {
            receive(data!!)
        }
    }

    override fun onRunError(e: java.lang.Exception?) {
        mainLooper.post {
            status("connection lost: " + e!!.message)
            disconnect()
        }
    }
}
