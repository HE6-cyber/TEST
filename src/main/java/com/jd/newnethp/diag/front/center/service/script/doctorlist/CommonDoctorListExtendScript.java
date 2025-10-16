package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 通用医生列表扩展脚本
 * @author pengdeman
 */
public class CommonDoctorListExtendScript extends SingletonScript {

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object run(Binding binding) {
        try {
            DoctorListResultDTO doctorListResultDTO = new DoctorListResultDTO();
            if (Objects.nonNull(binding.getVariable("doctorListResult"))) {
                doctorListResultDTO = (DoctorListResultDTO) binding.getVariable("doctorListResult");
            }
            // 列表新增线下执业科室
            for (DoctorListItemDTO doctorListItemDTO : doctorListResultDTO.getDoctorList()) {
                if (Objects.nonNull(doctorListItemDTO.getDoctorId()) && Objects.equals(4421124840847L, doctorListItemDTO.getDoctorId())) {
                    logger.info("CommonDoctorListExtendScript->进入线下执业科室逻辑！");
                    DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                    doctorDetailClientParam.setDoctorId(doctorListItemDTO.getDoctorId());
                    doctorDetailClientParam.setStatus(1);
                    doctorDetailClientParam.setTenantId("JD8888");
                    DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
                    if (Objects.nonNull(doctorInfoDetailClientDTO) && Objects.nonNull(doctorInfoDetailClientDTO.getOfflineDepartName())) {
                        if (Objects.nonNull(doctorListItemDTO.getDoctorInfo()) && Objects.nonNull(doctorListItemDTO.getDoctorInfo().getSecondDepartName())) {
                            doctorListItemDTO.getDoctorInfo().setSecondDepartName(doctorInfoDetailClientDTO.getOfflineDepartName());
                        }
                        if (Objects.nonNull(doctorListItemDTO.getHospitalInfo()) && Objects.nonNull(doctorListItemDTO.getHospitalInfo().getSecondDepartName())) {
                            doctorListItemDTO.getHospitalInfo().setSecondDepartName(doctorInfoDetailClientDTO.getOfflineDepartName());
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("CommonDoctorListExtendScript->处理医生线下执业科室信息异常！ error=", e);
        }
        return null;
    }
}
