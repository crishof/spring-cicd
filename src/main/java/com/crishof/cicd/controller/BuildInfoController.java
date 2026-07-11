package com.crishof.cicd.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
 * Endpoint que muestra información del build de CI.
 * Los valores vienen de application.yml → info.app.build.*
 * que a su vez lee de variables de entorno inyectadas por GitHub Actions:
 *   BUILD_NUMBER, BUILD_TIME, GIT_COMMIT, GIT_BRANCH
 *
 * En producción esto permite ver desde qué commit se generó la imagen actual,
 * útil para debugging y auditoría.
 */
@RestController
@RequestMapping("/api/build")
public class BuildInfoController {

    @Value("${info.app.name}")
    private String appName;

    @Value("${info.app.version}")
    private String appVersion;

    @Value("${info.app.build.number:local}")
    private String buildNumber;

    @Value("${info.app.build.time:unknown}")
    private String buildTime;

    @Value("${info.app.build.commit:unknown}")
    private String buildCommit;

    @Value("${info.app.build.branch:unknown}")
    private String buildBranch;

    @GetMapping
    public ResponseEntity<Map<String, String>> getBuildInfo() {
        return ResponseEntity.ok(Map.of(
                "app", appName,
                "version", appVersion,
                "buildNumber", buildNumber,
                "buildTime", buildTime,
                "gitCommit", buildCommit,
                "gitBranch", buildBranch
        ));
    }
}
