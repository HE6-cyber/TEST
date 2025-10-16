package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.PayDiagOrderService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 获取支付链接实现类
 *
 * @author mengfei6
 * @date 2019/4/23 12:51
 */
@Service
public class PayDiagOrderServiceImpl implements PayDiagOrderService {
    /**
     * 日志工具
     */
    private static final Logger logger = LoggerFactory.getLogger(PayDiagOrderServiceImpl.class);

    /**
     * 所有描述配置
     */
    private Map<String, Discription> allDiscriptionMap = new HashMap<>();

    /**
     * 匹配变量
     */
    private Pattern pattern = Pattern.compile("\\$\\{(\\w+?)}");

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    /**
     * 初始化配置数据
     */
    public PayDiagOrderServiceImpl() {
        List<Discription> allDiscription = new ArrayList<>();
        Discription discription = new Discription();
        //全职
        discription.setDiagType(10010);
        CfgMsgText[] strings = {new CfgMsgText("问诊时间为30分钟，请注意时间。")};
        discription.setDiscription(getDescription(strings));
        allDiscription.add(discription);
        discription = new Discription();
        //全职
        discription.setDiagType(10008);
//        CfgMsgText[] string1008 = {new CfgMsgText("您的私人医生已开通成功，请尽快完善信息，即可与医生进行沟通")};
        CfgMsgText[] string1008 = {new CfgMsgText("医生均在临床一线工作，接诊后会第一时间短信通知您，请您耐心等待。")};
        discription.setDiscription(getDescription(string1008));
        allDiscription.add(discription);

        discription = new Discription();
        discription.setDiagType(30003);
        CfgMsgText[] strings2 = {new CfgMsgText("医生接诊后会给您回拨电话哦，请注意接听来自950619的电话。电话问诊时长为15分钟")};
        discription.setDiscription(getDescription(strings2));
        allDiscription.add(discription);

        //图文
        discription = new Discription();
        discription.setServiceType(ServiceTypeEnum.IMAGE_TEXT.getId());
        CfgMsgText[] text1 = {new CfgMsgText("医生均在临床一线工作，接诊后会第一时间短信通知您，请您耐心等待。")};
        CfgMsgText[] text2 = {new CfgMsgText("国家相关法规规定处方不能超过一个月用量。")};
        discription.setDiscription(getDescription(text1, text2));
        allDiscription.add(discription);

        //电话
        discription = new Discription();
        discription.setServiceType(ServiceTypeEnum.PHONE.getId());
        CfgMsgText[] phone1 = {new CfgMsgText("若电话没有按时接通，可联系客服重新预约时间")};
        CfgMsgText[] phone2 = {new CfgMsgText("请注意接听约定时间的呼入"), new CfgMsgText("呼入号码："), new CfgMsgText("950619", CfgMsgType.bold)};
        CfgMsgText[] phone3 = {new CfgMsgText("电话问诊时间为15分钟，请注意沟通时间")};
        CfgMsgText[] phone4 = {new CfgMsgText("您预约的电话时间是"), new CfgMsgText("${appointmentTime}", CfgMsgType.bold), new CfgMsgText("请注意接听电话")};

        discription.setDiscription(getDescription(phone1, phone2, phone3, phone4));
        allDiscription.add(discription);

        //视频
        discription = new Discription();
        discription.setServiceType(ServiceTypeEnum.VIDEO.getId());
        CfgMsgText[] video1 = {new CfgMsgText("视频受信号和环境影响"), new CfgMsgText("如画面卡顿"), new CfgMsgText("可同医生约定换时间视频")};
        CfgMsgText[] video2 = {new CfgMsgText("预约时间未接到视频呼叫，可在24小时内与医生沟通重新视频")};
        CfgMsgText[] video3 = {new CfgMsgText("您预约的视频时间是"), new CfgMsgText("${appointmentTime}", CfgMsgType.bold), new CfgMsgText("请提前打开问诊页面等待")};
        CfgMsgText[] video4 = {new CfgMsgText("视频预约时间前"), new CfgMsgText("请务必打开京东app，进入问诊页面"), new CfgMsgText("否则无法接到呼叫")};
        discription.setDiscription(getDescription(video1, video2, video3, video4));
        allDiscription.add(discription);


        //图文-非医
        discription = new Discription();
        discription.setBusinessScene(318);
        CfgMsgText[] text1NonDcotor = {new CfgMsgText("订单接单后会第一时间短信通知您，请您耐心等待。")};
        CfgMsgText[] text2NonDcotor = {new CfgMsgText("健康咨询不能代替医生诊疗，疾病问题请到专业医疗机构就诊。")};
        discription.setDiscription(getDescription(text1NonDcotor, text2NonDcotor));
        allDiscription.add(discription);

        //图文-非医
        discription = new Discription();
        discription.setBusinessScene(348);
        CfgMsgText[] text1NonDcotor348 = {new CfgMsgText("订单接单后会第一时间短信通知您，请您耐心等待。")};
        CfgMsgText[] text2NonDcotor348 = {new CfgMsgText("健康咨询不能代替医生诊疗，疾病问题请到专业医疗机构就诊。")};
        discription.setDiscription(getDescription(text1NonDcotor348, text2NonDcotor348));
        allDiscription.add(discription);

        //图文-非医
        discription = new Discription();
        discription.setBusinessScene(347);
        CfgMsgText[] text1NonDcotor347 = {new CfgMsgText("订单接单后会第一时间短信通知您，请您耐心等待。")};
        CfgMsgText[] text2NonDcotor347 = {new CfgMsgText("健康咨询不能代替医生诊疗，疾病问题请到专业医疗机构就诊。")};
        discription.setDiscription(getDescription(text1NonDcotor347, text2NonDcotor347));
        allDiscription.add(discription);

        //电话-非医
        discription = new Discription();
        discription.setBusinessScene(319);
        CfgMsgText[] phone1NonDcotor = {new CfgMsgText("若电话没有按时接通，可联系客服重新预约时间")};
        CfgMsgText[] phone2NonDcotor = {new CfgMsgText("请注意接听约定时间的呼入"), new CfgMsgText("呼入号码："), new CfgMsgText("950619", CfgMsgType.bold)};
        CfgMsgText[] phone4NonDcotor = {new CfgMsgText("您预约的电话时间是"), new CfgMsgText("${appointmentTime}", CfgMsgType.bold), new CfgMsgText("请注意接听电话")};

        discription.setDiscription(getDescription(phone1NonDcotor, phone2NonDcotor, phone4NonDcotor));
        allDiscription.add(discription);

        //视频-非医
        discription = new Discription();
        discription.setBusinessScene(320);
        CfgMsgText[] video3NonDcotor = {new CfgMsgText("您预约的视频时间是"), new CfgMsgText("${appointmentTime}", CfgMsgType.bold), new CfgMsgText("请提前打开咨询页面等待")};
        CfgMsgText[] video4NonDcotor = {new CfgMsgText("视频预约时间前"), new CfgMsgText("请务必打开京东app，进入对话页面"), new CfgMsgText("否则无法接到呼叫")};
        discription.setDiscription(getDescription(video3NonDcotor, video4NonDcotor));
        allDiscription.add(discription);


        for (Discription discription1 : allDiscription) {
            if(discription1.getBusinessScene() != null){
                allDiscriptionMap.put(getBusinessSceneKey(discription1.getBusinessScene()), discription1);
            }
            Integer diagType = discription1.getDiagType();
            if (diagType != null) {
                allDiscriptionMap.put(getDiagTypeKey(diagType), discription1);
            }
            Integer businessType = discription1.getBusinessType();
            if (businessType != null) {
                allDiscriptionMap.put(getBusinessTypeKey(businessType), discription1);
            }
            Integer serviceType = discription1.getServiceType();
            if (serviceType != null) {
                allDiscriptionMap.put(getServiceTypeKey(serviceType), discription1);
            }
        }
        logger.info("PayDiagOrderServiceImpl-->PayDiagOrderServiceImpl init={} key={}", allDiscriptionMap.size(), allDiscriptionMap.keySet());
    }

