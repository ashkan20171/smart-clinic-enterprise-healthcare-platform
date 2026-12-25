package com.ashkan.smartclinic.reporting;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/** Optional Stimulsoft Reports.JAVA bridge. The application remains buildable without the commercial SDK. */
@Service
public class StimulsoftReportService {
    private final ObjectMapper mapper;
    private final Path templateDirectory;
    private final String licenseKey;

    public StimulsoftReportService(ObjectMapper mapper,
            @Value("${reports.templates-directory:./reports}") String templateDirectory,
            @Value("${STIMULSOFT_LICENSE_KEY:}") String licenseKey) {
        this.mapper = mapper;
        this.templateDirectory = Path.of(templateDirectory).toAbsolutePath().normalize();
        this.licenseKey = licenseKey == null ? "" : licenseKey.trim();
    }

    public byte[] export(String reportKey, String format, Object data) {
        if (reportKey == null || !reportKey.matches("[a-zA-Z0-9_-]{1,80}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report key");
        }
        String normalized = format == null ? "" : format.toLowerCase(Locale.ROOT);
        if (!normalized.equals("pdf") && !normalized.equals("xlsx")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supported formats are pdf and xlsx");
        }
        Path template = templateDirectory.resolve(reportKey + ".mrt").normalize();
        if (!template.startsWith(templateDirectory) || !Files.isRegularFile(template)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stimulsoft report template was not found");
        }
        try {
            Class<?> serializeManager = Class.forName("com.stimulsoft.report.StiSerializeManager");
            Class<?> reportType = Class.forName("com.stimulsoft.report.StiReport");
            Class<?> exportManager = Class.forName("com.stimulsoft.report.StiExportManager");
            if (!licenseKey.isBlank()) {
                Class<?> licenseType = Class.forName("com.stimulsoft.base.licenses.StiLicense");
                licenseType.getMethod("setKey", String.class).invoke(null, licenseKey);
            }
            Object report;
            try (InputStream input = Files.newInputStream(template)) {
                report = serializeManager.getMethod("deserializeReport", InputStream.class).invoke(null, input);
            }
            byte[] json = mapper.writeValueAsBytes(Map.of("Data", data));
            Method registerJson = reportType.getMethod("regJsonData", String.class, byte[].class, boolean.class);
            registerJson.invoke(report, "SmartClinic", json, true);
            reportType.getMethod("render").invoke(report);
            try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                String methodName = normalized.equals("pdf") ? "exportPdf" : "exportExcel";
                exportManager.getMethod(methodName, reportType, java.io.OutputStream.class).invoke(null, report, output);
                return output.toByteArray();
            }
        } catch (ClassNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Stimulsoft Reports.JAVA SDK is not installed. Activate the stimulsoft Maven profile and configure its license.");
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Stimulsoft report rendering failed: " + ex.getClass().getSimpleName());
        }
    }
}
