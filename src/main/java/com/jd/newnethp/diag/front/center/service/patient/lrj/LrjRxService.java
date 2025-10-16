package com.jd.newnethp.diag.front.center.service.patient.lrj;

import com.jd.medicine.b2c.base.export.domain.Result;

/**
 * 老人机处方的服务
 *
 * @author liudehui1
 * @date 2019-11-20 17:11
 */
public interface LrjRxService {
    /**
     * 根据问诊单id查询处方信息
     *
     * @param childrenPin 子女pin
     * @param parentPhone 父母手机号
     * @param diagId      问诊id
     * @return 处方信息
     */
    Result queryRxDetailByDiagId(String childrenPin, String parentPhone, Long diagId);

    /**
     * 根据处方id查询处方信息
     *
     * @param childrenPin 子女pin
     * @param parentPhone 父母手机号
     * @param rxId        处方id
     * @return 处方信息
     */
    Result queryRxDetailByRxId(String childrenPin, String parentPhone, Long rxId);

}
