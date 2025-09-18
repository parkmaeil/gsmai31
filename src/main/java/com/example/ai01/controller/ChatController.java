package com.example.ai01.controller;

import com.example.ai01.record.ActorsFilms;
import com.example.ai01.service.ChatService;
import com.example.ai01.service.SampleEmbeddingService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;
    private final SampleEmbeddingService embeddingService;
    public ChatController(ChatService chatService, SampleEmbeddingService embeddingService) {
        this.chatService = chatService;
        this.embeddingService = embeddingService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String question){
        return chatService.ollama(question);
    }

    @GetMapping("/actor")
    public List<ActorsFilms> actor(@RequestParam String actor){
        return chatService.actorsFilms2(actor);
    }

    @GetMapping("/map")
    public Map<String, Object> maps(){
        return chatService.maps();
    }

    @GetMapping("/embedding")
    public List<Document> getEmbedding(){
        return  embeddingService.getEmbedding();
    }
}
