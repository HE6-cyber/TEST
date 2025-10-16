package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.jd.abtest.sdk.entity.UserInfo
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.jsf.gd.util.StringUtils
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService
import com.jd.newnethp.diag.front.center.service.messageframe.dto.MessageGrayscaleDTO;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;


class CustomerJsonDataBuild extends SingletonScript {

    /**
     *  随访信息
     */
    static InvokeMeta surveyItemQueryClient = new InvokeMeta();
    static String methodName;
    static String batchMethodName;
    static {
        surveyItemQueryClient.setAlias("yanfa03_online");
        surveyItemQueryClient.setTimeout(5000);
        surveyItemQueryClient.setToken("authorization9527");
        surveyItemQueryClient.setInterfaceId("com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient");
        methodName = "queryItemByItemId";
        batchMethodName = "getItemResult";
    }

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ABTestService abTestService;


    @Override
    public Object run(Binding binding) {
        logger.info("CustomerJsonDataBuild#run binging={}", JsonUtil.toJSONString(binding));
        JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
        DiagInfoTransferDTO diagInfoTransferDTO = (DiagInfoTransferDTO) binding.getVariable("diagInfoTransferDTO");
        JSONObject businessDataJson = null;
        if (Objects.nonNull(diagInfoTransferDTO)) {
            String businessDataStr = diagInfoTransferDTO.getBusinessData();
            if (Objects.nonNull(businessDataStr)) {
                businessDataJson = JsonUtil.parseObject(businessDataStr);
            }
        }
        Map<String, Object> customerJsonDataMap = ( Map<String, Object>) binding.getVariable("customerJsonDataMap");
        // 电话+视频 预约流程改造
        ArrayList<Integer> checkDetailsButtonBusinessSceneList = Lists.newArrayList(14,497,498,65,66,67,68,69,127,128,318,319,286,320,409,582,584,6,114,115);
        String patientWeight = "";
        // 会议模式打标
        boolean meetingModeFlag = false;
        if (Objects.nonNull(businessDataJson)) {
            JSONObject orderTags = businessDataJson.getJSONObject("orderTags");
            if (Objects.nonNull(orderTags)) {
                meetingModeFlag = Objects.equals("1", orderTags.getString("meetingMode"));
            }

            patientWeight = businessDataJson.getString("patientWeight");
            if (Objects.nonNull(patientWeight)) {
                customerJsonDataMap.put("patientWeight",patientWeight + "kg");
            }
        }
        // 音视频四期V4.1 患者端切量试验
        boolean avThreeAndHalfTest = avThreeAndHalfTest(diagInfoTransferDTO);
        Map<String,String> diagDetailButton = new HashMap<>();
        // 主诉卡 是否展示查看详情按钮
        customerJsonDataMap.put("complaintCardDetails", false);
        if (Objects.nonNull(diagInfoTransferDTO.getInnerBusinessDataObj()) && (checkDetailsButtonBusinessSceneList.contains(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene()) || meetingModeFlag || avThreeAndHalfTest)) {
            customerJsonDataMap.put("complaintCardDetails", true);
            customerJsonDataMap.put("firstDepartmentID", diagInfoTransferDTO.getFirstDepartmentCode());
            customerJsonDataMap.put("firstDepartmentName", diagInfoTransferDTO.getFirstDepartmentName());
            customerJsonDataMap.put("secondDepartmentID", diagInfoTransferDTO.getSecondDepartmentCode());
            customerJsonDataMap.put("doctorid", diagInfoTransferDTO.getDoctorId());
            customerJsonDataMap.put("secondDepartmentName", diagInfoTransferDTO.getSecondDepartmentName());
            diagDetailButton.put("butonName", "查看详情");
            diagDetailButton.put("jumpUrl", "openApp.jdDoctor://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"openFlutterPage\\\",\\\"pageName\\\":\\\"flutter://consultationCardDetailPage\\\",\\\"diagId\\\":"+diagInfoTransferDTO.getPlatformDiagId()+"}");
            customerJsonDataMap.put("diagDetailButton", diagDetailButton);
        }
        String sexName = "";
        if (Integer.valueOf(1).equals(diagInfoTransferDTO.getPatientSex())) {
            sexName = "男";
        } else if  (Integer.valueOf(2).equals(diagInfoTransferDTO.getPatientSex())) {
            sexName = "女";
        }
        // 心理咨询
        ArrayList<Integer> businessSceneTypeList = Lists.newArrayList(483,504);
        // 心理咨询走新流程,转诊后不展示健康咨询卡片-产品董佳慧
        boolean referralFlag = Objects.nonNull(diagInfoTransferDTO.getInnerBusinessDataObj()) && StringUtils.isNotBlank(diagInfoTransferDTO.getInnerBusinessDataObj().getReferralSid());
        if (businessSceneTypeList.contains(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene()) && !referralFlag) {
            String title = diagInfoTransferDTO.getPatientName() + " " + sexName + " " + diagInfoTransferDTO.getPatientAgeString();
            title = URLEncoder.encode(title, StandardCharsets.UTF_8.name())
            title = URLEncoder.encode(title, StandardCharsets.UTF_8.name())
            diagDetailButton.put("butonName", "查看详情");
            String jumpUrl = "openApp.jdDoctor://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"m\\\",\\\"url\\\":\\\"https://app.yiyaojd.com/app/patient_items?patientId=" + diagInfoTransferDTO.getPatientId() + "&type=1&title=" + title + "&useNewJdDoctorCommonWebViewPlugin=1\\\",\\\"needLogin\\\":true}";
            if (Objects.nonNull(businessDataJson)) {
                String channelSource = businessDataJson.getString("channelSource");
                if (Objects.equals(channelSource, "psychologicalSscale")) {
                    // 【注意】预发/生产 链接不一样 去掉 -beta
                    jumpUrl = "openApp.jdDoctor://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"m\\\",\\\"url\\\":\\\"https://scale.healthjd.com/ScaleResult?sheetId=" + businessDataJson.getString("sheetId") + "&scaleId=" + businessDataJson.getString("scaleId") + "&application=1&sceneType=1\\\",\\\"needLogin\\\":true}";
                }
            }
            diagDetailButton.put("jumpUrl", jumpUrl);
            customerJsonDataMap.put("diagDetailButton", diagDetailButton);
            List<Map> diagCardInfo = new ArrayList<>();
            Map<String,String> cardInfoDesc = new HashMap<>();
            cardInfoDesc.put("title", "问题描述");
            cardInfoDesc.put("text", diagInfoTransferDTO.getDiseaseDesc());
            diagCardInfo.add(cardInfoDesc);
            String surveyInfo = this.getSurveyInfo(diagInfoTransferDTO, actuator);
            if (surveyInfo != "") {
                Map<String, String> cardInfo = new HashMap<>();
                cardInfo.put("title", "测评信息");
                cardInfo.put("text", surveyInfo);
                diagCardInfo.add(cardInfo);
            }
            customerJsonDataMap.put("diagCardInfo", diagCardInfo);
        }
        // 患者端展示患者信息的场景
        ArrayList<Integer> businessSceneList = Lists.newArrayList(569,570);
        if(Objects.nonNull(diagInfoTransferDTO.getInnerBusinessDataObj()) && businessSceneList.contains(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene())){
            List<Map<String,String>> list = new ArrayList<>();
            Map<String,Object> map = new HashMap<>();
            map.put("title","患者信息");
            String patientInfo = diagInfoTransferDTO.getPatientName() + "(" + sexName + " " + diagInfoTransferDTO.getPatientAgeString() + (Objects.isNull(patientWeight) ? "" : " " + patientWeight + "kg") + ")";
            map.put("text",patientInfo);
            list.add(map);

            customerJsonDataMap.put("diagCardData",list);
        }
        return null;
    }

