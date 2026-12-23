package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RegisterDeviceResponse", propOrder = {"code", "message", "deviceId"})
@XmlRootElement(name = "RegisterDeviceResponse")
public class RegisterDeviceResponse {
    public String code;
    public String message;
    public String deviceId;
}
