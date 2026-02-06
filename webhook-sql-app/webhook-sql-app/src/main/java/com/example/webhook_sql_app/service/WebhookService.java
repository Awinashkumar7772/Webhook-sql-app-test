package com.example.webhook_sql_app.service;

import com.example.webhook_sql_app.dto.GenerateWebhookRequest;
import com.example.webhook_sql_app.dto.GenerateWebhookResponse;
import com.example.webhook_sql_app.dto.SubmitQueryRequest;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void startProcess() {

        System.out.println("App started");

   
        GenerateWebhookRequest request =
                new GenerateWebhookRequest("John Doe", "REG12344", "john@example.com");

        String url =
                "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

      
        ResponseEntity<GenerateWebhookResponse> response =
                restTemplate.postForEntity(url, request, GenerateWebhookResponse.class);

        GenerateWebhookResponse data = response.getBody();
        if (data == null) {
            System.out.println("No response received");
            return;
        }

        System.out.println(" Webhook received");
        System.out.println("Token received");

       
        String sqlQuery = getFinalSql();

       
        submitAnswer(data.getWebhook(), data.getAccessToken(), sqlQuery);
    }

    private String getFinalSql() {
        return """
               Select d.department_name,
               round(avg(timestamodiff(year, e.DOB, curdate())),2) AS average_age,
               group_concat(concat(e.FIRST_NAME,' ',e.LAST_NAME) separator ', ')
        from employee e
        join payments p ON e.EMP_ID = p.EMP_ID
        join department d ON e.DEPARTMENT = d.DEPARTMENT_ID
        where p.AMOUNT > 70000
        group by d.DEPARTMENT_ID, d.DEPARTMENT_NAME
        order by d.DEPARTMENT_ID DESC;
        """;
    }

    private void submitAnswer(String webhook, String token, String sql) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);

        SubmitQueryRequest body = new SubmitQueryRequest(sql);
        HttpEntity<SubmitQueryRequest> entity = new HttpEntity<>(body, headers);

        restTemplate.postForEntity(webhook, entity, String.class);

        System.out.println("SQL submitted successfully");
    }
}

