package com.web_app.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import org.springframework.stereotype.Component;

@Component
public class FeignErrorMessageExtractor {

    private final ObjectMapper objectMapper;

    public FeignErrorMessageExtractor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String extract(FeignException ex) {
        try {
            JsonNode node = objectMapper.readTree(ex.contentUTF8());
            if (node.has("message")) {
                return node.get("message").asText();
            }
        } catch (Exception ignored) {
            // reponse non-JSON ou vide : on retombe sur le message par defaut
        }
        return "Une erreur est survenue (code " + ex.status() + ")";
    }
}
