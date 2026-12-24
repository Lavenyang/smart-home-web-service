package iot.smarthome.web;

import iot.smarthome.device.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/simulator/{deviceId}")
public class SimulatorController {
    private final DeviceService service;

    public SimulatorController(DeviceService service) {
        this.service = service;
    }

    @PostMapping("/poll")
    public DeviceService.Work poll(@PathVariable String deviceId) {
        return service.poll(deviceId);
    }

    public record Receipt(Boolean powerOn) {}

    @PostMapping("/commands/{commandId}/ack")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@PathVariable String deviceId, @PathVariable long commandId, @RequestBody Receipt receipt) {
        if (receipt.powerOn() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "缺少实际状态");
        service.confirm(deviceId, commandId, receipt.powerOn());
    }
}
