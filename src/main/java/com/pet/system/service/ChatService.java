package com.pet.system.service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class ChatService {

    private final RestTemplate restTemplate;
    private final String apiKey;

    public ChatService() {
        this.restTemplate = new RestTemplate();
        
        // Load API Key from .env or system environment
        String key = null;
        try {
            Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
            key = dotenv.get("GROQ_API_KEY");
            if (key == null || key.isEmpty() || "mock_key".equalsIgnoreCase(key)) {
                key = dotenv.get("OPENAI_API_KEY");
            }
        } catch (Exception e) {
            System.out.println("Could not load Dotenv file: " + e.getMessage());
        }
        if (key == null || key.isEmpty() || "mock_key".equalsIgnoreCase(key)) {
            key = System.getenv("GROQ_API_KEY");
            if (key == null || key.isEmpty() || "mock_key".equalsIgnoreCase(key)) {
                key = System.getenv("OPENAI_API_KEY");
            }
        }
        this.apiKey = (key == null || key.isEmpty()) ? "mock_key" : key;
    }

    public String getChatResponse(String userMessage) {
        if ("mock_key".equals(apiKey)) {
            return getMockResponse(userMessage);
        }

        try {
            String url = apiKey.startsWith("gsk_") ? "https://api.groq.com/openai/v1/chat/completions" : "https://api.openai.com/v1/chat/completions";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", apiKey.startsWith("gsk_") ? "llama-3.3-70b-versatile" : "gpt-3.5-turbo");
            
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are an expert zoologist and veterinarian AI assistant specializing in Climate-Based Animal Suitability. " +
                    "Your job is to advise users whether pets or farm animals can thrive in specific locations based on climate parameters (temperature, humidity, rainfall, altitude). " +
                    "Provide clear, structured, and helpful answers. Be empathetic about animal welfare.");
            messages.add(systemMessage);

            Map<String, String> userPrompt = new HashMap<>();
            userPrompt.put("role", "user");
            userPrompt.put("content", userMessage);
            messages.add(userPrompt);

            requestBody.put("messages", messages);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);

            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) choice.get("message");
                    return message.get("content");
                }
            }
            return getMockResponse(userMessage);
        } catch (Exception e) {
            System.out.println("OpenAI API call failed, falling back to expert rule engine: " + e.getMessage());
            return getMockResponse(userMessage);
        }
    }

    private String getMockResponse(String userMessage) {
        String msg = userMessage.toLowerCase();

        if (msg.contains("husky") && (msg.contains("chennai") || msg.contains("hyderabad") || msg.contains("visakhapatnam"))) {
            return "🐶 **Siberian Huskies in Hot Climates (Chennai/Hyderabad):**\n\n" +
                    "Siberian Huskies are native to Siberia, where they are acclimated to sub-zero temperatures. " +
                    "They possess a thick, double coat designed to trap heat and keep them warm.\n\n" +
                    "**Suitability Analysis:**\n" +
                    "- **Chennai/Hyderabad temperatures (32°C - 40°C)** are far outside their optimal comfort zone (-20°C to 20°C).\n" +
                    "- Keeping a Husky in these cities will score around **35% (Not Recommended)**.\n\n" +
                    "**Welfare Warnings & Care Tips:**\n" +
                    "- If you already have one, they **MUST** live in a 24/7 air-conditioned room.\n" +
                    "- Limit walks to early mornings (before 6 AM) or late evenings to prevent paw burns and heatstroke.\n" +
                    "- Provide ice water and never shave their double coat (it actually protects them from sunburn, though it doesn't cool them down in extreme heat).";
        }

        if (msg.contains("rabbit") && msg.contains("chennai")) {
            return "🐰 **Rabbits in Chennai:**\n\n" +
                    "Rabbits are highly sensitive to heat stress because they cannot sweat or pant efficiently. " +
                    "Ambient temperatures above 30°C can quickly lead to life-threatening heatstroke.\n\n" +
                    "**Suitability Analysis:**\n" +
                    "- Chennai's high humidity (often >80%) and temperatures exceeding 33°C make it a **Good-to-Moderate Match (around 65%)** ONLY if kept indoors.\n" +
                    "- Out-door cages in Chennai during summer are **Not Recommended (Below 50%)**.\n\n" +
                    "**Key Care Tips:**\n" +
                    "- Keep rabbits indoors in well-ventilated rooms with fans or air-conditioners.\n" +
                    "- Place a frozen water bottle wrapped in a towel inside their enclosure for them to lean against to cool down.\n" +
                    "- Provide unlimited fresh water and crisp, wet leafy greens.";
        }

        if (msg.contains("labrador")) {
            return "🦮 **Labrador Retriever Suitability:**\n\n" +
                    "Labradors are highly adaptable, making them one of the most popular dogs globally. " +
                    "They have a double coat that protects them from both cold water and mild heat.\n\n" +
                    "**Suitability Analysis:**\n" +
                    "- In temperate or coastal regions (like Visakhapatnam), they score **85% (Good Match)**.\n" +
                    "- In extremely hot arid climates (like Delhi/Hyderabad summers), they score **72% (Good/Moderate Match)** and need shade and air circulation.\n\n" +
                    "**Care Recommendations:**\n" +
                    "- Regular brushing to manage shedding, especially when seasonal temperatures shift.\n" +
                    "- Ensure access to fresh water since they are active dogs and dehydrate quickly.";
        }

        if (msg.contains("low maintenance") || msg.contains("low-maintenance")) {
            return "🐢 **Low-Maintenance Animal Recommendations:**\n\n" +
                    "If you are looking for animals that are resilient to climate shifts and require less daily upkeep, consider:\n\n" +
                    "1. **Indian Star Tortoise / Red-Eared Sliders** (Strictly follow legal guidelines on adoption): Extremely resilient to tropical climates, requiring small enclosures and simple diets.\n" +
                    "2. **Domestic Shorthair Cats:** Highly adaptable to standard Indian room temperatures, requiring minimal grooming.\n" +
                    "3. **Lovebirds/Budgies:** Thrive in warmer climates with a simple cage setup, clean water, and mixed seeds.\n" +
                    "4. **Goats (for small farms):** High environmental resilience, feeding on dry forage and requiring minimal shelter complexity.";
        }

        if (msg.contains("suitability score") || msg.contains("explain the score")) {
            return "📊 **How the Climate Suitability Score is Calculated:**\n\n" +
                    "Our engine uses a weighted compatibility algorithm to compare your local environment parameters with the animal's native/biological comfort thresholds:\n\n" +
                    "- **Temperature (40% weight):** The most critical factor for metabolic stability.\n" +
                    "- **Humidity (25% weight):** Affects evaporation (sweating/panting) cooling capability.\n" +
                    "- **Rainfall (20% weight):** Impacts habitat comfort and disease prevalence.\n" +
                    "- **Altitude (15% weight):** Critical for lung capacity and oxygen availability (particularly for alpine or highland animals).\n\n" +
                    "**Score Ranges:**\n" +
                    "- 🟢 **90%-100%:** Excellent Match (animal thrives naturally).\n" +
                    "- 🟡 **70%-89%:** Good Match (requires minor seasonal care).\n" +
                    "- 🟠 **50%-69%:** Moderate Match (requires active environment management).\n" +
                    "- 🔴 **Below 50%:** Not Recommended (dangerous to animal welfare).";
        }

        return "🐾 **Welcome to the Smart Pet Recommendation Assistant!**\n\n" +
                "I am ready to help you with location-based suitability advice. Try asking me questions like:\n" +
                "- *Can a Husky live in Hyderabad?*\n" +
                "- *Can I keep a rabbit in Chennai?*\n" +
                "- *Suggest low-maintenance pets for hot climates.*\n" +
                "- *Explain how the suitability score is computed.*";
    }
}
