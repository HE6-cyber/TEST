package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.ai.export.dto.SkinSymptomsDTO;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.SkinSymptomsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.net.URLDecoder;
import java.text.ParseException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Classname SkinSymptomsChatStatusVega
 * @Description 皮肤精细症状评估--选择疾病、就诊人、图片上传等状态处理
 * @Date 2024/3/29 下午
 * @Created by zhoudalin
 */
public class SkinSymptomsChatStatusVega extends SingletonScript {
    private static String finish = "finish";
    private static String ing = "ing";
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private SkinSymptomsExportRpc skinSymptomsExportRpc;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    /**
     * 选择疾病actionType
     */
    private static final String selectDiseasePropName = "selectDisease";
    /**
     * 选择问诊图片和上传图片actionType
     */
    private static final String selectDiagImgPropName = "selectDiagImg";
    /**
     * 选择就诊人actionType
     */
    private static final String selectPatientPropName = "selectPatient";

    /**
     * 上传图片
     */
    private static final String uploadImagePropName = "uploadImage";

    private static Map<Long, String> diseaseMap = new LinkedHashMap<>();

    static {
        diseaseMap.put(80093L, "痤疮");
        diseaseMap.put(79934L, "湿疹");
        diseaseMap.put(1221L, "带状疱疹");
        diseaseMap.put(79952L, "毛囊炎");
        diseaseMap.put(100514L, "银屑病");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("SkinSymptomsChatStatusVega-->inter");
        Map map = new HashMap();
        map.put("chatStatus", ing);
        try {
            logger.info("SkinSymptomsChatStatusVega#run binding={}", JsonUtil.toJSONString(binding));

            CommonChatMessage chatMessage = null;
            ScreenItemInfo screenItemInfo = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            if (binding.hasVariable("param")) {
                Object param = binding.getVariable("param");
                screenItemInfo = (ScreenItemInfo) param;
            }
            if (screenItemInfo == null) {
                return map;
            }
            //解析消息体，如果获取到了对应的结果，则标记完成，进入到下一步
            if (Objects.nonNull(chatMessage)) {
                CommonChatMessage chatMsgByMid = getChatMsgByMid(chatMessage);
                logger.info("SkinSymptomsChatStatusVega#run binding={},chatMsgByMid={}", JsonUtil.toJSONString(binding), JsonUtil.toJSONString(chatMsgByMid));
                if (chatMsgByMid != null) {
                    String customJsonData = chatMsgByMid.getBody().getChatinfo().getCustomJsonData();
                    if (StringUtil.isNotBlank(customJsonData)) {
                        logger.info("SkinSymptomsChatStatusVega#run chatMessage：{}", JsonUtil.toJSONString(chatMessage));
                        //解析消息体，判断消息类型并进行相应处理
                        JSONObject jsonObject1 = JsonUtil.parseObject(customJsonData);
                        String actionType = jsonObject1.getString("actionType");
                        //选择就诊人消息处理
                        if (selectPatientPropName.equals(actionType)) {
                            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
                            if (StringUtil.isNotBlank(customJsonData1)) {
                                Long patientId = JsonUtil.parseObject(customJsonData1).getLong("patientId");
                                if (patientId != null) {
                                    map.put("chatStatus", finish);
                                    map.put("resultAddChat", MapUtils.EMPTY_MAP);
                                }
                            }
                        }
                        //皮肤症状评估流程，包含2张图片，图片暂时缓存，后续使用的地方直接取缓存
                        if (selectDiagImgPropName.equals(actionType)) {
                            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
                            if (StringUtil.isNotBlank(customJsonData1)) {
                                JSONObject currentMsgCustomData = JsonUtil.parseObject(customJsonData1);
                                String diagSelectImgUrl = currentMsgCustomData.getString("diagSelectImgUrl");
                                if (StringUtil.isNotBlank(diagSelectImgUrl)) {
                                    Long imgTime = currentMsgCustomData.getLong("imgTime");
                                    JSONObject selectImgData = new JSONObject();
                                    selectImgData.put("diagSelectImgUrl", diagSelectImgUrl);
                                    selectImgData.put("imgTime", imgTime);
                                    jimRedisService.setEx("chat_select_image_" + screenItemInfo.getScreenRecordId(), JsonUtil.toJSONString(selectImgData), 1, TimeUnit.DAYS);
                                    map.put("chatStatus", finish);
                                    map.put("resultAddChat", MapUtils.EMPTY_MAP);
                                }
                            }
                            String type = chatMessage.getBody().getType();
                            String url = chatMessage.getBody().getUrl();
                            if ("image".equals(type) && StringUtil.isNotBlank(url)) {
                                jimRedisService.setEx("chat_image_" + screenItemInfo.getScreenRecordId(), url, 1, TimeUnit.DAYS);
                                map.put("chatStatus", finish);
                                map.put("resultAddChat", MapUtils.EMPTY_MAP);
                            }
                        }
                        //皮肤症状评估流程，选择疾病
                        if (selectDiseasePropName.equals(actionType)) {
                            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
                            Long diseaseId = JsonUtil.parseObject(customJsonData1).getLong("diseaseId");
                            logger.info("SkinSymptomsChatStatusVega#run save cache diseaseIdStr：{}", diseaseId);
                            if (Objects.nonNull(diseaseId)) {
                                jimRedisService.setEx("chat_disease_" + screenItemInfo.getScreenRecordId(), diseaseId.toString(), 1, TimeUnit.DAYS);
                                map.put("chatStatus", finish);
                                map.put("resultAddChat", MapUtils.EMPTY_MAP);
                            }
                        }
                        if (uploadImagePropName.equals(actionType)) {
                            String type = chatMessage.getBody().getType();
                            String url = chatMessage.getBody().getUrl();
                            if ("image".equals(type) && StringUtil.isNotBlank(url)) {
                                jimRedisService.setEx("chat_image_" + screenItemInfo.getScreenRecordId(), url, 1, TimeUnit.DAYS);
                                map.put("chatStatus", finish);
                                map.put("resultAddChat", MapUtils.EMPTY_MAP);
                            }
                        }
                    }
                }
            } else {
                logger.info("SkinSymptomsChatStatusVega#run 首次进入");
                //首次进入
                if (binding.hasVariable("current")) {
                    JSONObject current = (JSONObject) binding.getVariable("current");
                    logger.info("SkinSymptomsChatStatusVega#run current：{}", JsonUtil.toJSONString(current));
                    if (current.containsKey("actionType")) {
                        String actionType = current.getString("actionType");
                        if (uploadImagePropName.equals(actionType)) {
                            String uploadImgUlr = jimRedisService.get("chat_image_" + screenItemInfo.getScreenRecordId());
                            logger.info("SkinSymptomsChatStatusVega#run uploadImgUlr：{}", uploadImgUlr);
                            if (StringUtil.isNotBlank(uploadImgUlr)) {
                                map.put("chatStatus", finish);
                                map.put("resultAddChat", MapUtils.EMPTY_MAP);
                            } else {
                                current.put("title", "上传图片 精细评估皮肤症状");
                            }
                        }
                        if (selectDiseasePropName.equals(actionType) || selectDiagImgPropName.equals(actionType) || selectPatientPropName.equals(actionType)) {
                            ScreenRecordParam recordParam = new ScreenRecordParam();
                            recordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
                            recordParam.setUserPin(screenItemInfo.getPin());
                            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(recordParam);
                            Long pid = screenRecord.getPid();
                            String extInfo = screenRecord.getExtInfo();
                            if (StringUtil.isNotBlank(extInfo)) {
                                JSONObject jsonObject = JsonUtil.parseObject(extInfo);
                                if (Objects.nonNull(jsonObject) && jsonObject.containsKey("url")) {
                                    String url = jsonObject.getString("url");
                                    url = URLDecoder.decode(url, "UTF-8");
                                    Map<String, String> paramsForUrl = HttpUtil.getParamsForUrl(url);
                                    String diseaseIdStr = paramsForUrl.get("diseaseId");
                                    if (StringUtil.isBlank(diseaseIdStr)) {
                                        diseaseIdStr = jimRedisService.get("chat_disease_" + screenItemInfo.getScreenRecordId());
                                    }
                                    Long diseaseId = null;
                                    try {
                                        diseaseId = Long.parseLong(diseaseIdStr);
                                    } catch (NumberFormatException e) {
                                        logger.error("SkinSymptomsChatStatusVega#run diseaseId parse Long error,diseaseId:{}", diseaseIdStr);
                                    }
                                    logger.info("SkinSymptomsChatStatusVega#run diseaseIdStr：{}", diseaseIdStr);
                                    //选择疾病
                                    if (selectDiseasePropName.equals(actionType)) {
                                        if (Objects.nonNull(diseaseId) && diseaseMap.containsKey(diseaseId)) {
                                            jimRedisService.setEx("chat_disease_" + screenItemInfo.getScreenRecordId(), diseaseIdStr, 1, TimeUnit.DAYS);
                                            //不弹疾病选择框
                                            map.put("chatStatus", finish);
                                            map.put("resultAddChat", MapUtils.EMPTY_MAP);
                                        } else {
                                            List<JSONObject> diseaseList = new ArrayList<>();
                                            for (Map.Entry<Long, String> diseaseEntry : diseaseMap.entrySet()) {
                                                JSONObject disease = new JSONObject();
                                                disease.put("name", diseaseEntry.getValue());
                                                disease.put("value", diseaseEntry.getKey());
                                                diseaseList.add(disease);
                                            }
                                            //返回前端疾病列表
                                            current.put("diseaseData", diseaseList);
                                            logger.info("SkinSymptomsChatStatusVega#run current：{}", JsonUtil.toJSONString(current));
                                        }
                                    }
                                    //选择图片并上传图片
                                    if (selectDiagImgPropName.equals(actionType)) {
                                        logger.info("SkinSymptomsChatStatusVega#run selectDiagImg paramsForUrl：{}",url);
                                        //当前场景有diagId必有pid
                                        if (Objects.isNull(pid) || !checkDiagImgCount(paramsForUrl.get("diagId"))) {
                                            map.put("chatStatus", finish);
                                            map.put("resultAddChat", MapUtils.EMPTY_MAP);
                                            return map;
                                        }
                                        //先选疾病，肯定会存在疾病id
                                        //调用接口判断是否选过图片
                                        SkinSymptomsDTO skinDetectionInfo = skinSymptomsExportRpc.getSkinDetectionInfo(screenItemInfo.getPin(), pid, diseaseIdStr);
                                        logger.info("SkinSymptomsChatStatusVega#run skinDetectionInfo：{}", JsonUtil.toJSONString(skinDetectionInfo));
                                        if (Objects.nonNull(skinDetectionInfo)) {
                                            map.put("chatStatus", finish);
                                            map.put("resultAddChat", MapUtils.EMPTY_MAP);
                                            return map;
                                        }
                                        current.put("diagId", paramsForUrl.get("diagId"));
                                        logger.info("SkinSymptomsChatStatusVega#run diagId current：{}", JsonUtil.toJSONString(current));
                                    }
                                    //选择就诊人
                                    if (selectPatientPropName.equals(actionType)) {
                                        if (Objects.nonNull(pid)) {
                                            //不弹就诊人选择框
                                            map.put("chatStatus", finish);
                                            map.put("resultAddChat", MapUtils.EMPTY_MAP);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("SkinSymptomsChatStatusVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SKINSYMPTOMSCHATSTATUSVEGA_ERROR, String.format("SkinSymptomsChatStatusVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private CommonChatMessage getChatMsgByMid(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long questionMid = JsonUtil.parseObject(customJsonData).getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);

        return commonChatMessage;
    }

    private boolean checkDiagImgCount(String diagId) {
        boolean result = false;
        if (StringUtil.isBlank(diagId)) {
            return result;
        }
        try {
            Map<String, Object> aiParamBody = new HashMap<>();
            aiParamBody.put("diagId", diagId);
            JSONObject aiParam = new JSONObject();
            aiParam.put("scene", "skin");
            aiParam.put("chainName", "skin.image.retrieval");
            aiParam.put("body", aiParamBody);
            //与算法约定，返回的数据是按照时间倒序排列的
            Object aiResult = algorithmServiceRpc.inferByJsonString(JsonUtil.toJSONString(aiParam));
            if (Objects.nonNull(aiResult)) {
                Map imgResultMap = JsonUtil.parseObject(JsonUtil.toJSONString(aiResult), Map.class);
                if (imgResultMap.containsKey("urls")) {
                    List<Map> aiImgResult = JsonUtil.parseArray(JsonUtil.toJSONString(imgResultMap.get("urls")), Map.class);
                    if (CollectionUtil.isNotEmpty(aiImgResult)) {
                        //判断最新的照片是否超过设定时间
                        int days = -90;
                        Date maxTime = DateUtil.addDays(new Date(), days);
                        Date maxDate = DateUtil.parseDate(DateUtil.formatDate(maxTime, "yyyy-MM-dd"),"yyyy-MM-dd");
                        Optional<Map> firstImg = aiImgResult.stream().filter(m -> m.containsKey("time")).findFirst();
                        if (firstImg.isPresent()) {
                            Date imgDay = DateUtil.parseDate(firstImg.get().get("time").toString(), "yyyy-MM-dd HH:mm:ss");
                            imgDay = DateUtil.parseDate(DateUtil.formatDate(imgDay, "yyyy-MM-dd"),"yyyy-MM-dd");
                            logger.info("SkinSymptomsChatStatusVega#run checkDiagImgCount compare maxDate:{}", DateUtil.formatDate(maxDate,"yyyy-MM-dd"));
                            logger.info("SkinSymptomsChatStatusVega#run checkDiagImgCount compare imgDay:{}", DateUtil.formatDate(imgDay,"yyyy-MM-dd"));
                            if (DateUtil.compareDate(imgDay, maxDate) > 0) {
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (ParseException e) {
            logger.error("SkinSymptomsChatStatusVega#run checkDiagImgCount error, diagId:{}", diagId, e);
        }
        return result;
    }
}
