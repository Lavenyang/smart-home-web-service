package iot.smarthome.web;

import iot.smarthome.device.DeviceService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/devices")
public class DeviceRestController {

    private final DeviceService deviceService;

    public DeviceRestController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    public ListDevicesResponse list() {
        return deviceService.listDevices();
    }

    @GetMapping("/{deviceId}")
    public QueryDeviceResponse get(@PathVariable String deviceId) {
        QueryDeviceRequest request = new QueryDeviceRequest();
        request.deviceId = deviceId;
        return deviceService.queryDevice(request);
    }

    @PostMapping
    public RegisterDeviceResponse register(@RequestBody RegisterDeviceRequest request) {
        return deviceService.registerDevice(request);
    }

    @PostMapping("/{deviceId}/status")
    public ReportStatusResponse reportStatus(@PathVariable String deviceId,
                                             @RequestBody StatusRequest body) {
        ReportStatusRequest request = new ReportStatusRequest();
        request.deviceId = deviceId;
        request.online = body != null && body.online;
        request.powerOn = body != null && body.powerOn;
        return deviceService.reportStatus(request);
    }

    @PostMapping("/{deviceId}/command")
    public SetDeviceStateResponse command(@PathVariable String deviceId,
                                          @RequestBody CommandRequest body) {
        SetDeviceStateRequest request = new SetDeviceStateRequest();
        request.deviceId = deviceId;
        request.powerOn = body != null && body.powerOn;
        return deviceService.setDeviceState(request);
    }

    @GetMapping("/{deviceId}/history")
    public QueryCommandHistoryResponse history(@PathVariable String deviceId,
                                               @RequestParam(name = "limit", defaultValue = "10") int limit) {
        QueryCommandHistoryRequest request = new QueryCommandHistoryRequest();
        request.deviceId = deviceId;
        request.limit = limit;
        return deviceService.queryCommandHistory(request);
    }

    public static class CommandRequest {
        public boolean powerOn;
    }

    public static class StatusRequest {
        public boolean online;
        public boolean powerOn;
    }
}
