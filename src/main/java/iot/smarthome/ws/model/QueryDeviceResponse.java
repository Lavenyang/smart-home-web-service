package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "QueryDeviceResponse", propOrder = {"code", "message", "device"})
@XmlRootElement(name = "QueryDeviceResponse")
public class QueryDeviceResponse {
    public String code;
    public String message;
    public DeviceInfo device;
}
