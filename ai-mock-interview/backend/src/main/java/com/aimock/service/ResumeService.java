package com.aimock.service;

import com.aimock.model.Resume;
import com.aimock.repository.ResumeRepository;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeService {
    private final ResumeRepository resumeRepository;
    private final Tika tika = new Tika();

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    public Resume saveAndParse(MultipartFile file) {
        try {
            Resume r = new Resume();
            r.setFilename(file.getOriginalFilename());
            r.setContentType(file.getContentType());
            r.setSize(file.getSize());
            String text = tika.parseToString(file.getInputStream());
            r.setText(text);
            return resumeRepository.save(r);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse resume", e);
        }
    }

    public Resume get(Long id) {
        return resumeRepository.findById(id).orElse(null);
    }
}
