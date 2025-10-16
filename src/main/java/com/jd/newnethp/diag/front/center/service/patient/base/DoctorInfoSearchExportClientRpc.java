package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorPracticeAchievementClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/12 14:06
 */
public interface DoctorInfoSearchExportClientRpc {

    /**
     * 根据pin和租户ID查询医生基本信息
     * @param clientParam
     * @return
     */
    DoctorBaseInfoClientDTO queryDoctorBaseInfo(DoctorDetailClientParam clientParam);


    DoctorInfoDetailClientDTO queryDoctorInfoByDocId(DoctorDetailClientParam param);

    /**
     * 虚拟医生服务查询
     * @param fictitiousType
     * @param tenantId
     * @return
     */
    DoctorInfoDetailClientDTO queryFictitiousDoctor(Integer fictitiousType, String tenantId);

    /**
     * 查询医生接诊数量
     * @param doctorDetailClientParam
     * @return
     */
    List<DoctorPracticeAchievementClientDTO> queryDoctorPracticeAchievement(DoctorDetailClientParam doctorDetailClientParam);
}
