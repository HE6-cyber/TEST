package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

@Component
public class PreDiagDigitalDoingPrivateInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private MemberInfoExportRpc memberInfoExportRpc;
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PRE_DIAG_DIGITAL_DOING_PRIVATE;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        logger.info("PreDiagDigitalDoingPrivateInit.getPreDiagExecuteInitData, preDiagGuideBaseParam = {}", JSON.toJSONString(preDiagGuideBaseParam));
        Long doctorId = preDiagGuideBaseParam.findParamVal("doctorId", Long.class);
        if(Objects.isNull(doctorId)){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();

        String userPin = preDiagGuideBaseParam.getUserPin();
        if(Objects.isNull(userPin)){
            return null;
        }
        //查询进行中的新私人医生
        queryNewPrivateDoctor(doctorId, userPin, context);
        return context;
    }

    /**
     * 新私人医生
     * @param doctorId
     * @param userPin
     * @param context
     */
    private void queryNewPrivateDoctor(Long doctorId, String userPin, ConcurrentMap<String, Object> context) {
        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setQueryType(3);
        memberInfoQueryDTO.setPatientPin(userPin);
        memberInfoQueryDTO.setDoctorId(doctorId);
        memberInfoQueryDTO.setMemberTypeList(Lists.newArrayList(2,4));
        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        if (CollectionUtil.isNotEmpty(memberInfoDTOS)) {
            context.put(PreDiagGuideConstant.HAS_DOING_SERVICE, true);
        }
    }
}