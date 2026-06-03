package com.jdb.mbapi.transtermbapi.repository.v1;


import com.jdb.mbapi.transtermbapi.model.destInfo.v1.DestInfoV1;
import com.jdb.mbapi.transtermbapi.service.LoggingService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;


@Repository

public class CheckDestRepositoryV1 {


    @Autowired
    private EntityManager em;


    @Autowired
    private LoggingService loggingService;

    public DestInfoV1 getDestAcc(String requestId, String sourceCcy, String destAccNo, String destCcy,String languages,String pm_prd_code) {
        DestInfoV1 res = new DestInfoV1();
        try {
            StoredProcedureQuery q = em.createStoredProcedureQuery("PRD_CHECK_DESTACC_V1");

            q.registerStoredProcedureParameter("s_ccy", String.class, ParameterMode.IN);
            q.registerStoredProcedureParameter("dest_acc_no", String.class, ParameterMode.IN);
            q.registerStoredProcedureParameter("dest_ccy", String.class, ParameterMode.IN);
            q.registerStoredProcedureParameter("languages", String.class, ParameterMode.IN);
            q.registerStoredProcedureParameter("pm_prd_code", String.class, ParameterMode.IN);
            
            
            q.registerStoredProcedureParameter("out_status", Integer.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("out_mge", String.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("out_cust_no", String.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("out_acc_no", String.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("out_acc_name", String.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("out_acc_type", String.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("out_acc_ccy", String.class, ParameterMode.OUT);

            
            q.registerStoredProcedureParameter("out_bank_code", String.class, ParameterMode.OUT);
            q.registerStoredProcedureParameter("out_bank_name", String.class, ParameterMode.OUT);

            q.setParameter("s_ccy", sourceCcy);
            q.setParameter("dest_acc_no", destAccNo);
            q.setParameter("dest_ccy", destCcy);
            q.setParameter("languages", languages);
            q.setParameter("pm_prd_code", pm_prd_code);
            
            q.execute();


          //  System.out.println(String.valueOf(q.getOutputParameterValue("out_acc_name").toString()));

            res.setStatus(Integer.valueOf(q.getOutputParameterValue("out_status").toString()));
            res.setMessage(String.valueOf(q.getOutputParameterValue("out_mge").toString()));
            res.setAccountNo(String.valueOf(q.getOutputParameterValue("out_acc_no").toString()));
            res.setCustNo(String.valueOf(q.getOutputParameterValue("out_cust_no").toString()));
            res.setAccountName(String.valueOf(q.getOutputParameterValue("out_acc_name").toString()));
            res.setAccountType(String.valueOf(q.getOutputParameterValue("out_acc_type").toString()));
            res.setCurrency(String.valueOf(q.getOutputParameterValue("out_acc_ccy").toString()));

            
            res.setBankCode(String.valueOf(q.getOutputParameterValue("out_bank_code").toString()));
            res.setBankName(String.valueOf(q.getOutputParameterValue("out_bank_name").toString()));

           // System.out.println(res);
            
            loggingService.logDebug(requestId, "destAccount", "Debug create transaction", "Response data :" + res, "");
            em.close();
        } catch (Exception e) {
            e.printStackTrace();
           // res.setStatus(0);
           // res.setMessage("SERVICE UNAVAILABLE");
            loggingService.logError(requestId, "destAccount", "SERVICE UNAVAILABLE", e.getMessage(),"");
        }
        return res;

    }
}
