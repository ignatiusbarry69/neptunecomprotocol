package id.co.softorb.eurolocker.testui;

import id.co.softorb.eurolocker.usbserial.driver.FtdiSerialDriver;
import id.co.softorb.eurolocker.usbserial.driver.ProbeTable;
import id.co.softorb.eurolocker.usbserial.driver.ProlificSerialDriver;
import id.co.softorb.eurolocker.usbserial.driver.UsbSerialProber;

class CustomProber {

    static UsbSerialProber getCustomProber() {
        ProbeTable customTable = new ProbeTable();
        customTable.addProduct(0x1234, 0x0001, FtdiSerialDriver.class); // e.g. device with custom VID+PID
        customTable.addProduct(0x1234, 0x0002, FtdiSerialDriver.class); // e.g. device with custom VID+PID
        customTable.addProduct(0x0557, 0x2008, ProlificSerialDriver.class); // e.g. device with custom VID+PID
//        customTable.addProduct(0x0557, 0x2008, Ch34xSerialDriver.class); // e.g. device with custom VID+PID
        return new UsbSerialProber(customTable);
    }

//    static class ListItem {
//        UsbDevice device;
//        int port;
//        UsbSerialDriver driver;
//
//        ListItem(UsbDevice device, int port, UsbSerialDriver driver) {
//            this.device = device;
//            this.port = port;
//            this.driver = driver;
//        }
//    }

}