    /**
     * 需求【音视频四期V4.1】患者端切量
     */
    private boolean avThreeAndHalfTest(DiagInfoTransferDTO diagInfoTransferDTO) {
        ArrayList<Integer> targetBusinessSceneList = Lists.newArrayList(419,506);
        Integer businessScene = diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene();
        String userPin = diagInfoTransferDTO.getUserPin();
        if (!targetBusinessSceneList.contains(businessScene) || StringUtil.isBlank(userPin)) {
            return false;
        }
        String duccValue = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "grayscale_JDHNethpPatient_43331", "");
        if (StringUtil.isBlank(duccValue)) {
            logger.info("CustomerJsonDataBuild#avThreeAndHalfTest -> duccValue is null");
            return false;
        }
        MessageGrayscaleDTO messageGrayscaleDTO = JsonUtil.parseObject(duccValue, MessageGrayscaleDTO.class);
        // 配置检查
        if (!checkMessageGrayscaleConfig(messageGrayscaleDTO)) {
            logger.info("CustomerJsonDataBuild#avThreeAndHalfTest -> checkMessageGrayscaleConfig is false");
            return false;
        }
        // 根据support空间的配置对本次消息进行校验
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(userPin);
        ExpLabel expLabelInfo = abTestService.getExpLabelInfo(userInfo, messageGrayscaleDTO.getExpId(), messageGrayscaleDTO.getDefaultExpLabel());
        if (Objects.isNull(expLabelInfo) || !expLabelInfo.isRunning()) {
            logger.info("CustomerJsonDataBuild#avThreeAndHalfTest -> ab试验或已结束");
            return true;
        }
        Boolean abTestResult = abTestService.getBooleanValue(
                messageGrayscaleDTO.getExpId(),
                expLabelInfo.getLabel(),
                messageGrayscaleDTO.getResultKey(),
                messageGrayscaleDTO.getDefaultResult()
        );
        logger.info("CustomerJsonDataBuild#avThreeAndHalfTest -> abTestResult={}", abTestResult);
        return messageGrayscaleDTO.getMessageJudge().equals(abTestResult);
    }

    /**
     * 检查消息灰度配置
     */
    private boolean checkMessageGrayscaleConfig(MessageGrayscaleDTO messageGrayscaleDTO) {
        if (Objects.isNull(messageGrayscaleDTO)
                || Objects.isNull(messageGrayscaleDTO.getGrayscale())
                || Objects.equals(messageGrayscaleDTO.getGrayscale(),Boolean.FALSE)
                || StringUtil.hasBlank(messageGrayscaleDTO.getUserPin(), messageGrayscaleDTO.getExpId(), messageGrayscaleDTO.getDefaultExpLabel(), messageGrayscaleDTO.getResultKey())
                || Objects.isNull(messageGrayscaleDTO.getDefaultResult())
                || Objects.isNull(messageGrayscaleDTO.getMessageJudge())
        ) {
            logger.info("CustomerJsonDataBuild#checkMessageGrayscaleConfig -> 配置校验不通过 messageGrayscaleDTO={}", messageGrayscaleDTO);
            return false;
        }
        return true;
    }

    /**
     * 构建随访卡片信息
     */
    private String getSurveyInfo(DiagInfoTransferDTO diagInfoTransferDTO, JsfActuator actuator) {
        logger.info("CustomerJsonDataBuild#getSurveyInfo -> diagId={}", diagInfoTransferDTO.getPlatformDiagId());
        String text = "";
        String businessData = diagInfoTransferDTO.getBusinessData();
        JSONObject businessDataJson = JSONObject.parseObject(businessData);
        if (businessDataJson.containsKey("surveyItemIdList")) {
            List<Long> surveyItemIdList = JSONObject.parseArray(businessDataJson.getString("surveyItemIdList"), Long.class);
            if (null!=surveyItemIdList && surveyItemIdList.size() == 2) {
                logger.info("CustomerJsonDataBuild#getSurveyInfo -> itemId={}", surveyItemIdList.get(0));
                Object depressedScore = this.queryItemScore(diagInfoTransferDTO, surveyItemIdList.get(0),actuator);
                String xinliText = "抑郁自评量表未完成,";
                if (null != depressedScore) {
                    xinliText = "抑郁自评量表" + String.valueOf(depressedScore) + "分,";
                }
                logger.info("CustomerJsonDataBuild#getSurveyInfo -> itemId={}", surveyItemIdList.get(1));
                Object anxietyScore = this.queryItemScore(diagInfoTransferDTO, surveyItemIdList.get(1), actuator);
                String anxietyText = "焦虑自评量表未完成";
                if (null != anxietyScore) {
                    anxietyText = "焦虑自评量表" + String.valueOf(anxietyScore) + "分";
                }
                text = xinliText + anxietyText;
            }
            if (null != surveyItemIdList && surveyItemIdList.size() > 2) {
                logger.info("CustomerJsonDataBuild#getSurveyInfo -> surveyItemIdList={}", JSONObject.toJSONString(surveyItemIdList));
                List<JSONObject> itemInfoList = this.getItemResult(diagInfoTransferDTO, surveyItemIdList, actuator);
                if (itemInfoList != null && itemInfoList.size() >= 1) {
                    text = "";
                    for (int i = 0; i < itemInfoList.size(); i++) {
                        if (itemInfoList.get(i) == null){
                            continue;
                        }
                        String itemText = itemInfoList.get(i).getString("itemName")
                        if (null != itemInfoList.get(i).get("score") && Integer.valueOf("3") == itemInfoList.get(i).getInteger("taskItemStatus")) {
                            itemText = itemText + itemInfoList.get(i).getString("score") + "分,";
                        }else{
                            itemText = itemText + "未完成,";
                        }
                        text = text + itemText;
                    }
                    // 如果最后一位是,则删除最后一位
                    if (text != "" && ",".equals(String.valueOf(text.charAt(text.length() - 1)))){
                        text = text.substring(0, text.length() - 1);
                    }
                }
            }
        }
        return text;
    }

    /**
     * 请求量表跳转数据
     */
    private Object queryItemScore(DiagInfoTransferDTO diagInfo, Object itemId, JsfActuator actuator) {
        logger.info("CustomerJsonDataBuild#queryItemScore -> diagId={}", diagInfo.getPlatformDiagId());
        // 构建订单接口的查询参数
        JSONObject queryParam = new JSONObject();
        queryParam.put("userPin", diagInfo.getUserPin());
        queryParam.put("tenantType", diagInfo.getTenantType());
        queryParam.put("itemId", itemId);
        JSONObject clintInfo = new JSONObject();
        clintInfo.put("appToken", FrontConstant.JDOS_APP_NAME);
        clintInfo.put("appCode", FrontConstant.JDOS_APP_NAME);
        logger.info("CustomerJsonDataBuild#queryItemScore -> queryParam={}", JsonUtil.toJSONString(queryParam));
        // 泛化调用
        Object jsfResultObj = actuator.invoke(surveyItemQueryClient, methodName, new String[]{"com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemQueryParam","com.jd.medicine.b2c.base.export.domain.NhpClientInfo"}, new Object[]{queryParam, clintInfo});
        logger.info("CustomerJsonDataBuild#queryItemScore -> jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if (null != jsfResultObj) {
            JSONObject surveyItemInfo = JSONObject.parseObject(JsonUtil.toJSONString(jsfResultObj));
            if ("0000".equals(surveyItemInfo.get("code"))) {
                JSONObject itemInfo = (JSONObject) surveyItemInfo.get("data");
                if (null != itemInfo) {
                    return itemInfo.get("score");
                }
            }
        }
        return null;
    }

    /**
     * 请求批量量表数据
     */
    private List<JSONObject> getItemResult(DiagInfoTransferDTO diagInfo, List<Long> itemIdList, JsfActuator actuator) {
        logger.info("CustomerJsonDataBuild#getItemResult -> diagId={}", diagInfo.getPlatformDiagId());
        // 构建订单接口的查询参数
        JSONObject queryParam = new JSONObject();
        queryParam.put("itemIds", itemIdList);
        JSONObject clintInfo = new JSONObject();
        clintInfo.put("appToken", FrontConstant.JDOS_APP_NAME);
        clintInfo.put("appCode", FrontConstant.JDOS_APP_NAME);
        logger.info("CustomerJsonDataBuild#getItemResult -> queryParam={}", JsonUtil.toJSONString(queryParam));
        // 泛化调用
        Object jsfResultObj = actuator.invoke(surveyItemQueryClient, batchMethodName, new String[]{"com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemResultParam","com.jd.medicine.b2c.base.export.domain.NhpClientInfo"}, new Object[]{queryParam, clintInfo});
        logger.info("CustomerJsonDataBuild#getItemResult -> jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if (null != jsfResultObj) {
            JSONObject surveyItemInfo = JSONObject.parseObject(JsonUtil.toJSONString(jsfResultObj));
            if ("0000".equals(surveyItemInfo.get("code"))) {
                List<JSONObject> itemInfoList = JsonUtil.parseArray(surveyItemInfo.getString("data"), JSONObject.class);
                if (null != itemInfoList) {
                    return itemInfoList;
                }
            }
        }
        return null;
    }

}