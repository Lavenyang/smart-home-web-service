package iot.smarthome.device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    public String deviceId;

    public String name;

    @Column(name = "device_type")
    public String type;

    public String location;

    public boolean online;

    public boolean powerOn;

    public long lastSeen;

    public Device() {
    }

    public Device(String deviceId, String name, String type, String location,
                  boolean online, boolean powerOn, long lastSeen) {
        this.deviceId = deviceId;
        this.name = name;
        this.type = type;
        this.location = location;
        this.online = online;
        this.powerOn = powerOn;
        this.lastSeen = lastSeen;
    }
}
