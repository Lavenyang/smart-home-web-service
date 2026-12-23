package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ReportStatusResponse", propOrder = {"code", "message", "deviceId", "online", "powerOn", "timestamp"})
@XmlRootElement(name = "ReportStatusResponse")
public class ReportStatusResponse {
    public String code;
    public String message;
    public String deviceId;
    public boolean online;
    public boolean powerOn;
    public long timestamp;
}
