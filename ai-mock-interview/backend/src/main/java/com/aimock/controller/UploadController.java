package com.aimock.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

import java.util.Map;
import com.aimock.service.ResumeService;
import com.aimock.model.Resume;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
    private final ResumeService resumeService;

    public UploadController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/resume")
    public ResponseEntity<Map<String, Object>> uploadResume(@RequestPart("file") MultipartFile file) {
        Resume r = resumeService.saveAndParse(file);
        return ResponseEntity.ok(Map.of(
                "id", r.getId(),
                "filename", r.getFilename(),
                "size", r.getSize()
        ));
    }
}
