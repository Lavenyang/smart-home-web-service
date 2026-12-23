package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ListDevicesResponse", propOrder = {"code", "message", "devices"})
@XmlRootElement(name = "ListDevicesResponse")
public class ListDevicesResponse {
    public String code;
    public String message;

    @XmlElementWrapper(name = "devices")
    @XmlElement(name = "device")
    public List<DeviceInfo> devices = new ArrayList<DeviceInfo>();
}
