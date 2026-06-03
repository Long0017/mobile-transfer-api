package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.jdb.mbapi.transtermbapi.service.LoggingService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LapnetUtilISO {

    @Value("${lapnet.params.url}")
    String apiUrl;

    @Value("${lapnet.params.inquiry_service}")
    String inquiryPath;

    @Value("${lapnet.params.transfer_service}")
    String transferPath;

    @Value("${lapnet.params.get_transfer_service}")
    String getTransactionPath;

    private final RestTemplate restTemplate;
    private final SignatureUtil signUtil;
    private final LoggingService loggingService;

    private static final Logger log = LoggerFactory.getLogger(LapnetUtilISO.class);

    public ResponseEntity<String> inquiry(String body, String requestId) throws GeneralSecurityException, IOException {
        return executeStringRequest(apiUrl + inquiryPath+"?format=iso20022", body, requestId, "lmpsInquiry");
    }

    public ResponseEntity<String> transfer(String body, String requestId) throws GeneralSecurityException, IOException {
        return executeStringRequest(apiUrl + transferPath+"?format=iso20022", body, requestId, "lmpsTransfer");
    }

    public ResponseEntity<String> getTransaction(String body, String requestId)
            throws GeneralSecurityException, IOException {
        return executeStringRequest(apiUrl + getTransactionPath+"?format=iso20022", body, requestId, "lmpsGetTransaction");
    }

    private ResponseEntity<String> executeStringRequest(String url, String body, String requestId, String operation) throws GeneralSecurityException, IOException {
        try {
            HttpEntity<String> requestEntity = new HttpEntity<>(body, createHeaders(body));

            loggingService.logDebug(requestId, operation, operation, "Request", requestEntity);

            log.info("{} request: {}", operation, requestEntity);

            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            log.info("{} response: {}", operation, response);

            loggingService.logDebug(requestId, operation, operation, "Response", response);

            return response;
        } catch (RestClientResponseException e) {
            e.printStackTrace();
            logError(requestId, operation, e);
            return ResponseEntity.status(e.getStatusCode()).headers(e.getResponseHeaders()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            e.printStackTrace();
            logGatewayTimeout(requestId, operation, e);
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body("GATEWAY_TIMEOUT");
        }
    }

    private HttpHeaders createHeaders(String body) throws GeneralSecurityException, IOException {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-SOURCE-REQUEST-SIGNATURE", signUtil.signedhash(body));
        headers.setContentType(MediaType.APPLICATION_XML);
        headers.setContentType(MediaType.parseMediaType("application/xml; charset=UTF-8"));
        headers.setAccept(List.of(MediaType.APPLICATION_XML));
        // headers.setAcceptCharset(List.of(StandardCharsets.UTF_8));
        headers.set("Accept-Charset", "UTF-8");
        return headers;
    }

    private void logError(String requestId, String operation, RestClientResponseException e) {
        loggingService.logError(requestId, operation, operation,
                "Response: " + e.getMessage(), e.getResponseBodyAsString());
    }

    private void logGatewayTimeout(String requestId, String operation, ResourceAccessException e) {
        loggingService.logError(requestId, operation, operation,
                "Response : " + e.getMessage(), e.getMessage());
    }
}
