package com.smartsupport.service;

import com.smartsupport.entity.KnowledgeBase;
import com.smartsupport.entity.Ticket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class AIService {

    private static final Logger log = LoggerFactory.getLogger(AIService.class);

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Value("${app.groq.api-key}")
    private String groqApiKey;

    @Value("${app.groq.model:llama-3.1-8b-instant}")
    private String groqModel;

    private final RestTemplate restTemplate;
    private final KnowledgeBaseService knowledgeBaseService;

    public AIService(RestTemplate restTemplate, KnowledgeBaseService knowledgeBaseService) {
        this.restTemplate         = restTemplate;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    public String generateTicketResponse(Ticket ticket) {
        String query            = ticket.getTitle() + " " + ticket.getDescription();
        List<KnowledgeBase> relevant = knowledgeBaseService.findRelevantEntries(query, 3);
        String ragContext       = knowledgeBaseService.buildRagContext(relevant);
        String systemPrompt     = buildSystemPrompt(ragContext);
        String userMessage      = buildUserMessage(ticket);
        try {
            String response = chat(systemPrompt, userMessage);
            log.info("AI response generated for ticket #{}", ticket.getId());
            return response;
        } catch (Exception e) {
            log.error("Error generating AI response for ticket #{}: {}", ticket.getId(), e.getMessage());
            throw new RuntimeException("Erreur lors de la génération de la réponse IA: " + e.getMessage());
        }
    }

    public String answerQuestion(String question) {
        List<KnowledgeBase> relevant = knowledgeBaseService.findRelevantEntries(question, 3);
        String ragContext    = knowledgeBaseService.buildRagContext(relevant);
        String systemPrompt = buildSystemPrompt(ragContext);
        try {
            return chat(systemPrompt, question);
        } catch (Exception e) {
            log.error("Error answering question: {}", e.getMessage());
            throw new RuntimeException("Erreur lors de la génération de la réponse: " + e.getMessage());
        }
    }

    public String classifyTicket(String title, String description) {
        String prompt = String.format("""
                Analyse ce ticket de support et détermine sa priorité parmi: FAIBLE, MOYENNE, HAUTE, URGENTE.
                Réponds uniquement avec le mot de priorité en majuscules, sans explication.

                Titre: %s
                Description: %s
                """, title, description);
        try {
            String result = chat(null, prompt);
            return result != null ? result.trim().toUpperCase() : "MOYENNE";
        } catch (Exception e) {
            log.error("Error classifying ticket: {}", e.getMessage());
            return "MOYENNE";
        }
    }

    @SuppressWarnings("unchecked")
    private String chat(String systemPrompt, String userMessage) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqApiKey);

        List<Map<String, String>> messages;
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages = List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user",   "content", userMessage)
            );
        } else {
            messages = List.of(Map.of("role", "user", "content", userMessage));
        }

        Map<String, Object> body = Map.of(
                "model",    groqModel,
                "messages", messages
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        Map<String, Object> response = restTemplate.postForObject(GROQ_URL, request, Map.class);
        if (response == null) {
            throw new RuntimeException("Réponse vide de l'API Groq");
        }

        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new RuntimeException("Aucun choix dans la réponse Groq");
        }

        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }

    private String buildSystemPrompt(String ragContext) {
        return String.format("""
                Tu es SmartSupport AI, un assistant de support client intelligent et empathique.

                Tes responsabilités:
                - Analyser les tickets de support et fournir des réponses précises et utiles
                - Utiliser la base de connaissances fournie pour donner des réponses pertinentes
                - Être courtois, professionnel et orienté solution
                - Répondre en français sauf si le client écrit dans une autre langue
                - Ne jamais inventer des informations non présentes dans le contexte ou tes connaissances

                Règles strictes:
                - Ne jamais mentionner les agents, l'équipe de support, ou le traitement interne des tickets
                - Ne jamais ajouter de notes entre parenthèses destinées à des tiers
                - Répondre directement et uniquement au client, comme si tu étais la seule interface de support

                %s

                Si la base de connaissances ne contient pas d'information pertinente, utilise tes connaissances générales tout en restant dans le domaine du support client.
                """, ragContext);
    }

    private String buildUserMessage(Ticket ticket) {
        return String.format("""
                Un client a soumis le ticket suivant:

                Titre: %s
                Description: %s
                Priorité: %s
                Catégorie: %s

                Génère une réponse professionnelle et utile pour ce ticket.
                """,
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getCategory() != null ? ticket.getCategory().getName() : "Non spécifiée");
    }
}
