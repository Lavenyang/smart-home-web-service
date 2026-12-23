package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "QueryDeviceRequest", propOrder = {"deviceId"})
@XmlRootElement(name = "QueryDeviceRequest")
public class QueryDeviceRequest {
    public String deviceId;
}
