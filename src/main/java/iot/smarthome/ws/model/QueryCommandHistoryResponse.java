package iot.smarthome.ws.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "QueryCommandHistoryResponse", propOrder = {"code", "message", "commands"})
@XmlRootElement(name = "QueryCommandHistoryResponse")
public class QueryCommandHistoryResponse {
    public String code;
    public String message;

    @XmlElementWrapper(name = "commands")
    @XmlElement(name = "command")
    public List<CommandInfo> commands = new ArrayList<CommandInfo>();
}
