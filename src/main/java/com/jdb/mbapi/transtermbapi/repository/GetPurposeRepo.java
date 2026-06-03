package com.jdb.mbapi.transtermbapi.repository;


import com.jdb.mbapi.transtermbapi.model.v2.purpose.PurposeData;
import com.jdb.mbapi.transtermbapi.model.v2.purpose.PurposeInfo;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;


@Repository

public class GetPurposeRepo {
    @Autowired
    private EntityManager em;

    @Autowired
    private LoggingService loggingService;


    public PurposeData getPurpose(String requestId, String language) {
        PurposeData res = new PurposeData();
        try {
            StoredProcedureQuery q = em.createStoredProcedureQuery("PKG_TRANSFER_MOBILE.PRD_GET_PURPOSE");

            q.registerStoredProcedureParameter("IN_LANGUAGE", String.class, ParameterMode.IN);
            q.registerStoredProcedureParameter("OUT_STATUS", Integer.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("OUT_MESSAGE", String.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("OUT_PURPOSE", Class.class, ParameterMode.REF_CURSOR);

            q.setParameter("IN_LANGUAGE", language);

            q.execute();

            res.setStatus(Integer.parseInt(q.getOutputParameterValue("OUT_STATUS").toString()));
            res.setMessage(String.valueOf(q.getOutputParameterValue("OUT_MESSAGE").toString()));

            if (res.getStatus() > 0) {
                ResultSet rs = (ResultSet) q.getOutputParameterValue("OUT_PURPOSE");
                List<PurposeInfo> purposeInfoList = new ArrayList<>();
                while (rs.next()) {
                    PurposeInfo info = new PurposeInfo();
                    info.setIds(rs.getString(1)); // Or use column names: rs.getString("ID")
                    info.setDisplayName(rs.getString(2));
                    purposeInfoList.add(info);
                }
                res.setPurposeInfo(purposeInfoList);
                rs.close();
            }
            em.close();
            loggingService.logDebug(requestId, "GETPURPOSEProcedure", "Debug Get Purpose", "Response data :" + res, "");
        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(0);
            res.setMessage("SERVICE UNAVAILABLE");
            loggingService.logError(requestId, "GETPURPOSEProcedure", "SERVICE UNAVAILABLE", e.getMessage(),"");
        }
        return res;

    }
}
