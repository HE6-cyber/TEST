package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.pop.nethp.base.export.dto.DoctorDetailInfoDTO;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;

/**
 * 用于问诊单的获取医生信息
 *
 * @author pengdeman
 */
public interface DoctorInfoForDiagExportServiceRpc {
    /**
     * 根据医生pin获取医生信息
     *
     * @param doctorPin
     * @return
     */
    DoctorDetailInfoDTO getDoctorDetailInfoForPin(String doctorPin);

    /**
     * 根据skuId获取医生信息
     *
     * @param productId skuId
     * @return 医生信息
     */
    DoctorDiagDTO getDoctorDetailBySkuId(Long productId);

    /**
     * 根据医生id和ServiceType、businessType获取私人医生信息
     * @param docId
     * @param serviceType
     * @param businessType
     * @return
     */
    DoctorDiagDTO queryDoctorInfoByDocIdAndType(Long docId, Integer serviceType, Integer businessType);
}
