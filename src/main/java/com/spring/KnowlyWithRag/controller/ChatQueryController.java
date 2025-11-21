package com.spring.KnowlyWithRag.controller;


import com.spring.KnowlyWithRag.service.RagChatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class ChatQueryController {

    private final RagChatService ragService;

    public ChatQueryController(RagChatService ragService) {
        this.ragService = ragService;
    }

    @GetMapping
    public String ask(@RequestParam("q") String question) throws Exception{
        return ragService.answer(question);
    }
}
