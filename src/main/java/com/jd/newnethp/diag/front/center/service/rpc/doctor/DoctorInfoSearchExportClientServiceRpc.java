package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.NethpPlatformDiagFeeDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeItemParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeQueryParam;
import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/4/15 11:09
 * @author zhangqi1011
 */
public interface DoctorInfoSearchExportClientServiceRpc {


    /**
     * 根据SKUID查询医生服务信息(skuId+租户)
     * @param clientParam
     * @return
     */
    DoctorServiceInfoClientDTO queryDoctorServiceBySkuId(DoctorServiceQueryClientParam clientParam);

    /**
     * 根据医生id查询医生信息
     *
     * @param param 入参
     * @return 医生信息列表
     */
    List<DoctorInfoClientDTO> queryDoctorInfoByIdList(DoctorBatchClientParam param);

    /**
     * 查询医生的分值接口  21： 医生的等级  后续扩展
     *
     * @param param 入参
     * @return 医生等级信息
     */
    List<DoctorScoreInfoClientDTO> queryDoctorScoreByDocIdList(DoctorSortScoreQueryClientParam param);

    /**
     * 查询平台费用明细
     * @param nethpPlatformDiagFeeQueryParam
     * @return
     */
    List<NethpPlatformDiagFeeDTO> queryPlatformDiagFeeInfo(NethpPlatformDiagFeeQueryParam nethpPlatformDiagFeeQueryParam);

    /**
     * 查询医生服务费明细
     * @param doctorServiceFeeParam
     * @return
     */
    List<NethpPlatformDiagFeeDTO> queryDoctorDiagFeeInfo(DoctorServiceFeeParam doctorServiceFeeParam);

}
