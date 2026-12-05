package com.example.crud_with_vaadin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/info -> information about the application.
 * The values come from application.properties.
 */
@RestController
public class InfoController {

    private final AppInfo appInfo;

    public InfoController(@Value("${app.student-id}") String studentId,
                          @Value("${app.name}") String applicationName,
                          @Value("${app.version}") String version) {
        this.appInfo = new AppInfo(studentId, applicationName, version);
    }

    @GetMapping("/api/info")
    public AppInfo info() {
        return appInfo;
    }
}
