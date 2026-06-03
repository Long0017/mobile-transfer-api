package com.jdb.mbapi.transtermbapi.repository.v1;


import com.jdb.mbapi.transtermbapi.model.req_res.v1.GetDestNameResV1;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;



@Repository
public class GetDestNameRepoV1 {

	@Autowired
	private EntityManager em;


	public GetDestNameResV1 GetDestName(String funtionCode, String company_id, String prod_ids, String languages,String refNo) {

		GetDestNameResV1 res = new GetDestNameResV1();

		try {
			StoredProcedureQuery q = em.createStoredProcedureQuery("prd_get_dest_name");

			q.registerStoredProcedureParameter("funtionCode", String.class, ParameterMode.IN);
			q.registerStoredProcedureParameter("company_ids", String.class, ParameterMode.IN);
			q.registerStoredProcedureParameter("prod_ids", String.class, ParameterMode.IN);
			q.registerStoredProcedureParameter("languages", String.class, ParameterMode.IN);
			q.registerStoredProcedureParameter("refNo", String.class, ParameterMode.IN);
			
			q.registerStoredProcedureParameter("out_dest_name", String.class, ParameterMode.OUT);
			q.registerStoredProcedureParameter("out_message", String.class, ParameterMode.OUT);
			q.registerStoredProcedureParameter("out_status", Integer.class, ParameterMode.OUT);

			q.setParameter("funtionCode", funtionCode);
			q.setParameter("company_ids", company_id);
			q.setParameter("prod_ids", prod_ids);
			q.setParameter("languages", languages);
			q.setParameter("refNo", refNo);
			
			res.setDestName((String.valueOf(q.getOutputParameterValue("out_dest_name").toString())));
			res.setMessage(String.valueOf(q.getOutputParameterValue("out_message").toString()));
			res.setStatus(Integer.valueOf(q.getOutputParameterValue("out_status").toString()));
			
			

			//System.out.println(res);
			
			q.execute();
			
			em.close();
			
		} catch (Exception e) {
			//e.printStackTrace();
		}

		return res;

	}

}
