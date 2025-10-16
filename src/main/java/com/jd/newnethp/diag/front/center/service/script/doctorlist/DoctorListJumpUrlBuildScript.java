package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 博瑞医生列表跳转url构建脚本
 * @author pengdeman
 */
public class DoctorListJumpUrlBuildScript extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        if (Objects.isNull(binding.getVariable("doctorItemList"))) {
            logger.error("DoctorListJumpUrlBuildScript->doctorItemList！");
            return null;
        }
        List<DoctorListItemDTO> doctorItemList = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
        if (Objects.isNull(binding.getVariable("doctorListSearchSuppor"))) {
            logger.error("DoctorListJumpUrlBuildScript->入参doctorListSearchSuppor为空！");
            return null;
        }
        DoctorListSearchSupportDTO doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
        if (Objects.isNull(doctorListSearchSuppor.getPin()) || Objects.isNull(doctorListSearchSuppor.getParamContextObject("beneficialId"))) {
            logger.error("DoctorListJumpUrlBuildScript->入参pin或者beneficialId为空！pin={}, beneficialId={}", doctorListSearchSuppor.getPin(), doctorListSearchSuppor.getParamContextObject("beneficialId"));
            return null;
        }
        String pin = doctorListSearchSuppor.getPin();
        Long beneficialId = Long.parseLong(doctorListSearchSuppor.getParamContextObject("beneficialId").toString());
        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(pin, beneficialId);
        if(Objects.isNull(userBeneficialDTO) || Objects.isNull(userBeneficialDTO.getBeneficialProvider())){
            logger.error("DoctorListJumpUrlBuildScript->入参beneficialId权益信息为空！pin={}, beneficialId={}", pin, beneficialId);
            return null;
        }
        Integer beneficialProvider = userBeneficialDTO.getBeneficialProvider();
        if (!Objects.equals(217, beneficialProvider)) {
            logger.error("DoctorListJumpUrlBuildScript->beneficialProvider不是博瑞的值217！pin={}, beneficialId={}，beneficialProvider={}", pin, beneficialId, beneficialProvider);
            return null;
        }
        String doctorListJumpUrl = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, "borui_doctor_list_jump_url_config", "");
        for (DoctorListItemDTO doctorListItem : doctorItemList) {
            String jumpUrl = doctorListJumpUrl.replace("#doctorId", String.valueOf(doctorListItem.getDoctorId())).replace("#beneficialId", String.valueOf(beneficialId));
            doctorListItem.setJumpUrl(jumpUrl);
        }
        return null;
    }
}
