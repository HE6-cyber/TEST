package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jdh.nethp.doctor.diag.client.mq.dto.PdDiagNumberInfo;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdDiagRelationDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdRelationDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.param.PdDiagRelationEsParam;

import java.util.List;

/**
 * 医生患者接口
 *
 * @author ext.menghan
 * @date 2022-08-17 14:24
 */
public interface DoctorPatientInfoExportRpc {
    /**
     * 根据患者pin模糊查询患者信息
     *
     * @param param
     * @return
     */
    Pagination<PdDiagRelationDTO> queryPdDiagRelationDtoList(PdDiagRelationEsParam param);

    /**
     * 根据医生pin列表查医生问诊患者数(报道患者数量)
     *
     * @param doctorPins
     * @return
     */
    List<PdDiagNumberInfo> queryPdDiagRelationInfoToGroup(List<String> doctorPins);

    /**
     * 查询全部报道成功后的接口
     *
     * @param doctorPin
     * @return
     */
    List<PdRelationDTO> queryPaginationPdRelationDtoAllList(String doctorPin);

}
