package com.jdb.mbapi.transtermbapi.service.ISO;

import com.jdb.mbapi.transtermbapi.model.ISO.inquiry.Envelope;
import com.jdb.mbapi.transtermbapi.model.ISO.inquiry.FeeItemResponse;
import com.jdb.mbapi.transtermbapi.model.ISO.inquiry.FeeList;
import com.jdb.mbapi.transtermbapi.model.ISO.inquiry.SupplementaryData;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FeeListConverter {

    public Map<String, List<FeeItemResponse>> convert(SupplementaryData splmtryData) {

        if (splmtryData == null || splmtryData.getEnvlp() == null) {
            return Collections.emptyMap();
        }

        Envelope envlp = splmtryData.getEnvlp();
        String currency = envlp.getFeeCcy();

        List<FeeItemResponse> feeItems =
                Optional.ofNullable(envlp.getFeeList())
                        .map(FeeList::getFeeRange)
                        .orElse(Collections.emptyList())
                        .stream()
                        .map(r -> new FeeItemResponse(
                                r.getFrmAmt(),
                                r.getFeeAmt(),
                                r.getFeePercent()
                        ))
                        .sorted(Comparator.comparing(FeeItemResponse::getFrom))
                        .collect(Collectors.toList());

        Map<String, List<FeeItemResponse>> currencyMap = new HashMap<>();
        currencyMap.put(currency, feeItems);

        return currencyMap;
    }
}
