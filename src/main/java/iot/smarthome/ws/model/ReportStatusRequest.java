package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ReportStatusRequest", propOrder = {"deviceId", "online", "powerOn"})
@XmlRootElement(name = "ReportStatusRequest")
public class ReportStatusRequest {
    public String deviceId;
    public boolean online;
    public boolean powerOn;
}
