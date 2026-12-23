package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "QueryCommandHistoryRequest", propOrder = {"deviceId", "limit"})
@XmlRootElement(name = "QueryCommandHistoryRequest")
public class QueryCommandHistoryRequest {
    public String deviceId;
    public int limit;
}
