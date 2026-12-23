package iot.smarthome.ws;

import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;
import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;

@SoapFault(faultCode = FaultCode.CLIENT, faultStringOrReason = "deviceId 不能为空")
public class InvalidParameterException extends RuntimeException {

    public InvalidParameterException() {
        super("deviceId 不能为空");
    }
}
