package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CommandInfo", propOrder = {"id", "deviceId", "action", "resultCode", "message", "timestamp"})
public class CommandInfo {
    public long id;
    public String deviceId;
    public String action;
    public String resultCode;
    public String message;
    public long timestamp;
}
