package com.jd.newnethp.diag.front.center.service.patient.base.rpc.builder;

import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;

/**
 * 科室rpc转化类
 *
 * @author liujiangshan1
 * @date 2022-05-28 16:29
 */
public class DepartAssembler {
    /**
     * 构造通用查询参数
     * @param tentId
     * @return
     */
    public static TenantLineDepartQuery  builderCommQuery(String tentId){
        TenantLineDepartQuery departQuery=new TenantLineDepartQuery();
        departQuery.setTenantCode(PatientHallAssembler.TEND_ID);
        return departQuery;
    }
}
