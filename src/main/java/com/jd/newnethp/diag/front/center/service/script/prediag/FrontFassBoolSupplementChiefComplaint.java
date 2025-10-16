package com.jd.newnethp.diag.front.center.service.script.prediag;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForAppExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijingyi30
 * @date 2023-10-16 15:10
 */
public class FrontFassBoolSupplementChiefComplaint extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorInfoForAppExportServiceRpc doctorInfoForAppExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassBoolSupplementChiefComplaint,run,binding={}",JSONObject.toJSONString(binding));
        List<String> blackList = new ArrayList<>();
        try {
            String configStr = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG,"supplement_chief_complaint_doctor_blackList");
            JSONObject configJson = JsonUtil.parseObject(configStr);
            Map<String,String> configMap = (Map<String,String>) CovertResultUtil.getFinalResult(configJson);
            String listStr = configMap.get("blackList");
            if(StringUtil.isNotBlank(listStr)) {
                String[] items = listStr.split(",");
                blackList = Arrays.asList(items);
            }
            logger.info("FrontFassBoolSupplementChiefComplaint,run,blackList={}",JSONObject.toJSONString(blackList));
        }catch (Exception e){
            logger.error("FrontFassBoolSupplementChiefComplaint,run,获取医生黑名单失败",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE,
                    String.format("获取医生黑名单失败！ logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
        }
        JSONObject param = (JSONObject) binding.getVariables();
        if(param == null || param.get("doctorId") == null || binding.getVariable("pin") == null){
            logger.info("FrontFassBoolSupplementChiefComplaint,run,入参错误，binding={}",JSONObject.toJSONString(binding));
            return null;
        }
        String doctorId = (String) param.get("doctorId");
        String pin = (String) binding.getVariable("pin");
        DoctorDetailParam doctorDetailParam = new DoctorDetailParam();
        doctorDetailParam.setDoctorId(Long.valueOf(doctorId));
        DoctorInfoDetailDTO doctorInfoDetailDTO = doctorInfoForAppExportServiceRpc.queryDoctorDetail(doctorDetailParam);
        String doctorPin = doctorInfoDetailDTO.getDoctorPin();
        Map retmap = new HashMap<>();
        if(blackList.contains(doctorPin)){
            return null;
        }
        Integer grayscaleResultInt = grayscaleResult(pin,retmap);
        if(grayscaleResultInt == 3 ||grayscaleResultInt ==4 || grayscaleResultInt == 0){
            return null;
        }
        Object object = drugImageOcrAiQuery(param,pin,doctorPin,doctorInfoDetailDTO.getDoctorId());
        if(object == null){
            return null;
        }
        JSONObject jsonObject = (JSONObject) CovertResultUtil.getFinalResult(object);
        retmap.put("questionIds", jsonObject.get("questionIds"));
        return retmap;
    }

        private Integer grayscaleResult(String pin,Map retmap) {
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName(GrayscaleConstants.PRE_DIAG_COLLECT_AND_CARD_AB);
            pageABTestDTO.setPin(pin);
            pageABTestDTO.setBoolDefaultValue(false);
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
            if (null == pageTouchstoneResult) {
                return 0;
            }
            retmap.put("businessTouchstoneResult", pageTouchstoneResult);
            logger.info("SubmitOrderCardDoctorDetailScript->grayscaleResult={}", JSONObject.toJSONString(pageTouchstoneResult));
            return pageTouchstoneResult.getGrayscaleResultInt();
        }

        private Object  drugImageOcrAiQuery(JSONObject body,String patPin,String doctorPin,Long doctorId) {
            JSONObject param = new JSONObject();
            param.put("chainName","questions.prune");
            param.put("scene","medicalInfo");
            body.put("docId",doctorId);
            body.put("patPin",patPin);
            body.put("docPin",doctorPin);
            body.put("docId",doctorId);
            param.put("body", body);

            Object object = algorithmServiceRpc.inferByJsonStringT(param.toJSONString());
            logger.info("SubmitOrderCardDoctorDetailScript->object={}",JSONObject.toJSONString(object));
            if (null == object) {
                return null;
            }
            return JSONObject.toJSON(object);
        }
}
