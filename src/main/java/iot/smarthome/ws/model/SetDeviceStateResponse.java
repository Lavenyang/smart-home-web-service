package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SetDeviceStateResponse", propOrder = {"code", "message", "deviceId", "powerOn", "timestamp"})
@XmlRootElement(name = "SetDeviceStateResponse")
public class SetDeviceStateResponse {
    public String code;
    public String message;
    public String deviceId;
    public boolean powerOn;
    public long timestamp;
}
