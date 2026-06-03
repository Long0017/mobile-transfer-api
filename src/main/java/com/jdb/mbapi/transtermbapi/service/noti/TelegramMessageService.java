package com.jdb.mbapi.transtermbapi.service.noti;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


@Service
public class TelegramMessageService {
    @Value("${spring.profiles.active}")
    String profiles;

    @Autowired
    LoggingService loggingService;

    @Value("${telegram.chat_id}")
    private String chat_id;

    @Value("${telegram.token}")
    private String token;


    @Autowired
    ObjectMapper objectMapper;

    @Async
    public void SendTelegramMessage(String requestId,String exRef,String sbankCode,String destBankCode, Object txnReq, Object transferResponse) {
       // HttpResponse<String> response = null;
        try {

            String message = "TRANSACTION: " + new SimpleDateFormat("YYYY-MM-dd HH:mm:ss").format(new Date()) + ", (" + profiles + ")\n"
                    + "service: TRANSFER("+sbankCode+"->" + destBankCode + "),\n"
                    + "requestId: " + requestId + ",\n"
                    + "exReferenceNo: " + exRef + ",\n"
                    + "Request: " + objectMapper.writeValueAsString(txnReq) + ",\n\n"
                    + "Response: " + objectMapper.writeValueAsString(transferResponse);



            Map<String, String> data = new HashMap<>();
            data.put("chat_id", chat_id);
            data.put("text", message);
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10)) // Set connection timeout
                    .build();

            HttpRequest request = HttpRequest
                    .newBuilder()
                    .uri(URI.create("https://api.telegram.org/bot" + token + "/sendMessage"))
                    .header("accept", "application/json")
                    .header("User-Agent", "Telegram Bot SDK - (https://github.com/irazasyed/telegram-bot-sdk)")
                    .header("content-type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .method("POST", HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(data)))
                    .build();
            loggingService.logDebug(requestId, "Noti", "Request", "Send message to telegram", message);
            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            e.printStackTrace();
            loggingService.logDebug(requestId, "Noti", "Response", e.getMessage(), "");
        }
    }





}
