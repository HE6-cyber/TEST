package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.nethp.ai.export.param.SkinSymptomsSaveParam;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.SkinSymptomsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Classname SkinSymptomsFinishVega
 * @Description 皮肤症状评估-检测结果完成脚本，数据回写业务系统
 * @Date 2024/3/29 下午
 * @Created by zhoudalin
 */
public class SkinSymptomsFinishVega extends SingletonScript {

    @Resource
    private ScreenToolExportRpc screenToolExportRpc;

    @Resource
    private SkinSymptomsExportRpc skinSymptomsExportRpc;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private AITriageService aiTriageService;

    private static Map<Long, String> diseaseMap = new HashMap();

    static {
        diseaseMap.put(80093L, "痤疮");
        diseaseMap.put(79952L, "毛囊炎");
        diseaseMap.put(1221L, "带状疱疹");
        diseaseMap.put(79934L, "湿疹");
        diseaseMap.put(100514L, "银屑病");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("SkinSymptomsFinishVega-->inter,binding:{}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            Object screenItemInfo = binding.getVariable("ScreenItemInfo");
            if (Objects.isNull(screenItemInfo)) {
                logger.error("SkinSymptomsFinishVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo itemInfo = (ScreenItemInfo) screenItemInfo;
            ScreenRecordParam screenRecordParam = (ScreenRecordParam) binding.getVariable("ScreenRecordParam");
            //1查询record
            if (screenRecordParam == null || StringUtil.isBlank(screenRecordParam.getScreenResult())) {
                logger.error("SkinSymptomsFinishVega ScreenResult is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenRecordParam recordParam = new ScreenRecordParam();
            recordParam.setScreenRecordId(itemInfo.getScreenRecordId());
            recordParam.setUserPin(itemInfo.getPin());
            ScreenRecordDTO recordDTO = screenToolExportRpc.getScreenRecord(recordParam);
            //1查询record
            if (recordDTO == null) {
                logger.error("SkinSymptomsFinishVega ScreenRecordDTO is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            //从缓存中获取疾病、选择的图片、上传的图片
            String selectImgStr = jimRedisService.get("chat_select_image_" + screenRecordParam.getScreenRecordId());
            String diseaseId = jimRedisService.get("chat_disease_" + screenRecordParam.getScreenRecordId());
            String uploadImg = jimRedisService.get("chat_image_" + screenRecordParam.getScreenRecordId());

            /**
             * 算法主诉返回不准确，全部使用默认主诉和科室
             */
//            setDescAndDepartmentId(itemInfo,screenRecordParam,uploadImg);

            logger.info("SkinSymptomsFinishVega selectImgStr:{}", selectImgStr);
            logger.info("SkinSymptomsFinishVega uploadImg:{}", uploadImg);

            List<SkinSymptomsSaveParam> saveParams = new ArrayList<>();

            //获取pin、pid、recordId、itemId、url、算法结果、检测时间等
            SkinSymptomsSaveParam saveParam = new SkinSymptomsSaveParam();
            saveParam.setTenantId(VenderIdEnum.JINGDONG.getTenantType());
            saveParam.setDiseaseId(diseaseId);
            saveParam.setScreenItemId(recordDTO.getScreenItemId());
            saveParam.setScreenRecordId(recordDTO.getScreenRecordId());
            saveParam.setUserPin(recordDTO.getUserPin());
            saveParam.setPatientId(itemInfo.getPid());
            saveParam.setDiseaseName(diseaseMap.get(Long.parseLong(diseaseId)));
            JSONObject jsonObject = JsonUtil.parseObject(recordDTO.getExtInfo());
            if (Objects.nonNull(jsonObject) && jsonObject.containsKey("url")) {
                String url = jsonObject.getString("url");
                saveParam.setExtInfo(url);
            }

            logger.info("SkinSymptomsFinishVega screenRecordParam:{}", screenRecordParam.getScreenResult());
            //todo 获取ai结果并返回
            if (StringUtil.isNotBlank(screenRecordParam.getScreenResult())) {
                List<Map> aiResults = JsonUtil.parseArray(screenRecordParam.getScreenResult(), Map.class);
                if (CollectionUtil.isNotEmpty(aiResults)) {
                    if (StringUtil.isNotBlank(selectImgStr)) {
                        JSONObject selectImgObj = JsonUtil.parseObject(selectImgStr);
                        String selectImg = selectImgObj.getString("diagSelectImgUrl");
                        Optional<Map> selectImgResult = aiResults.stream().filter(r -> r.get("oriUrl").toString().equals(selectImg)).findFirst();
                        if (selectImgResult.isPresent()) {
                            saveParam.setImgAIResult(JsonUtil.toJSONString(selectImgResult.get()));
                            saveParam.setImgUrl(selectImg);
                            if (selectImgObj.containsKey("imgTime")) {
                                Date endTime = new Date();
                                endTime.setTime(selectImgObj.getLong("imgTime"));
                                saveParam.setStartTime(endTime);
                                saveParam.setEndTime(endTime);
                                saveParams.add(saveParam);
                            }
                        }
                    }
                    if (StringUtil.isNotBlank(uploadImg)) {
                        Optional<Map> uploadImgResult = aiResults.stream().filter(r -> r.get("oriUrl").toString().equals(uploadImg)).findFirst();
                        if (uploadImgResult.isPresent()) {
                            SkinSymptomsSaveParam uploadSaveParam = new SkinSymptomsSaveParam();
                            BeanUtil.copyProperties(saveParam, uploadSaveParam);
                            uploadSaveParam.setImgUrl(uploadImg);
                            uploadSaveParam.setImgAIResult(JsonUtil.toJSONString(uploadImgResult.get()));
                            uploadSaveParam.setStartTime(recordDTO.getStartTime());
                            uploadSaveParam.setEndTime(new Date());
                            saveParams.add(uploadSaveParam);
                        }
                    }
                }
            }
            logger.info("SkinSymptomsFinishVega saveParams:{}", saveParams);
            if (CollectionUtil.isNotEmpty(saveParams)) {
                //保存皮肤症状结果
                skinSymptomsExportRpc.saveSkinDetectionInfo(saveParams);
            }
        } catch (Exception e) {
            logger.error("SkinSymptomsFinishVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SKINSYMPTOMSFINISHVEGA_ERROR, String.format("SkinSymptomsFinishVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("SkinSymptomsFinishVega#run result={}", JsonUtil.toJSONString(map));
        return map;
    }

    private void setDescAndDepartmentId(ScreenItemInfo itemInfo, ScreenRecordParam screenRecordParam, String imgUrl) {
        logger.info("SkinSymptomsFinishVega-->setDescAndDepartmentId");
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("scene", "skin");
            jsonObject.put("chainName", "disease.check");
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("screenRecordId", itemInfo.getScreenRecordId());
            paramsMap.put("version", 3);
            paramsMap.put("suitGen", Boolean.TRUE);
            paramsMap.put("imageUrls", Arrays.asList(imgUrl));
            jsonObject.put("body", paramsMap);
            String jsonString = JsonUtil.toJSONString(jsonObject);
            Object o = algorithmServiceRpc.inferByJsonString(jsonString);
            logger.info("SkinSymptomsFinishVega#run setDescAndDepartmentId o={}", JsonUtil.toJSONString(o));
            if (Objects.nonNull(o)) {
                JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(o));
                Object mainSuits = jsonObject1.get("mainSuits");
                List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(mainSuits), String.class);
                if (CollectionUtil.isNotEmpty(stringList)) {
                    String screenDesc = stringList.get(0);
                    if (StringUtil.isNotBlank(screenDesc)) {
                        screenRecordParam.setScreenDesc(screenDesc);
                        if (itemInfo.getScreenDepartmentId() == null) {
                            screenRecordParam.setScreenDepartmentId(getScreenDepartmentId(itemInfo, screenDesc));
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("SkinSymptomsFinishVega#run setDescAndDepartmentId error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SKINSYMPTOMSFINISHVEGA_ERROR, String.format("SkinSymptomsFinishVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("SkinSymptomsFinishVega#run setDescAndDepartmentId result={}", JsonUtil.toJSONString(screenRecordParam));
    }

    private Long getScreenDepartmentId(ScreenItemInfo screenItemInfo, String screenDesc) {
        if (screenItemInfo.getPid() != null && screenItemInfo.getScreenRecordId() != null && !StringUtil.isAnyBlank(screenItemInfo.getPin(), screenDesc)) {
            TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
            triageDepartmentParam.setUserPin(screenItemInfo.getPin());
            triageDepartmentParam.setDiseaseDesc(screenDesc);
            triageDepartmentParam.setPatientId(screenItemInfo.getPid());
            triageDepartmentParam.setTriageId(screenItemInfo.getScreenRecordId().toString());
            logger.info("SkinSymptomsFinishVega.getScreenDepartmentId,triageDepartmentParam={}", JsonUtil.toJSONString(triageDepartmentParam));
            TriageDepartmentDTO aiTriageResult = aiTriageService.getAITriageResult(triageDepartmentParam);
            logger.info("SkinSymptomsFinishVega.getScreenDepartmentIdend,Result={}", JsonUtil.toJSONString(aiTriageResult));
            if (aiTriageResult != null) {
                Long secondDepartmentId = aiTriageResult.getSecondDepartmentId();
                Long aLong = secondDepartmentId == null ? aiTriageResult.getFirstDepartmentId() : secondDepartmentId;
                return aLong;
            }
        }
        return null;
    }
}



