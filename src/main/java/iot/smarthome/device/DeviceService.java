package iot.smarthome.device;

import iot.smarthome.ws.model.CommandInfo;
import iot.smarthome.ws.model.DeviceInfo;
import iot.smarthome.ws.model.ListDevicesResponse;
import iot.smarthome.ws.model.QueryCommandHistoryRequest;
import iot.smarthome.ws.model.QueryCommandHistoryResponse;
import iot.smarthome.ws.model.QueryDeviceRequest;
import iot.smarthome.ws.model.QueryDeviceResponse;
import iot.smarthome.ws.model.RegisterDeviceRequest;
import iot.smarthome.ws.model.RegisterDeviceResponse;
import iot.smarthome.ws.model.ReportStatusRequest;
import iot.smarthome.ws.model.ReportStatusResponse;
import iot.smarthome.ws.model.SetDeviceStateRequest;
import iot.smarthome.ws.model.SetDeviceStateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeviceService {

    private static final Logger log = LoggerFactory.getLogger(DeviceService.class);

    private final DeviceRepository deviceRepository;
    private final CommandRecordRepository commandRecordRepository;

    public DeviceService(DeviceRepository deviceRepository,
                         CommandRecordRepository commandRecordRepository) {
        this.deviceRepository = deviceRepository;
        this.commandRecordRepository = commandRecordRepository;
    }

    public RegisterDeviceResponse registerDevice(RegisterDeviceRequest request) {
        RegisterDeviceResponse response = new RegisterDeviceResponse();
        String deviceId = trimToNull(request.deviceId);
        if (deviceId == null) {
            response.code = "INVALID_PARAMETER";
            response.message = "deviceId 不能为空";
            return response;
        }
        if (deviceRepository.existsById(deviceId)) {
            response.code = "DUPLICATE_DEVICE";
            response.message = "设备已存在: " + deviceId;
            response.deviceId = deviceId;
            log.info("[SOAP服务] registerDevice deviceId={} -> DUPLICATE_DEVICE", deviceId);
            return response;
        }
        String name = trimToNull(request.name);
        String type = trimToNull(request.type);
        String location = trimToNull(request.location);
        Device device = new Device(
                deviceId,
                name == null ? deviceId : name,
                type == null ? "other" : type,
                location == null ? "未填写" : location,
                false,
                false,
                0L
        );
        deviceRepository.save(device);
        response.code = "OK";
        response.message = "设备注册成功";
        response.deviceId = deviceId;
        log.info("[SOAP服务] registerDevice deviceId={} name={} -> OK", deviceId, device.name);
        return response;
    }

    public ReportStatusResponse reportStatus(ReportStatusRequest request) {
        ReportStatusResponse response = new ReportStatusResponse();
        String deviceId = trimToNull(request.deviceId);
        long now = System.currentTimeMillis();
        if (deviceId == null) {
            response.code = "INVALID_PARAMETER";
            response.message = "deviceId 不能为空";
            response.timestamp = now;
            return response;
        }
        Optional<Device> optional = deviceRepository.findById(deviceId);
        if (optional.isEmpty()) {
            response.code = "DEVICE_NOT_FOUND";
            response.message = "设备不存在: " + deviceId;
            response.deviceId = deviceId;
            response.timestamp = now;
            log.info("[SOAP服务] reportStatus deviceId={} -> DEVICE_NOT_FOUND", deviceId);
            return response;
        }
        Device device = optional.get();
        if (isSimulator(device)) {
            response.code = "SIMULATOR_MANAGED";
            response.message = "该设备通过独立模拟器上报";
            return response;
        }
        device.online = request.online;
        device.powerOn = request.powerOn;
        device.lastSeen = now;
        deviceRepository.save(device);
        response.code = "OK";
        response.message = "设备状态已更新";
        response.deviceId = deviceId;
        response.online = request.online;
        response.powerOn = request.powerOn;
        response.timestamp = now;
        log.info("[SOAP服务] reportStatus deviceId={} online={} powerOn={} -> OK",
                deviceId, request.online, request.powerOn);
        return response;
    }

    public QueryDeviceResponse queryDevice(QueryDeviceRequest request) {
        QueryDeviceResponse response = new QueryDeviceResponse();
        String deviceId = trimToNull(request.deviceId);
        if (deviceId == null) {
            response.code = "INVALID_PARAMETER";
            response.message = "deviceId 不能为空";
            return response;
        }
        Optional<Device> optional = deviceRepository.findById(deviceId);
        if (optional.isEmpty()) {
            response.code = "DEVICE_NOT_FOUND";
            response.message = "设备不存在: " + deviceId;
            log.info("[SOAP服务] queryDevice deviceId={} -> DEVICE_NOT_FOUND", deviceId);
            return response;
        }
        response.code = "OK";
        response.message = "查询成功";
        response.device = toInfo(optional.get());
        log.info("[SOAP服务] queryDevice deviceId={} -> OK", deviceId);
        return response;
    }

    public ListDevicesResponse listDevices() {
        List<Device> devices = deviceRepository.findAll();
        devices.sort(Comparator.comparing(device -> device.deviceId));
        ListDevicesResponse response = new ListDevicesResponse();
        response.code = "OK";
        response.message = "共 " + devices.size() + " 台设备";
        for (Device device : devices) {
            response.devices.add(toInfo(device));
        }
        log.info("[SOAP服务] listDevices -> OK, count={}", devices.size());
        return response;
    }

    public SetDeviceStateResponse setDeviceState(SetDeviceStateRequest request) {
        SetDeviceStateResponse response = new SetDeviceStateResponse();
        String deviceId = trimToNull(request.deviceId);
        long now = System.currentTimeMillis();
        if (deviceId == null) {
            response.code = "INVALID_PARAMETER";
            response.message = "deviceId 不能为空";
            response.timestamp = now;
            return response;
        }
        Optional<Device> optional = deviceRepository.findLockedByDeviceId(deviceId);
        if (optional.isEmpty()) {
            response.code = "DEVICE_NOT_FOUND";
            response.message = "设备不存在: " + deviceId;
            response.deviceId = deviceId;
            response.powerOn = false;
            response.timestamp = now;
            log.info("[SOAP服务] setDeviceState deviceId={} -> DEVICE_NOT_FOUND", deviceId);
            return response;
        }
        Device device = optional.get();
        String action = request.powerOn ? "TURN_ON" : "TURN_OFF";
        if (!isOnline(device)) {
            response.code = "DEVICE_OFFLINE";
            response.message = "设备离线，命令未执行";
            response.deviceId = deviceId;
            response.powerOn = device.powerOn;
            response.timestamp = now;
            commandRecordRepository.save(
                    new CommandRecord(deviceId, action, "DEVICE_OFFLINE", response.message, now)
            );
            log.info("[SOAP服务] setDeviceState deviceId={} action={} -> DEVICE_OFFLINE", deviceId, action);
            return response;
        }
        if (isSimulator(device)) {
            CommandRecord cmd = commandRecordRepository.save(
                    new CommandRecord(deviceId, action, "PENDING", "等待设备回执", now));
            response.code = "PENDING";
            response.deviceId = deviceId;
            response.powerOn = device.powerOn;
            response.timestamp = now;
            response.message = "命令 #" + cmd.id + " 已排队，等待设备确认";
            return response;
        }
        device.powerOn = request.powerOn;
        deviceRepository.save(device);
        String message = request.powerOn ? "命令已执行：设备已开启" : "命令已执行：设备已关闭";
        response.code = "OK";
        response.message = message;
        response.deviceId = deviceId;
        response.powerOn = request.powerOn;
        response.timestamp = now;
        commandRecordRepository.save(new CommandRecord(deviceId, action, "OK", message, now));
        log.info("[SOAP服务] setDeviceState deviceId={} action={} -> OK", deviceId, action);
        return response;
    }

    public QueryCommandHistoryResponse queryCommandHistory(QueryCommandHistoryRequest request) {
        QueryCommandHistoryResponse response = new QueryCommandHistoryResponse();
        String deviceId = trimToNull(request.deviceId);
        if (deviceId == null) {
            response.code = "INVALID_PARAMETER";
            response.message = "deviceId 不能为空";
            return response;
        }
        if (request.limit < 1 || request.limit > 100) {
            response.code = "INVALID_PARAMETER";
            response.message = "limit 必须在 1~100 之间";
            return response;
        }
        if (!deviceRepository.existsById(deviceId)) {
            response.code = "DEVICE_NOT_FOUND";
            response.message = "设备不存在: " + deviceId;
            return response;
        }
        List<CommandRecord> records = commandRecordRepository.findByDeviceIdOrderByIdDesc(
                deviceId, PageRequest.of(0, request.limit)
        );
        response.code = "OK";
        response.message = "共 " + records.size() + " 条命令记录";
        for (CommandRecord record : records) {
            response.commands.add(toCommandInfo(record));
        }
        log.info("[SOAP服务] queryCommandHistory deviceId={} limit={} -> OK, count={}",
                deviceId, request.limit, records.size());
        return response;
    }

    private boolean isSimulator(Device device) {
        return "sim-light".equals(device.type);
    }

    private boolean isOnline(Device device) {
        return device.online && (!isSimulator(device) || System.currentTimeMillis() - device.lastSeen <= 15000);
    }

    public record Work(Long commandId, boolean powerOn) {}

    private Device simulator(String deviceId) {
        return deviceRepository.findLockedByDeviceId(deviceId).filter(this::isSimulator)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "模拟设备不存在"));
    }

    public Work poll(String deviceId) {
        Device device = simulator(deviceId);
        device.online = true;
        device.lastSeen = System.currentTimeMillis();
        return commandRecordRepository.findFirstByDeviceIdAndResultCodeOrderByIdAsc(deviceId, "PENDING")
                .map(cmd -> new Work(cmd.id, "TURN_ON".equals(cmd.action)))
                .orElse(new Work(null, device.powerOn));
    }

    public void confirm(String deviceId, long commandId, boolean actualPower) {
        Device device = simulator(deviceId);
        CommandRecord cmd = commandRecordRepository.findById(commandId)
                .filter(c -> deviceId.equals(c.deviceId))
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "命令不存在"));
        boolean requested = "TURN_ON".equals(cmd.action);
        if (requested == actualPower && "OK".equals(cmd.resultCode)) return;
        var oldest = commandRecordRepository.findFirstByDeviceIdAndResultCodeOrderByIdAsc(deviceId, "PENDING");
        if (oldest.isEmpty() || !oldest.get().id.equals(commandId) || requested != actualPower) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "回执必须对应队首命令和实际执行状态");
        }
        device.powerOn = actualPower;
        device.online = true;
        device.lastSeen = System.currentTimeMillis();
        cmd.resultCode = "OK";
        cmd.message = "设备已回执，实际状态为" + (actualPower ? "开启" : "关闭");
    }

    private DeviceInfo toInfo(Device device) {
        DeviceInfo info = new DeviceInfo();
        info.deviceId = device.deviceId;
        info.name = device.name;
        info.type = device.type;
        info.location = device.location;
        info.online = isOnline(device);
        info.powerOn = device.powerOn;
        info.lastSeen = device.lastSeen;
        return info;
    }

    private CommandInfo toCommandInfo(CommandRecord record) {
        CommandInfo info = new CommandInfo();
        info.id = record.id == null ? 0L : record.id;
        info.deviceId = record.deviceId;
        info.action = record.action;
        info.resultCode = record.resultCode;
        info.message = record.message;
        info.timestamp = record.timestamp;
        return info;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
