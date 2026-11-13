package com.JeanEsguerra.atiende.chat.controlador;

import com.JeanEsguerra.atiende.chat.dto.ChatRequest;
import com.JeanEsguerra.atiende.chat.dto.ChatResponse;
import com.JeanEsguerra.atiende.chat.servicio.ChatbotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatbotService chatbotService;

    public ChatController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping
    public ChatResponse conversar(@Valid @RequestBody ChatRequest request) {
        return chatbotService.conversar(request);
    }
}

