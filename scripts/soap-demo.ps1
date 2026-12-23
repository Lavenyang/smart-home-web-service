param(
    [string]$BaseUrl = 'http://localhost:8080'
)

$ErrorActionPreference = 'Continue'
$projectRoot = Split-Path -Parent $PSScriptRoot
$evidenceDir = Join-Path $projectRoot 'evidence\soap'
New-Item -ItemType Directory -Force -Path $evidenceDir | Out-Null
$soapUrl = "$BaseUrl/ws"
$wsdlUrl = "$BaseUrl/ws/smarthome.wsdl"

function Invoke-Soap {
    param(
        [string]$Name,
        [string]$Xml
    )
    $requestPath = Join-Path $evidenceDir ($Name + '_request.xml')
    $responsePath = Join-Path $evidenceDir ($Name + '_response.xml')
    Set-Content -LiteralPath $requestPath -Value $Xml -Encoding UTF8
    try {
        $response = Invoke-WebRequest -Uri $soapUrl -Method Post -Body $Xml `
            -ContentType 'text/xml; charset=utf-8' -Headers @{ SOAPAction = '""' } `
            -UseBasicParsing -SkipHttpErrorCheck -TimeoutSec 30
        $content = $response.Content
        Set-Content -LiteralPath $responsePath -Value $content -Encoding UTF8
        $code = ''
        $match = [regex]::Match($content, '<(?:\w+:)?code>(.*?)</(?:\w+:)?code>')
        if ($match.Success) {
            $code = $match.Groups[1].Value
        }
        $fault = $content -match 'Fault'
        Write-Output ("{0,-28} HTTP={1} code={2} fault={3}" -f $Name, $response.StatusCode, $code, $fault)
    } catch {
        Write-Output ("{0,-28} ERROR {1}" -f $Name, $_.Exception.Message)
    }
}

Write-Output '== 检查 WSDL =='
try {
    $wsdl = Invoke-WebRequest -Uri $wsdlUrl -UseBasicParsing -TimeoutSec 20
    Set-Content -LiteralPath (Join-Path $evidenceDir '00_smarthome.wsdl.xml') -Value $wsdl.Content -Encoding UTF8
    Write-Output ("WSDL HTTP=" + $wsdl.StatusCode + " bytes=" + $wsdl.RawContentLength)
} catch {
    Write-Output ("WSDL 获取失败，请确认服务已启动: " + $_.Exception.Message)
    exit 1
}

Write-Output '== 发送 SOAP 请求 =='

$register = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:RegisterDeviceRequest>
      <ns:deviceId>light-002</ns:deviceId>
      <ns:name>餐厅吊灯</ns:name>
      <ns:type>light</ns:type>
      <ns:location>餐厅</ns:location>
    </ns:RegisterDeviceRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '01_register_device' $register

$duplicate = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:RegisterDeviceRequest>
      <ns:deviceId>light-002</ns:deviceId>
      <ns:name>重复注册</ns:name>
      <ns:type>light</ns:type>
      <ns:location>餐厅</ns:location>
    </ns:RegisterDeviceRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '02_duplicate_device' $duplicate

$report = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:ReportStatusRequest>
      <ns:deviceId>light-002</ns:deviceId>
      <ns:online>true</ns:online>
      <ns:powerOn>false</ns:powerOn>
    </ns:ReportStatusRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '03_report_status' $report

$setOn = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:SetDeviceStateRequest>
      <ns:deviceId>light-002</ns:deviceId>
      <ns:powerOn>true</ns:powerOn>
    </ns:SetDeviceStateRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '04_set_device_state' $setOn

$query = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:QueryDeviceRequest>
      <ns:deviceId>light-002</ns:deviceId>
    </ns:QueryDeviceRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '05_query_device' $query

$list = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:ListDevicesRequest/>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '06_list_devices' $list

$history = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:QueryCommandHistoryRequest>
      <ns:deviceId>light-002</ns:deviceId>
      <ns:limit>10</ns:limit>
    </ns:QueryCommandHistoryRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '07_query_history' $history

$offline = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:SetDeviceStateRequest>
      <ns:deviceId>socket-001</ns:deviceId>
      <ns:powerOn>true</ns:powerOn>
    </ns:SetDeviceStateRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '08_offline_device' $offline

$missing = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:SetDeviceStateRequest>
      <ns:deviceId>ghost-001</ns:deviceId>
      <ns:powerOn>true</ns:powerOn>
    </ns:SetDeviceStateRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '09_device_not_found' $missing

$invalidParameter = @'
<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns="http://smarthome.iot/ws">
  <soapenv:Header/>
  <soapenv:Body>
    <ns:SetDeviceStateRequest>
      <ns:deviceId></ns:deviceId>
      <ns:powerOn>true</ns:powerOn>
    </ns:SetDeviceStateRequest>
  </soapenv:Body>
</soapenv:Envelope>
'@
Invoke-Soap '10_invalid_device_id' $invalidParameter

Write-Output ''
Write-Output ("证据文件目录: " + $evidenceDir)
Write-Output '提示：01 需要 light-002 不存在，若重复执行请先清空项目 data 目录并重启服务。'
