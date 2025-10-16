package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.trade.PatientExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.AllowReplyDoctor;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import org.assertj.core.util.Arrays;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Component
public class PreDiagDigitalDoingDiagInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private PatientExportRpc patientExportRpc;

    private final Integer[] businessSceneList = {
            114,115,476,67,318,497,65,127,128,14,294,812,813,   //图文
            37,675,68,319,498,69,320,499,680,           //电话视频
            71,                                         //门诊加号
            70,496                                      //新老私人医生
    };

    /**
     * 不能重复下单的场景
     * 新老私人医生待支付/待接诊状态也不能下多单
     */
    private final List<Integer> cannotSubmitMultiOrder = Lists.newArrayList(114,115,476, 37, 675, 67, 318, 497, 65, 127, 68, 319, 498, 69, 320, 499, 680, 128, 14, 294, 70, 496,812,813);

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PRE_DIAG_DIGITAL_DOING_DIAG;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        logger.info("PreDiagDigitalDoctorInit.getPreDiagExecuteInitData, preDiagGuideBaseParam = {}", JSON.toJSONString(preDiagGuideBaseParam));
        Long doctorId = preDiagGuideBaseParam.findParamVal("doctorId", Long.class);
        if(Objects.isNull(doctorId)){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();

        String userPin = preDiagGuideBaseParam.getUserPin();
        if(Objects.isNull(userPin)){
            return null;
        }
        //查询进行中的问诊
        queryDiagInfoList(doctorId, userPin, context);
        return context;
    }


    /**
     * 进行中的问诊
     * @param doctorId
     * @param userPin
     * @param context
     */
    private void queryDiagInfoList(Long doctorId, String userPin, ConcurrentMap<String, Object> context) {
        QueryPatientDiagParam queryPatientDiagParam = new QueryPatientDiagParam();
        queryPatientDiagParam.setUserPin(userPin);
        queryPatientDiagParam.setType(4);
        Map map = new HashMap();
        List<Integer> diagStatusList = Lists.newArrayList(1,2,3);
        map.put("diagStatusList", diagStatusList);
        map.put("businessSceneList", Arrays.asList(businessSceneList));
        //map.put("tenantType","JD8888");
        queryPatientDiagParam.setExtraParams(map);
        List<Map<String, Object>> list = patientExportRpc.queryDiagInfoList(queryPatientDiagParam);
        List<Map<String, Object>> patientDoctorServices = list.stream().filter(item -> {
                if (item.get("receptionDoctorId") != null) {
                    if (Objects.equals(doctorId, item.get("receptionDoctorId"))) {
                        return true;
                    }
                } else if (item.get("doctorId") != null && Objects.equals(doctorId, item.get("doctorId"))) {
                    return true;
                }
                Object diagType = item.get("diagType");
                if (item.get("innerBusinessData") != null) {
                    InnerBusinessData innerBusinessData = JsonUtil.parseObject(item.get("innerBusinessData").toString(), InnerBusinessData.class);
                    // 只有追加医生订单的情况下，待接诊的情况下才算追加医生是进行中的
                    if(Objects.equals(10037,diagType)
                            && Objects.equals(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus(),item.get("diagnoseStatus"))){
                        List<AllowReplyDoctor> allowReplyDoctorList = innerBusinessData.getAllowReplyDoctorList();
                        if(CollectionUtil.isNotEmpty(allowReplyDoctorList)){
                            for(AllowReplyDoctor allowReplyDoctor : allowReplyDoctorList){
                                if(Objects.equals(allowReplyDoctor.getDoctorId(),doctorId)){
                                    return true;
                                }
                            }
                        }
                    }
                }
                return false;
            }).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(patientDoctorServices)) {
            context.put(PreDiagGuideConstant.HAS_DOING_SERVICE, true);
            List<Map<String, Object>> cannotSubmitDiags = patientDoctorServices.stream()
                    .filter(item -> {
                        if (item.get("innerBusinessData") != null) {
                            InnerBusinessData innerBusinessData = JsonUtil.parseObject(item.get("innerBusinessData").toString(), InnerBusinessData.class);
                            Integer businessScene = innerBusinessData.getBusinessScene();
                            if (cannotSubmitMultiOrder.contains(businessScene)) {
                                return true;
                            }
                        }
                        return false;
                    })
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(cannotSubmitDiags)) {
                //含不可重复下单的问诊单
                context.put(PreDiagGuideConstant.CANNOT_SUBMIT_REPEAT_ORDER, true);

            }
        }
    }
}