package com.example.crud_with_vaadin;

/**
 * JSON body returned by GET /api/info.
 */
public record AppInfo(String studentId, String applicationName, String version) {
}
