package webhookapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.net.*;
import java.io.*;

@SpringBootApplication
public class WebhookappApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhookappApplication.class, args);
    }

    @Bean
    public CommandLineRunner run() {
        return args -> {

            System.out.println("App started...");

            try {
               
                String apiUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

                String jsonInput = "{ \"name\": \"John Doe\", \"regNo\": \"REG12347\", \"email\": \"john@example.com\" }";

                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                os.write(jsonInput.getBytes());
                os.flush();
                os.close();

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null) {
                    response.append(line);
                }

                br.close();

                String responseBody = response.toString();
                System.out.println("Response Body: " + responseBody);

                
                String webhook = responseBody.split("\"webhook\":\"")[1].split("\"")[0];
                String token = responseBody.split("\"accessToken\":\"")[1].split("\"")[0];

                System.out.println("Webhook: " + webhook);
                System.out.println("Token: " + token);

               
                String finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) != 1 AND p.AMOUNT = (SELECT MAX(AMOUNT) FROM PAYMENTS WHERE DAY(PAYMENT_TIME) != 1);";

               
                URL url2 = new URL(webhook);
                HttpURLConnection conn2 = (HttpURLConnection) url2.openConnection();

                conn2.setRequestMethod("POST");
                conn2.setRequestProperty("Content-Type", "application/json");
                conn2.setRequestProperty("Authorization", token); 
                conn2.setDoOutput(true);

                String body = "{ \"finalQuery\": \"" + finalQuery + "\" }";

                OutputStream os2 = conn2.getOutputStream();
                os2.write(body.getBytes());
                os2.flush();
                os2.close();

                BufferedReader br2;

                if (conn2.getResponseCode() >= 200 && conn2.getResponseCode() < 300) {
                    br2 = new BufferedReader(new InputStreamReader(conn2.getInputStream()));
                } else {
                    br2 = new BufferedReader(new InputStreamReader(conn2.getErrorStream()));
                }

                StringBuilder response2 = new StringBuilder();
                String line2;

                while ((line2 = br2.readLine()) != null) {
                    response2.append(line2);
                }

                br2.close();

                System.out.println("Final Response: " + response2.toString());

            } catch (Exception e) {
                e.printStackTrace();
            }

        };
    }
}