package iot.smarthome.ws;

import iot.smarthome.config.WebServiceConfig;
import iot.smarthome.device.DeviceService;
import iot.smarthome.ws.model.ListDevicesRequest;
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
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class SmartHomeEndpoint {

    private final DeviceService deviceService;

    public SmartHomeEndpoint(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "RegisterDeviceRequest")
    @ResponsePayload
    public RegisterDeviceResponse registerDevice(@RequestPayload RegisterDeviceRequest request) {
        requireDeviceId(request.deviceId);
        return deviceService.registerDevice(request);
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "ReportStatusRequest")
    @ResponsePayload
    public ReportStatusResponse reportStatus(@RequestPayload ReportStatusRequest request) {
        requireDeviceId(request.deviceId);
        return deviceService.reportStatus(request);
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "QueryDeviceRequest")
    @ResponsePayload
    public QueryDeviceResponse queryDevice(@RequestPayload QueryDeviceRequest request) {
        requireDeviceId(request.deviceId);
        return deviceService.queryDevice(request);
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "ListDevicesRequest")
    @ResponsePayload
    public ListDevicesResponse listDevices(@RequestPayload ListDevicesRequest request) {
        return deviceService.listDevices();
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "SetDeviceStateRequest")
    @ResponsePayload
    public SetDeviceStateResponse setDeviceState(@RequestPayload SetDeviceStateRequest request) {
        requireDeviceId(request.deviceId);
        return deviceService.setDeviceState(request);
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "QueryCommandHistoryRequest")
    @ResponsePayload
    public QueryCommandHistoryResponse queryCommandHistory(@RequestPayload QueryCommandHistoryRequest request) {
        requireDeviceId(request.deviceId);
        return deviceService.queryCommandHistory(request);
    }

    private static void requireDeviceId(String deviceId) {
        if (deviceId == null || deviceId.trim().isEmpty()) {
            throw new InvalidParameterException();
        }
    }
}
