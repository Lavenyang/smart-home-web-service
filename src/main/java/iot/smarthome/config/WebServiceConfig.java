package iot.smarthome.config;

import iot.smarthome.ws.model.CommandInfo;
import iot.smarthome.ws.model.DeviceInfo;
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
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.server.endpoint.interceptor.PayloadLoggingInterceptor;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.util.List;

@EnableWs
@Configuration
public class WebServiceConfig extends WsConfigurerAdapter {

    public static final String NAMESPACE = "http://smarthome.iot/ws";

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext applicationContext) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<MessageDispatcherServlet>(servlet, "/ws/*");
    }

    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(
                RegisterDeviceRequest.class,
                RegisterDeviceResponse.class,
                ReportStatusRequest.class,
                ReportStatusResponse.class,
                QueryDeviceRequest.class,
                QueryDeviceResponse.class,
                ListDevicesRequest.class,
                ListDevicesResponse.class,
                SetDeviceStateRequest.class,
                SetDeviceStateResponse.class,
                QueryCommandHistoryRequest.class,
                QueryCommandHistoryResponse.class,
                DeviceInfo.class,
                CommandInfo.class
        );
        return marshaller;
    }

    @Bean(name = "smarthome")
    public DefaultWsdl11Definition defaultWsdl11Definition(XsdSchema smarthomeSchema) {
        DefaultWsdl11Definition wsdl = new DefaultWsdl11Definition();
        wsdl.setPortTypeName("SmarthomePort");
        wsdl.setLocationUri("/ws");
        wsdl.setRequestSuffix("Request");
        wsdl.setResponseSuffix("Response");
        wsdl.setTargetNamespace(NAMESPACE);
        wsdl.setSchema(smarthomeSchema);
        return wsdl;
    }

    @Bean
    public XsdSchema smarthomeSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/smarthome.xsd"));
    }

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        interceptors.add(new PayloadLoggingInterceptor());
    }
}
