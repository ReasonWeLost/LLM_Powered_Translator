package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Path("/translator")
public class TranslatorResource {


    private static final String GEMINI_API_KEY = "AIzaSyC_DAZcbY3OpkIxuILuu3Wk2XvM5naddKY";
    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

    @POST
    @Path("/translate")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public Response translate(String englishText) {
        try {
            // Sanitize input to prevent JSON payload breakage
            String sanitizedText = englishText.replace("\"", "\\\"").replace("\n", " ");
            String prompt = "Please translate the following English text to Moroccan Arabic Dialect (Darija). Only return the translation, nothing else. Text: " + sanitizedText;

            // Construct the JSON payload
            String requestBody = String.format("""
                    {
                      "contents": [{
                        "parts":[{"text": "%s"}]
                      }]
                    }
                    """, prompt);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GEMINI_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // Parse the JSON response to extract just the translated text
                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode = mapper.readTree(response.body());
                String darijaTranslation = rootNode.path("candidates").get(0)
                        .path("content").path("parts").get(0)
                        .path("text").asText();

                return Response.ok(darijaTranslation.trim()).build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("LLM Error: " + response.body()).build();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error processing translation").build();
        }
    }
}