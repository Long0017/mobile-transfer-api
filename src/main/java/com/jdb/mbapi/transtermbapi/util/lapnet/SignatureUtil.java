package com.jdb.mbapi.transtermbapi.util.lapnet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.xml.bind.DatatypeConverter;
import java.io.IOException;
import java.io.StringReader;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class SignatureUtil {


    @Value("${certificate.param.jdbprivate}")
    String jdbprivate; // "jdbprivate.key";

    @Value("${certificate.param.jdbprivateName}")
    String jdbprivateName; // "lmps-core.key";



    @Autowired
    ObjectMapper jsonMapper;


    public String signedhash(String jsonReq) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException,
            InvalidKeySpecException, IOException {
        Signature signer = Signature.getInstance("SHA256withRSA");
       // File file = new ClassPathResource(jdbprivate).getFile();
        
       // PrivateKey privateKey = Cryptography.loadPrivateKeyFromFile(file.toPath().toString());
        
        PrivateKey privateKey = Cryptography.loadPrivateKeyFromFile(jdbprivate+jdbprivateName);
        
//        PrivateKey privateKey = Cryptography.loadPrivateKeyFromFile(ResourceUtils.getFile("classpath:jdbprivate.key").toPath().toString());
      
        
        signer.initSign(privateKey);
        signer.update(jsonReq.getBytes());
        String result = DatatypeConverter.printHexBinary(signer.sign());

        return result;
    }

    public <T> T checkMapping(String body, Class<T> valueType) {
        try {
            return jsonMapper.readValue(body, valueType);
        } catch (RuntimeException | JsonProcessingException e) {
            System.err.println(e.getLocalizedMessage());
            return null;
        }
    }

    public String GenerateReference(){
        return UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }

    public String ISODateFormate(){
//        DateTimeFormatter isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
//        return isoFormatter.format(Instant.now());


//        Instant instant = ZonedDateTime
//                .now(ZoneId.of("Asia/Bangkok"))
//                .toInstant();
//
//       return instant.toString();
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Asia/Bangkok"));
       return now.toString();




    }
    public  <T> T unmarshal(String xmlContent, Class<T> clazz) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(clazz);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        try (StringReader reader = new StringReader(xmlContent)) {
            return clazz.cast(unmarshaller.unmarshal(reader));
        }
    }


}
