package ma.enset.banque.chat.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final ChatClient chat;
    private final ObjectProvider<ToolCallbackProvider> providers;
    private final boolean modelEnabled;
    private final ObjectMapper json;

    public ChatService(ChatClient.Builder builder, ObjectProvider<ToolCallbackProvider> providers,
                       ObjectMapper json, @Value("${OPENAI_API_KEY:}") String apiKey) {
        this.chat = builder.build();
        this.providers = providers;
        this.json = json;
        this.modelEnabled = !apiKey.isBlank() && !apiKey.equals("local");
    }

    public String answer(String message) {
        var tools = providers.stream()
            .flatMap(provider -> Arrays.stream(provider.getToolCallbacks()))
            .toArray(org.springframework.ai.tool.ToolCallback[]::new);

        if (modelEnabled) {
            return chat.prompt()
                .system("Tu es un assistant bancaire en lecture seule. Réponds en français. "
                    + "Utilise les outils pour consulter les données. Ne divulgue pas de RIB complet.")
                .user(message)
                .toolCallbacks(tools)
                .call()
                .content();
        }

        String text = Normalizer.normalize(message.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        String target;
        if (text.contains("virement")) {
            target = "list_transfers";
        } else if (text.contains("beneficiaire")) {
            target = "list_beneficiaries";
        } else {
            return "Tu peux me demander la liste des bénéficiaires ou des virements.";
        }

        return Arrays.stream(tools)
            .filter(tool -> tool.getToolDefinition().name().endsWith(target))
            .findFirst()
            .map(tool -> formatResult(tool.call("{}")))
            .orElse("Le service de consultation est indisponible.");
    }

    private String formatResult(String payload) {
        try {
            JsonNode response = json.readTree(payload);
            JsonNode parts = response.isArray() ? response : response.path("content");
            if (parts.isArray() && !parts.isEmpty() && parts.get(0).has("text")) {
                payload = parts.get(0).get("text").asText();
            } else if (response.isTextual()) {
                payload = response.asText();
            }
        } catch (JsonProcessingException ignored) {
            // Certains callbacks renvoient directement du texte.
        }
        return payload.isBlank() ? "Aucune donnée." : payload;
    }
}
