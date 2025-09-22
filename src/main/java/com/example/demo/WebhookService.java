package com.example.demo.service;

import com.example.demo.model.GenerateWebhookResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    @Autowired
    private RestTemplate restTemplate;

    private static final String GENERATE_URL = 
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    @PostConstruct
    public void startProcess() {
        try {
            // 1. Prepare request body
            Map<String, String> body = new HashMap<>();
            body.put("name", "John Doe"); // change to your name
            body.put("regNo", "REG12347"); // change to your regNo
            body.put("email", "john@example.com"); // change to your email

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

            // 2. Call generateWebhook API
            ResponseEntity<GenerateWebhookResponse> response = restTemplate
                    .postForEntity(GENERATE_URL, request, GenerateWebhookResponse.class);

            GenerateWebhookResponse data = response.getBody();
            if (data == null) {
                System.out.println("Failed to get webhook response!");
                return;
            }

            System.out.println("Webhook: " + data.getWebhook());
            System.out.println("AccessToken: " + data.getAccessToken());

            // 3. Solve SQL Problem
            String finalQuery = solveSqlProblem("REG12347"); // pass regNo

            // 4. Submit final SQL query
            submitAnswer(data.getWebhook(), data.getAccessToken(), finalQuery);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String solveSqlProblem(String regNo) {
        int lastTwoDigits = Integer.parseInt(regNo.replaceAll("\\D", "")) % 100;

        // 👇 You must open the provided links and solve the SQL problem manually
        if (lastTwoDigits % 2 == 1) {
            return "SELECT * FROM Question1_Solution"; // replace with actual SQL query
        } else {
            return "SELECT * FROM Question2_Solution"; // replace with actual SQL query
        }
    }

    private void submitAnswer(String webhookUrl, String accessToken, String query) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken); // adds JWT as Authorization: Bearer <token>

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", query);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);

        System.out.println("Submission response: " + response.getBody());
    }
}
