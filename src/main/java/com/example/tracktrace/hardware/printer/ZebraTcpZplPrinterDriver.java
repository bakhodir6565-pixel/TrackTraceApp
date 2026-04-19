package com.example.tracktrace.hardware.printer;

import com.example.tracktrace.entity.HardwareDevice;
import com.example.tracktrace.enums.DriverType;
import com.example.tracktrace.hardware.DriverSettingsUtil;
import com.example.tracktrace.hardware.PrinterDriver;
import com.example.tracktrace.hardware.model.PrintCommand;
import com.example.tracktrace.hardware.model.PrintResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ZebraTcpZplPrinterDriver implements PrinterDriver {
    private final DriverSettingsUtil settingsUtil;

    @Override
    public DriverType supportedDriver() {
        return DriverType.ZEBRA_TCP_ZPL;
    }

    @Override
    public PrintResult print(HardwareDevice device, PrintCommand command) {
        Map<String, Object> st = settingsUtil.settings(device);

        String host = device.getHost();
        if (host == null || host.isBlank()) host = settingsUtil.str(st, "host", null);

        int port = device.getPort() != null ? device.getPort() : settingsUtil.intVal(st, "port", 9100);

        if (host == null || host.isBlank()) {
            throw new RuntimeException("Zebra host is missing");
        }

        String zpl = command.rawZpl();
        if (zpl == null || zpl.isBlank()) {
            zpl = buildDefaultZpl(command);
        }

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 3000);
            OutputStream os = socket.getOutputStream();
            os.write(zpl.getBytes(StandardCharsets.UTF_8));
            os.flush();
        } catch (Exception e) {
            throw new RuntimeException("Zebra TCP print failed: " + e.getMessage(), e);
        }

        return new PrintResult(true, "Printed via Zebra TCP", "ZEBRA-" + UUID.randomUUID());
    }

    private String buildDefaultZpl(PrintCommand c) {
        if ("TEST".equalsIgnoreCase(c.labelType())) {
            String txt = c.freeText() == null ? "TEST PRINT" : c.freeText();
            return "^XA\n^FO50,50^A0N,40,40^FD" + safe(txt) + "^FS\n^XZ";
        }

        return "^XA\n" +
                "^FO40,40^A0N,30,30^FDSSCC:^FS\n" +
                "^FO40,80^BY2\n" +
                "^BCN,100,Y,N,N\n" +
                "^FD" + safe(c.sscc()) + "^FS\n" +
                "^FO40,210^A0N,25,25^FDGTIN: " + safe(c.gtin()) + "^FS\n" +
                "^FO40,245^A0N,25,25^FDBoxes: " + (c.boxCount() == null ? 0 : c.boxCount()) + "^FS\n" +
                "^XZ";
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("^", "").replace("~", "");
    }
}