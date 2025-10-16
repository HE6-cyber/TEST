package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.common.beans.Result;
import com.jd.medicine.drug.center.sdk.dto.DrugUsingPropertyDTO;
import com.jd.medicine.drug.center.sdk.dto.SkuIdAndDrugBriefFieldsDTO;
import com.jd.medicine.drug.center.sdk.param.ClientInfo;
import com.jd.medicine.drug.center.sdk.param.DrugBriefFieldsQuery;
import com.jd.medicine.drug.center.sdk.param.DrugUsingPropertyQuery;
import com.jd.medicine.drug.center.sdk.service.DrugQueryService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.AutoMsgForGykf;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.KeyValue;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * diagReplyFastDiagMsgAutoMsgForGykf初始化
 *
 * @author chenweixu3
 * @date 2021-04-25 20:27
 */
@Service
public class DiagReplyFastDiagMsgAutoMsgForGykfInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyFastDiagMsgAutoMsgForGykfInit.class);

    private static final String DiagReplyFastDiagMsgAutoMsgForGykfInitSwitch = "DiagReplyFastDiagMsgAutoMsgForGykfInit_Switch";

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 患者第一句 随机一句
     */
    private static String[] GYKF_PATIENT_FIRST_MSG = new String[]{
            "医生好，我已经在线下医院看过病了，诊断为%s，需要用药，麻烦开一下处方",
            "医生您好，给我开一下处方，在线下医院已经确诊为%s",
            "大夫您好，线下确诊为%s，给我开一下药",
            "大夫，我想买%s，已经在医院看过病了，诊断为%s，麻烦开一下处方",
            "您好，医生，我%s，已经在医院看过了，需要用药麻烦您给我开一个电子处方，谢谢~"
    };
    /**
     * 医生第一句 随机一句
     */
    private static String[] GYKF_DOCTOR_FIRST_MSG = new String[]{
            "好的，很高兴为您服务。之前用过是吧？没有药物过敏反应吧？用药期间出现过任何不适和不良反应吗？有无出现药品说明书所标识的相关禁忌症呢？",
            "欢迎使用京东互联网医院在线诊疗平台，你有无药物过敏史？你已经用过%s吗？没有药品说明上写的相关禁忌症吧？",
            "您的问诊信息我已经收到，正在诊断。你有无药物过敏史？你是否用过%s且无药品说明书所标识的相关禁忌症吧？用药期间发生过药品不良反应吗？",
            "您好，我是京东医生，你的提问我已收到，请稍等，我正在阅读您的病情描述。你已经用过%s吧？没有药品说明书所标识的相关禁忌症吧？没有不良反应、过敏反应吧？",
            "我先看下您的情况。之前用过是吧？没有不良反应过敏反应？你有无药物过敏史？你已经用过%s且无相关禁忌症？用药期间发生过药品不良反应吗？"
    };

    @Autowired
    private DrugQueryService drugQueryService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        AutoMsgForGykf diagReplyFastDiagMsgAutoMsgForGykf = new AutoMsgForGykf();
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.error("DiagReplyFastDiagMsgAutoMsgForGykfInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            int msgIndex = new Random().nextInt(GYKF_PATIENT_FIRST_MSG.length);
            String msg = StringUtil.EMPTY;
            if (msgIndex == 0) {
                msg = String.format(GYKF_PATIENT_FIRST_MSG[0], resolveSymptomInfo(diagInfo));
            } else if (msgIndex == 1) {
                msg = String.format(GYKF_PATIENT_FIRST_MSG[1], resolveSymptomInfo(diagInfo));
            } else if (msgIndex == 2) {
                msg = String.format(GYKF_PATIENT_FIRST_MSG[2], resolveSymptomInfo(diagInfo));
            } else if (msgIndex == 3) {
                msg = String.format(GYKF_PATIENT_FIRST_MSG[3], resolveDrugList(diagInfo), resolveSymptomInfo(diagInfo));
            } else if (msgIndex == 4) {
                msg = String.format(GYKF_PATIENT_FIRST_MSG[4], resolveSymptomInfo(diagInfo));
            }
            diagReplyFastDiagMsgAutoMsgForGykf.setQuestion(msg);
            diagReplyFastDiagMsgAutoMsgForGykf.setAnswer(JsonUtil.toJSONString(new KeyValue<>("001009", getDoctorFirstAutoMsgForGykf(diagInfo))));
        } catch (DataInitException de) {
            logger.error("DiagReplyFastDiagMsgAutoMsgForGykfInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.warn("DiagReplyFastDiagMsgAutoMsgForGykfInit#initData -> has error", e);
        }
        logger.info("DiagReplyFastDiagMsgAutoMsgForGykfInit#initData -> diagReplyFastDiagMsgAutoMsgForGykf={}", JsonUtil.toJSONString(diagReplyFastDiagMsgAutoMsgForGykf));
        return diagReplyFastDiagMsgAutoMsgForGykf;
    }

    /**
     * Method resolveSymptomInfo
     *
     * @param diagInfo of type DiagInfoTransferDTO
     *
     * @return String
     */
    private String resolveSymptomInfo(DiagInfoTransferDTO diagInfo) {
        String innerBusinessData = diagInfo.getBusinessData();
        if (!StringUtils.isBlank(innerBusinessData)) {
            try {
                JSONObject jsonObject = JsonUtil.parseObject(innerBusinessData);
                if (jsonObject != null && jsonObject.containsKey("symptomInfo")) {
                    return jsonObject.getString("symptomInfo");
                }
            } catch (Exception e) {
                logger.error("DiagReplyFastDiagMsgAutoMsgForGykfInit#resolveSymptomInfo -> has error", e);
            }
        }
        return StringUtil.EMPTY;
    }

    /**
     * Method resolveDrugList
     *
     * @param diagInfo of type DiagInfoTransferDTO
     *
     * @return String
     */
    private String resolveDrugList(DiagInfoTransferDTO diagInfo) {
        final String KEY_POPRXDRUGPARAMLIST = "popRxDrugParamList";
        final String KEY_SKUID = "skuId";
        String innerBusinessData = diagInfo.getBusinessData();
        String skuNames = StringUtil.EMPTY;
        Set<Long> skuIdSet = new HashSet<>();
        if (!StringUtils.isBlank(innerBusinessData)) {
            try {
                JSONObject jsonObject = JsonUtil.parseObject(innerBusinessData);
                if (jsonObject != null && jsonObject.containsKey(KEY_POPRXDRUGPARAMLIST)) {
                    JSONArray popRxDrugParamList = jsonObject.getJSONArray(KEY_POPRXDRUGPARAMLIST);
                    if (popRxDrugParamList != null && popRxDrugParamList.size() > 0) {
                        for (Object o : popRxDrugParamList) {
                            if (o != null) {
                                HashMap map = JsonUtil.parseObject(o.toString(), HashMap.class);
                                if (map != null && map.containsKey(KEY_SKUID)) {
                                    try {
                                        Long skuId = Long.valueOf(map.get(KEY_SKUID).toString());
                                        skuIdSet.add(skuId);
                                    } catch (Exception e) {
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                logger.debug("DiagReplyFastDiagMsgAutoMsgForGykfInit#resolveDrugList -> has error", e);
            }
        }
        if (skuIdSet != null && skuIdSet.size() > 0) {
            // 双十一优化前置判断，减少调用量，为保险增加开关
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DiagReplyFastDiagMsgAutoMsgForGykfInitSwitch, false)) {
                List<DrugUsingPropertyDTO> drugUsingPropertyDTOS = listDrugUsingProperty(skuIdSet);
                if (!CollectionUtil.isEmpty(drugUsingPropertyDTOS)) {
                    for (DrugUsingPropertyDTO sku : drugUsingPropertyDTOS) {
                        if (sku == null || StringUtil.isBlank(sku.getGenericName())) {
                            continue;
                        }
                        if (StringUtil.isBlank(skuNames)) {
                            skuNames += sku.getGenericName();
                        } else {
                            skuNames += ("," + sku.getGenericName());
                        }
                    }
                }
            } else {
                List<SkuIdAndDrugBriefFieldsDTO> skuDetails = queryDrugBriefFieldsByParam(skuIdSet);
                if (!CollectionUtil.isEmpty(skuDetails)) {
                    for (SkuIdAndDrugBriefFieldsDTO sku : skuDetails) {
                        if (sku == null || StringUtil.isBlank(sku.getGenericName())) {
                            continue;
                        }
                        if (StringUtil.isBlank(skuNames)) {
                            skuNames += sku.getGenericName();
                        } else {
                            skuNames += ("," + sku.getGenericName());
                        }
                    }
                }
            }
        }
        return skuNames;
    }

    /**
     * Method queryDrugBriefFieldsByParam
     * 根据skuId查询药品信息
     *
     * @param skuIdSet of type Set<Long>
     *
     * @return List<SkuIdAndDrugBriefFieldsDTO>
     */
//    @JProfiler(jKey = "DiagReplyFastDiagMsgAutoMsgForGykfInit.queryDrugBriefFieldsByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SkuIdAndDrugBriefFieldsDTO> queryDrugBriefFieldsByParam(Set<Long> skuIdSet) {
        logger.debug("DiagReplyFastDiagMsgAutoMsgForGykfInit#queryDrugBriefFieldsByParam -> skuIdSet:{}", JsonUtil.toJSONString(skuIdSet));
        if (skuIdSet == null || skuIdSet.size() == 0) {
            return null;
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplyFastDiagMsgAutoMsgForGykfInit.queryDrugBriefFieldsByParam");
        try {
            DrugBriefFieldsQuery drugBriefFieldsQuery = new DrugBriefFieldsQuery();
            drugBriefFieldsQuery.setSkuIdSet(skuIdSet);
            ClientInfo clientInfo = new ClientInfo();
            clientInfo.setAppId(FrontConstant.APP_NAME);
            clientInfo.setAppName(FrontConstant.APP_NAME);
            clientInfo.setIpAddress(IpUtil.getInet4AddressNoException());
            Result<List<SkuIdAndDrugBriefFieldsDTO>> result = drugQueryService.queryDrugBriefFieldsByParam(clientInfo, drugBriefFieldsQuery);
            logger.debug("DiagReplyFastDiagMsgAutoMsgForGykfInit#queryDrugBriefFieldsByParam -> rpc result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplyFastDiagMsgAutoMsgForGykfInit#queryDrugBriefFieldsByParam -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.medicine.drug.center.sdk.service.DrugQueryService.queryDrugBriefFieldsByParam error");
    }

    /**
     * Method queryDrugBriefFieldsByParam
     * 根据skuId查询药品信息
     *
     * @param skuIdSet of type Set<Long>
     *
     * @return List<SkuIdAndDrugBriefFieldsDTO>
     */
//    @JProfiler(jKey = "DiagReplyFastDiagMsgAutoMsgForGykfInit.listDrugUsingProperty", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DrugUsingPropertyDTO> listDrugUsingProperty(Set<Long> skuIdSet) {
        logger.debug("DiagReplyFastDiagMsgAutoMsgForGykfInit#listDrugUsingProperty -> skuIdSet:{}", JsonUtil.toJSONString(skuIdSet));
        if (skuIdSet == null || skuIdSet.size() == 0) {
            return null;
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplyFastDiagMsgAutoMsgForGykfInit.listDrugUsingProperty");
        try {
            DrugUsingPropertyQuery drugUsingPropertyQuery = new DrugUsingPropertyQuery();
            drugUsingPropertyQuery.setSkuIdSet(skuIdSet);
            ClientInfo clientInfo = new ClientInfo();
            clientInfo.setAppId(FrontConstant.APP_NAME);
            clientInfo.setAppName(FrontConstant.APP_NAME);
            clientInfo.setIpAddress(IpUtil.getInet4AddressNoException());
            Result<List<DrugUsingPropertyDTO>> result = drugQueryService.listDrugUsingProperty(clientInfo, drugUsingPropertyQuery);
            logger.debug("DiagReplyFastDiagMsgAutoMsgForGykfInit#listDrugUsingProperty -> rpc result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplyFastDiagMsgAutoMsgForGykfInit#listDrugUsingProperty -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.medicine.drug.center.sdk.service.DrugQueryService.listDrugUsingProperty error");
    }

    /**
     * Method getDoctorFirstAutoMsgForGykf
     * 兼职医生 购药开方 患者第一句后 医生选择一句回复
     *
     * @param diagInfo of type DiagInfoTransferDTO
     *
     * @return List<String>
     */
    private List<String> getDoctorFirstAutoMsgForGykf(DiagInfoTransferDTO diagInfo) {
        List<String> list = new ArrayList<>();
        String drugNames = resolveDrugList(diagInfo);
        list.add(GYKF_DOCTOR_FIRST_MSG[0]);
        list.add(String.format(GYKF_DOCTOR_FIRST_MSG[1], drugNames));
        list.add(String.format(GYKF_DOCTOR_FIRST_MSG[2], drugNames));
        list.add(String.format(GYKF_DOCTOR_FIRST_MSG[3], drugNames));
        list.add(String.format(GYKF_DOCTOR_FIRST_MSG[4], drugNames));
        return list;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGAUTOMSGFORGYKF_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGAUTOMSGFORGYKF_OF_MESSAGE_DATA_INIT.getKey();
    }

}