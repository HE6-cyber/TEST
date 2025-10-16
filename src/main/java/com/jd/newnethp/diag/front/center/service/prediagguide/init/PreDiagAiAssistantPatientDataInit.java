package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.jdhapp.JdhAiAssistantGwServiceRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jdh.message.sdk.dto.ai.AiMainSuitResponse;
import com.jdh.message.sdk.service.gw.JdhAiAssistantGwService;
import net.sf.jsqlparser.expression.StringValue;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting1
 * @Date 2023/9/19
 * @Description: 预问诊 从ai助手获取的默认的患者数据初始化组件
 * 如：患者的主诉，患者的档案等
 * @Version 1.0
 */
@Component("preDiagAiAssistantPatientDataInit")
public class PreDiagAiAssistantPatientDataInit extends AbstractPreDiagGuideCodeInitComponent{

    private static final Logger logger = LogUtil.getLogger(PreDiagAiAssistantPatientDataInit.class);

    @Resource
    private JdhAiAssistantGwServiceRpc jdhAiAssistantGwServiceRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_AI_ASSISTANT_PATIENT_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object sid = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.SID, Object.class);
        Object mid = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.MID, Object.class);
        Object pid = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PID, Object.class);
        Object preMid = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PRE_MID, Object.class);

        if (Objects.isNull(sid) || Objects.isNull(mid) || Objects.isNull(pid) || Objects.isNull(preMid)){
            return null;
        }
        String userPin = preDiagGuideBaseParam.getUserPin();
        Map paramMap = new ConcurrentHashMap();
        paramMap.put("pin",userPin);
        Map body = new ConcurrentHashMap();
        //请求体 {\"sid\":\"123\",\"preMid\":123,\"mid\":123,\"pid\":123}
        body.put("sid",sid);
        body.put("preMid",preMid);
        body.put("pid",pid);
        body.put("mid",mid);

        paramMap.put("body", JsonUtil.toJSONString(body));
        AiMainSuitResponse aiMainSuitResponse = jdhAiAssistantGwServiceRpc.queryAiMainSuitAndPatientId(paramMap);
        if (aiMainSuitResponse != null && Objects.nonNull(aiMainSuitResponse.getMainSuit())){
            ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
            context.put(PreDiagGuideConstant.AI_ASSISTANT,aiMainSuitResponse);
            context.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,aiMainSuitResponse.getMainSuit());
            //  默认患者
            if (Objects.nonNull(aiMainSuitResponse.getPid())){
                IntHosPatientInfoDTO param = new IntHosPatientInfoDTO();
                param.setPatientId(aiMainSuitResponse.getPid());
                param.setUserPin(userPin);
                IntHosPatientInfoDTO patientDetailInfo = patientHealthRecordRpc.getPatientDetailInfo(param);
                if (patientDetailInfo != null){
                    context.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,patientDetailInfo);
                }
            }
            return context;
        }
        return null;
    }

}
