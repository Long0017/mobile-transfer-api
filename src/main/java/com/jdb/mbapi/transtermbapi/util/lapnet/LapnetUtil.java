package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jdb.mbapi.transtermbapi.service.LoggingService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class LapnetUtil {

    @Value("${lapnet.params.url}")
    private String apiUrl;
    @Value("${lapnet.params.inquiry_service}")
    private String inquiry;
    @Value("${lapnet.params.transfer_service}")
    private String transfer;
    @Value("${lapnet.params.get_transfer_service}")
    private String getTransaction;

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    private SignatureUtil signUtil;

    @Autowired
    private LoggingService loggingService;

    // TODO: Inquiry Function of LMPS (Lapnet)
    @SuppressWarnings({"unchecked", "rawtypes"})
    public ResponseEntity<OutgoingEnquiryResponse> inquiry(String body) throws InvalidKeyException,
            NoSuchAlgorithmException, SignatureException, InvalidKeySpecException, IOException {
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.set("X-SOURCE-REQUEST-SIGNATURE", this.signUtil.signedhash(body));
        requestHeaders.setContentType(MediaType.APPLICATION_JSON);
        requestHeaders.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<?> requestEntity = new HttpEntity(body, requestHeaders);
        String url = this.apiUrl + this.inquiry;
        try {

            //  log.info("inquiry Request: {}",body);

            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());

            ResponseEntity<OutgoingEnquiryResponse> response = restTemplate.postForEntity(url, requestEntity, OutgoingEnquiryResponse.class);

            log.info("inquiry Response: {}",objectMapper.writeValueAsString(response.getBody()));

            return response;
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getRawStatusCode()).headers(e.getResponseHeaders()).body(this.objectMapper.readValue(e.getResponseBodyAsString(), OutgoingEnquiryResponse.class));
        }
    }

    // TODO: Transfer Function of LMPS (Lapnet)
    public ResponseEntity<String> transfer(String body, String requestId)
            throws InvalidKeyException, NoSuchAlgorithmException, SignatureException, InvalidKeySpecException, IOException {
        //try {

        try {
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.set("X-SOURCE-REQUEST-SIGNATURE", this.signUtil.signedhash(body));
            requestHeaders.setContentType(MediaType.APPLICATION_JSON);
            requestHeaders.setAccept(Arrays.asList(new MediaType[]{MediaType.APPLICATION_JSON}));

            HttpEntity<String> requestEntity = new HttpEntity<String>(body, requestHeaders);
            String url = this.apiUrl + this.transfer;


            // restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
            restTemplate.getMessageConverters().add(new StringHttpMessageConverter());

            loggingService.logDebug(requestId, "lmpsTransfer", "Create Lapnet Transaction", "Request", requestEntity.getBody());

            // log.info("lmpsTransferReq: {}",requestEntity.getBody());

            ResponseEntity<String> response = this.restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);

            // log.info("lmpsTransferRes: {}",response.getBody());

            loggingService.logDebug(requestId, "lmpsTransfer", "Create Lapnet Transaction", "Response", response.getBody());

            return response;
        } catch (HttpClientErrorException e) {
            e.printStackTrace();
            loggingService.logError(requestId, "lmpsTransfer", "Create Lapnet Transaction", "Response: " + e.getMessage(), e.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(e.getResponseHeaders()).body(e.getResponseBodyAsString());
        } catch (RestClientResponseException e) {
            e.printStackTrace();
            loggingService.logError(requestId, "lmpsTransfer", "Create Lapnet Transaction", "Response: " + e.getMessage(), e.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(e.getResponseHeaders()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            e.printStackTrace();
            loggingService.logError(requestId, "lmpsTransfer", "Create Lapnet Transaction Error: GATEWAY_TIMEOUT", "Response : " + e.getMessage(), e.getMessage());
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body("GATEWAY_TIMEOUT");
        }


    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public ResponseEntity<?> getTransaction(String body, String requestId)
            throws InvalidKeyException, NoSuchAlgorithmException, SignatureException, InvalidKeySpecException, IOException {
        try {
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.set("X-SOURCE-REQUEST-SIGNATURE", this.signUtil.signedhash(body));
            requestHeaders.setContentType(MediaType.APPLICATION_JSON);
            requestHeaders.setAccept(Arrays.asList(new MediaType[]{MediaType.APPLICATION_JSON}));

            HttpEntity<?> requestEntity = new HttpEntity(body, requestHeaders);
            String url = this.apiUrl + this.getTransaction;

            // this.restTemplate = new RestTemplate();
            this.restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());


            ResponseEntity<?> response = this.restTemplate.postForEntity(url, requestEntity, String.class);


            return response;
        } catch (HttpClientErrorException e) {
            e.printStackTrace();
            loggingService.logError(requestId, "getTransaction", "lmps Transaction Error", "Response", e.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(e.getResponseHeaders()).body(e.getResponseBodyAsString());
        } catch (RestClientResponseException e) {
            e.printStackTrace();
            loggingService.logError(requestId, "getTransaction", "lmps Transaction Error", "Response", e.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(e.getResponseHeaders()).body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            e.printStackTrace();
            loggingService.logError(requestId, "getTransaction", "lmps Transaction Error: GATEWAY_TIMEOUT", "Response", e.getMessage());
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body("GATEWAY_TIMEOUT");
        }

    }


}
