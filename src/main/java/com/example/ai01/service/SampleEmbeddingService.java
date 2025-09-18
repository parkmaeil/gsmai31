package com.example.ai01.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SampleEmbeddingService {
    private final VectorStore vectorStore; // PgVectorStore
    public SampleEmbeddingService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    // RAG : text file, pdf file, doc file ~~ ETL Pipeline
    public List<Document> getEmbedding(){
        List<Document> documents = List.of(
                new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
                new Document("The World is Big and Salvation Lurks Around the Corner"),
                new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

        vectorStore.add(documents); // 임베딩->vector_store 저장

        List<Document> results = this.vectorStore
                .similaritySearch(SearchRequest.builder().query("Spring").topK(1).build());

        System.out.println(results);

        return results;
    }
}
