package com.ai.ollama.service.impl;

import com.ai.ollama.service.ChatService;
import com.ai.ollama.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final VectorStore vectorStore;

    public String ingest(String path) {

        PagePdfDocumentReader reader =
                new PagePdfDocumentReader(path);

        List<Document> docs = reader.get();

        TokenTextSplitter splitter =
                new TokenTextSplitter();

        List<Document> chunks =
                splitter.split(docs);

        vectorStore.add(chunks);
        return "successFully ingest";
    }
}
