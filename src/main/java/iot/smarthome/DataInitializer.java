package iot.smarthome;

import iot.smarthome.device.Device;
import iot.smarthome.device.DeviceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DeviceRepository deviceRepository;

    public DataInitializer(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @Override
    public void run(String... args) {
        if (deviceRepository.count() > 0) {
            return;
        }
        long now = System.currentTimeMillis();
        deviceRepository.save(new Device("light-001", "客厅吸顶灯", "light", "客厅", true, true, now));
        deviceRepository.save(new Device("ac-001", "主卧空调", "ac", "主卧", true, false, now));
        deviceRepository.save(new Device("socket-001", "书房插座", "socket", "书房", false, false, now - 3600000L));
    }
}
