package iot.smarthome.device;

import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Device> findLockedByDeviceId(String deviceId);
}
