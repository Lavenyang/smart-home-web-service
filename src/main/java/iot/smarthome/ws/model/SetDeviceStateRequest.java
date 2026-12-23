package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SetDeviceStateRequest", propOrder = {"deviceId", "powerOn"})
@XmlRootElement(name = "SetDeviceStateRequest")
public class SetDeviceStateRequest {
    public String deviceId;
    public boolean powerOn;
}