    @Override
    @AngelEyeInvoker(description = "支付成功描述", paraDesc = "用户pin#订单号")
    public List<Map> getPaySuccessDescription(String userPin, Long orderId, Long diagId) {
        List<Map> result = new ArrayList<>();
        DiagInfoDTO diagInfoByOrderId = null;
        if(diagId != null){
            diagInfoByOrderId = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId,userPin);
        }else if(orderId != null){
            diagInfoByOrderId = diagInfoQueryExportRpc.getDiagInfoByOrderIdAndUserPin(orderId, userPin);
        }
        Integer diagType = diagInfoByOrderId.getDiagType();
        Integer businessType = diagInfoByOrderId.getBusinessType();
        Integer serviceType = diagInfoByOrderId.getServiceType();
        String innerBusinessData = diagInfoByOrderId.getInnerBusinessData();
        Integer businessScene = null;
        if(StringUtil.isNotBlank(innerBusinessData)){
            JSONObject innerBusinessDataJson = JsonUtil.parseObject(innerBusinessData);
            businessScene = innerBusinessDataJson.getInteger("businessScene");

        }
        Discription discription = null;
        //匹配提示内容： 匹配顺序 businessScene,diagType ， businessType  ，  serviceType
        if(businessScene != null){
            discription = allDiscriptionMap.get(getBusinessSceneKey(businessScene));
        }
        if(discription == null){
            discription = allDiscriptionMap.get(getDiagTypeKey(diagType));
        }
        if (discription == null) {
            discription = allDiscriptionMap.get(getBusinessTypeKey(businessType));
        }
        if (discription == null) {
            discription = allDiscriptionMap.get(getServiceTypeKey(serviceType));
        }
        if (discription == null) {
            logger.warn("PayDiagOrderServiceImpl-->getPaySuccessDescription is empty {} {}", userPin, orderId);
            return result;
        }
        logger.info("PayDiagOrderServiceImpl-->getPaySuccessDescription{} {}", userPin, JsonUtil.toJSONString(discription));
        //获取描述，匹配变量
        CfgMsgText[] discriptionMsg = getDiscriptionMsgs(discription.getDiscription());
        for (CfgMsgText s : discriptionMsg) {
            result.add(matchData(s, diagInfoByOrderId));
        }
        return result;

    }


    /**
     * 匹配变量
     */
    private Map matchData(CfgMsgText s, DiagInfoDTO diagInfoByOrderId) {
        Map<String, String> data = new HashMap<>();
        Date appointmentTime = diagInfoByOrderId.getAppointmentTime();
        if (appointmentTime != null) {
            String formatDate = DateUtil.formatDate(appointmentTime, "yyyy年MM月dd日 HH:mm");
            data.put("appointmentTime", formatDate);
        }
        Map jsonObject = new HashMap();

        String text = s.text;
        //获取变量值
        Map<String, String> map = new HashMap<>();
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            String group1 = matcher.group(1);
            map.put(group1, data.get(group1));
        }

        //替换变量值
        String result = text;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            result = result.replaceAll("\\$\\{" + key + "}", value);
        }
        jsonObject.put("text", result);
        if (s.type != null) {
            jsonObject.put("type", s.type.toString());
        }
        return jsonObject;
    }

    /**
     * 获取随意一个值
     */
    private CfgMsgText[] getDiscriptionMsgs(List<CfgMsgText[]> discription) {
        int size = discription.size();
        long timeMillis = System.currentTimeMillis() / 1000;
        long index = timeMillis % size;
        return discription.get((int) index);
    }

    /**
     * 获取业务类型key
     */
    private String getServiceTypeKey(Integer serviceType) {
        return "s" + serviceType;
    }

    /**
     * 获取业务类型key
     */
    private String getBusinessTypeKey(Integer businessType) {
        return "b" + businessType;
    }

    /**
     * 获取问诊单类型key
     */
    private String getDiagTypeKey(Integer diagType) {
        return "d" + diagType;
    }

    /**
     * 获取问诊单类型key
     */
    private String getBusinessSceneKey(Integer businessScene) {
        return "businessScene" + businessScene;
    }

    /**
     * 获取业务描述
     */
    private List<CfgMsgText[]> getDescription(CfgMsgText[]... s3) {
        List<CfgMsgText[]> strings = new ArrayList<>();
        Collections.addAll(strings, s3);
        return strings;
    }

    /**
     * 描述配置对象
     */
    private class Discription {
        /**
         * 问诊单类型
         */
        private Integer diagType;
        /**
         * 业务类型
         */
        private Integer businessType;
        /**
         * 服务类型
         */
        private Integer serviceType;

        /**
         * 场景值
         */
        private Integer businessScene;
        /**
         * 描述信息
         */
        private List<CfgMsgText[]> discription;

        public Integer getBusinessScene() {
            return businessScene;
        }

        public void setBusinessScene(Integer businessScene) {
            this.businessScene = businessScene;
        }

        public Integer getDiagType() {
            return diagType;
        }

        public void setDiagType(Integer diagType) {
            this.diagType = diagType;
        }

        public Integer getBusinessType() {
            return businessType;
        }

        public void setBusinessType(Integer businessType) {
            this.businessType = businessType;
        }

        public Integer getServiceType() {
            return serviceType;
        }

        public void setServiceType(Integer serviceType) {
            this.serviceType = serviceType;
        }

        public List<CfgMsgText[]> getDiscription() {
            return discription;
        }

        public void setDiscription(List<CfgMsgText[]> discription) {
            this.discription = discription;
        }

        @Override
        public String toString() {
            return "Discription{" +
                    "diagType=" + diagType +
                    ", businessType=" + businessType +
                    ", serviceType=" + serviceType +
                    ", discription=" + discription +
                    '}';
        }
    }

    /**
     * CfgMsgText
     */
    private class CfgMsgText {
        /**
         * 文本，支持变量配置 ${xxx}
         * 目前只有预约时间
         */
        private String text;
        /**
         * 类型，
         */
        private CfgMsgType type;

        public CfgMsgText(String text) {
            this.text = text;
        }

        public CfgMsgText(String text, CfgMsgType type) {
            this.text = text;
            this.type = type;
        }

        @Override
        public String toString() {
            return "CfgMsgText{" +
                    "text='" + text + '\'' +
                    ", type=" + type +
                    '}';
        }
    }

    /**
     * 支持的配置类型
     */
    private enum CfgMsgType {
        /**
         * 加黑加粗
         */
        bold
    }
}
