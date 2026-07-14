package com.ai.ollama.service.impl;

import com.ai.ollama.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatClient.Builder builder;
    private final VectorStore vectorStore;
    //private final ChatClient chatClient;

    @Override
    public String getResponse(String message) {
        ChatClient chatClient = builder.build();
//        if(!message.isBlank()) {
//            return chatClient
//                    .prompt()
//                    .user(message).call().content();
//        }
//        else{
//            throw new IllegalStateException("No message provided");
//        }




                /*List<org.springframework.ai.document.Document> docs =
                        vectorStore.similaritySearch(
                                SearchRequest.builder()
                                        .query(message)
                                        .topK(3)
                                        .build());

                // No retrieval result
                if (docs == null || docs.isEmpty()) {

                    return chatClient.prompt(message)
                            .call()
                            .content();
                }

                String context = docs.stream()
                        .map(Document::getText)
                        .collect(Collectors.joining("\n"));

        String prompt = """
Use the context only if it is relevant to the question.

If the context is not relevant, answer using your own knowledge.

Context:
%s

Question:
%s
""".formatted(context, message);

                return chatClient.prompt(prompt)
                        .call()
                        .content();*/

        // Step 1: Determine whether RAG is needed
        if (!requiresDocumentSearch(message)) {

            return chatClient.prompt(message)
                    .call()
                    .content();
        }

        // Step 2: Retrieve relevant chunks
        List<Document> docs =
                vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(message)
                                .topK(3)
                                .build());

        // Step 3: Fallback if nothing found
        if (docs == null || docs.isEmpty()) {

            return chatClient.prompt(message)
                    .call()
                    .content();
        }

        // Step 4: Build context
        String context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // Step 5: RAG prompt
        String prompt = """
                Answer the user's question using the supplied context.

                If the context contains the answer,
                prioritize the context.

                If the context is unrelated,
                answer using your own knowledge.

                Context:
                %s

                Question:
                %s
                """.formatted(context, message);

        return chatClient.prompt(prompt)
                .call()
                .content();
            }

        private boolean requiresDocumentSearch(String question) {
            ChatClient chatClient = builder.build();

            String routerPrompt = """
                You are a query classifier.

                Determine whether the question requires
                searching company documents.

                Respond ONLY with:
                DOCUMENT
                or
                GENERAL

                Examples:

                Question: What is our leave policy?
                DOCUMENT

                Question: What does the employee handbook say about vacation?
                DOCUMENT

                Question: What is 4 + 5?
                GENERAL

                Question: Who is Virat Kohli?
                GENERAL

                Question: Explain Java Streams.
                GENERAL

                User Question:
                %s
                """.formatted(question);

            String response =
                    chatClient.prompt(routerPrompt)
                            .call()
                            .content();

            return response != null &&
                    response.trim().equalsIgnoreCase("DOCUMENT");
        }
    }


