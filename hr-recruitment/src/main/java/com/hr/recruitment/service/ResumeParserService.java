package com.hr.recruitment.service;

import com.hr.recruitment.dto.ParsedResumeDTO;

public interface ResumeParserService {
    ParsedResumeDTO parseResume(String filePath);
    ParsedResumeDTO parseResumeContent(String content);
    String extractDedupHash(ParsedResumeDTO parsed);
}