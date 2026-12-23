package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeviceInfo", propOrder = {"deviceId", "name", "type", "location", "online", "powerOn", "lastSeen"})
public class DeviceInfo {
    public String deviceId;
    public String name;
    public String type;
    public String location;
    public boolean online;
    public boolean powerOn;
    public long lastSeen;
}
