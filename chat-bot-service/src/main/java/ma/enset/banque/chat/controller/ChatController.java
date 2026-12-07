package ma.enset.banque.chat.controller;

import java.util.Map;
import ma.enset.banque.chat.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank() || message.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question de 1 à 2000 caractères attendue.");
        }
        return Map.of("answer", service.answer(message));
    }
}
