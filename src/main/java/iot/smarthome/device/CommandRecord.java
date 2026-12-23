package iot.smarthome.device;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "command_history")
public class CommandRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String deviceId;

    public String action;

    public String resultCode;

    public String message;

    public long timestamp;

    public CommandRecord() {
    }

    public CommandRecord(String deviceId, String action, String resultCode, String message, long timestamp) {
        this.deviceId = deviceId;
        this.action = action;
        this.resultCode = resultCode;
        this.message = message;
        this.timestamp = timestamp;
    }
}
