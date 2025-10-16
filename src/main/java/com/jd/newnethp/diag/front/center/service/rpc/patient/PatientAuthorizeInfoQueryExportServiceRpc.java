package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.pop.patient.client.domain.authorize.PatientAuthorizeInfoClientDTO;

/**
 * 查询医患是否授权
 *
 * @author zhaobaolin1
 * @date 2022-07-05 11:30 上午
 **/
public interface PatientAuthorizeInfoQueryExportServiceRpc {

    /**
     * 查询授权关系
     * @param param
     * @return
     */
    Boolean queryAuthorizeRelation(PatientAuthorizeInfoClientDTO param);

    /**
     * 添加医患授权关系
     * @param param 授权入参
     * @return
     */
    Boolean addAuthorizeRelationInfo(PatientAuthorizeInfoClientDTO param);
}
