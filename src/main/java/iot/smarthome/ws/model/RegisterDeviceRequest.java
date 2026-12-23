package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RegisterDeviceRequest", propOrder = {"deviceId", "name", "type", "location"})
@XmlRootElement(name = "RegisterDeviceRequest")
public class RegisterDeviceRequest {
    public String deviceId;
    public String name;
    public String type;
    public String location;
}
