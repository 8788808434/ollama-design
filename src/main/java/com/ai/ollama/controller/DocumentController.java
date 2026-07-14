package com.ai.ollama.controller;

import com.ai.ollama.service.ChatService;
import com.ai.ollama.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/document")
@Slf4j
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/ingest")
    public String ingest(){
        log.info("inside ingest chat controller");
        return documentService.ingest("/Detailed_Bank_Policy_Document.pdf");
    }
}
