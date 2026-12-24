package iot.smarthome.device;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandRecordRepository extends JpaRepository<CommandRecord, Long> {
    java.util.Optional<CommandRecord> findFirstByDeviceIdAndResultCodeOrderByIdAsc(String deviceId, String resultCode);

    List<CommandRecord> findByDeviceIdOrderByIdDesc(String deviceId, Pageable pageable);
}
