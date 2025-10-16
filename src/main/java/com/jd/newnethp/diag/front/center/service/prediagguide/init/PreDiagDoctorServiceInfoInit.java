package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Component
public class PreDiagDoctorServiceInfoInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    private final List<String> focusServiceList = Lists.newArrayList("1-0-basic", "1-0-sessionRound", "1-0-examineMinutely");

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PRE_DIAG_DIGITAL_DOCTOR_SERVICE;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        logger.info("PreDiagDoctorServiceInfoInit.getPreDiagExecuteInitData, preDiagGuideBaseParam = {}", JSON.toJSONString(preDiagGuideBaseParam));
        Object doctorIdObj = preDiagGuideBaseParam.findParamVal("doctorId", Object.class);
        if(Objects.isNull(doctorIdObj)){
            return null;
        }
        Long doctorId = Long.valueOf(doctorIdObj.toString());
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();

        DoctorDetailClientParam param = new DoctorDetailClientParam();
        param.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        param.setDoctorId(doctorId);
        param.setOnSellStatus(true);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(param);
        if (doctorInfoDetailClientDTO == null) {
            return null;
        }
        DoctorServiceQueryClientParam queryClientParam = new DoctorServiceQueryClientParam();
        queryClientParam.setDocId(doctorId);
        queryClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        List<DoctorServiceInfoClientDTO> services = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
        if (CollectionUtil.isEmpty(services)) {
            //无服务，不能提单
            context.put(PreDiagGuideConstant.CANNOT_SUBMIT_REPEAT_ORDER, true);
        } else {
            List<DoctorServiceInfoClientDTO> focusServices = services.stream()
                    .filter(x -> Objects.equals(x.getOnSellStatus(), 8))
                    .filter(this::filterService)
                    .collect(Collectors.toList());
            //不含图文服务，不能提单
            if (CollectionUtil.isEmpty(focusServices)) {
                context.put(PreDiagGuideConstant.CANNOT_SUBMIT_REPEAT_ORDER, true);
                //隐藏猜你想问
                context.put(PreDiagGuideConstant.HIDE_GUESS_QUESTION, true);
            }
        }
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, doctorInfoDetailClientDTO);
        ProfessionInfoClientDTO professionInfoClient = new ProfessionInfoClientDTO();
        professionInfoClient.setProfessionType(1);
        professionInfoClient.setProfessionName("医生");
        List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetailClientDTO.getProfessionInfoList();
        if(CollectionUtil.isNotEmpty(professionInfoList)){
            professionInfoClient = professionInfoList.get(0);
        }
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, professionInfoClient);
        return context;
    }

    /**
     * 过滤指定的服务
     *
     * @param service
     * @return
     */
    private boolean filterService(DoctorServiceInfoClientDTO service) {
        String serviceName = service.getServiceTypeId() +"-"+ service.getBusinessTypeId() +"-"+ service.getSceneCode();
        return focusServiceList.contains(serviceName);
    }
}