//package com.jd.newnethp.diag.front.center.service.messageframe.cutVolume;
//
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.base.common.util.StringUtil;
//import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
//import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
//import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
//import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
//import com.jd.newnethp.diag.front.center.common.enums.OrderSourceEnum;
//import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
//import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
//import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
//import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
//import com.jdh.nethp.message.frame.check.CheckSuccessListHandler;
//import com.jdh.nethp.message.frame.domain.MessageDataMap;
//import com.jdh.nethp.message.frame.domain.SendMessageData;
//import com.jdh.nethp.message.frame.domain.SuccessListDomain;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.util.CollectionUtils;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
///**
// * 切量相关接口
// *
// * @author chenweixu3
// */
//@Component
//public class CheckSuccessListHandlerImpl implements CheckSuccessListHandler {
//
//    private final Logger logger = LoggerFactory.getLogger(getClass());
//    private final static String DIAG_REPLY = "DIAG_REPLY";
//    private final static String DONGDONG_MSG = "5";
//
//    @Autowired
//    private DuccUtil duccUtil;
//
//    @Override
//    public Boolean checkSuccessListSwitch() {
//        return duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.CHECK_MESSAGE_SWITCH, false);
//    }
//
//    @Override
//    public List<SuccessListDomain> checkSuccessListResult(SendMessageData sendMessageData, MessageDataMap messageDataMap, List<SuccessListDomain> list) {
//        List<SuccessListDomain> result = new ArrayList<>();
//        if (!CollectionUtils.isEmpty(list)) {
//            for (SuccessListDomain item : list) {
//                if (isNeedCheckBusinessId(item.getBusinessId())) {
//                    if (DIAG_REPLY.equals(sendMessageData.getEventType()) && DONGDONG_MSG.equals(item.getMsgType())) {
//                        if (isNeedCheckMessageSign(item.getMsgId())) {
//                            result.add(item);
//                        } else if (isAllowBuildFastDiagMsgList(messageDataMap)) {
//                            result.add(item);
//                        }
//                    } else {
//                        result.add(item);
//                    }
//                }
//            }
//        }
//        return result;
//    }
//
//    @Override
//    public void umpAlarm() {
//        UmpUtil.getInstance().businessAlarm(UmpKeyConstant.MESSAGE_FRAME_CHECK_ERROR, System.currentTimeMillis(), "消息框架迁移消息验证接口调用异常!");
//    }
//
//    private boolean isNeedCheckBusinessId(String businessId) {
//        if (StringUtil.isBlank(businessId)) {
//            logger.error("isNeedCheckBusinessId businessId is empty!");
//            return false;
//        }
//        try {
//            String needCheckAllBusinessIdStr = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.CHECK_MESSAGE_WHITE_LIST);
//            if (StringUtil.isNotBlank(needCheckAllBusinessIdStr)) {
//                List<String> allows = Arrays.asList(needCheckAllBusinessIdStr.split(","));
//                if (!CollectionUtils.isEmpty(allows)) {
//                    return allows.contains(businessId);
//                }
//            }
//        } catch (Exception e) {
//            logger.error("CheckSuccessListHandlerImpl#isNeedCheckBusinessId -> has error, return false", e);
//        }
//        return false;
//    }
//
//    private boolean isNeedCheckMessageSign(String msgId) {
//        if (StringUtil.isBlank(msgId)) {
//            logger.error("isNeedCheckMessageSign msgId is empty!");
//            return false;
//        }
//        try {
//            String needCheckMsgSignStr = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.CHECK_MESSAGE_SIGN_WHITE_LIST);
//            if (StringUtil.isNotBlank(needCheckMsgSignStr)) {
//                List<String> allows = Arrays.asList(needCheckMsgSignStr.split(","));
//                if (!CollectionUtils.isEmpty(allows)) {
//                    for (String item : allows) {
//                        if (msgId.contains(item)) {
//                            return true;
//                        }
//                    }
//                }
//            }
//        } catch (Exception e) {
//            logger.error("CheckSuccessListHandlerImpl#isNeedCheckMessageSign -> has error, return false", e);
//        }
//        return false;
//    }
//
//    private boolean isAllowBuildFastDiagMsgList(MessageDataMap messageDataMap) {
//        DiagInfoTransferDTO diagInfo = JsonUtil.parseObject(JsonUtil.toJSONString(messageDataMap.get("diagInfo")), DiagInfoTransferDTO.class);
//        Integer subsystemDiagSource = diagInfo.getSubsystemDiagSource();
//        Integer diagType = diagInfo.getDiagType();
//        Integer businessType = diagInfo.getBusinessType();
//        Integer businessScene = diagInfo.getInnerBusinessDataObj().getBusinessScene();
//        if (subsystemDiagSource == null || diagType == null || businessType == null || businessScene == null) {
//            return true;
//        }
//        if (whetherSourceOfJd(subsystemDiagSource)) {
//            if (!DiagTypeEnum.VIDEO.getId().equals(diagType) && !DiagTypeEnum.VIDEO_FAST_DIAG.getId().equals(diagType)) {
//                if (BusinessTypeEnum.FAST_DIAG.getType().equals(businessType) ||
//                        BusinessTypeEnum.MEDICINE_RX_DIAG.getType().equals(businessType) ||
//                        BusinessTypeEnum.PHYSICAL_EXAMINATION.getType().equals(businessType) ||
//                        BusinessTypeEnum.IMAGE_TEXT_FULL_TIME.getType().equals(businessType)
//                ) {
//                    if (Integer.valueOf(49).equals(businessScene) ||
//                            Integer.valueOf(50).equals(businessScene) ||
//                            Integer.valueOf(52).equals(businessScene) ||
//                            Integer.valueOf(53).equals(businessScene) ||
//                            Integer.valueOf(54).equals(businessScene) ||
//                            Integer.valueOf(76).equals(businessScene) ||
//                            Integer.valueOf(99).equals(businessScene) ||
//                            Integer.valueOf(106).equals(businessScene) ||
//                            Integer.valueOf(77).equals(businessScene) ||
//                            businessScene >= 110
//                    ) {
//                        return false;
//                    }
//                }
//            }
//        }
//        return true;
//    }
//
//    private boolean whetherSourceOfJd(Integer subsystemDiagSource) {
//        return OrderSourceEnum.JINGDONG.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.HEALTH_CITY.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.DRUG_STORE.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.POP_RX.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.DRUG_RX_DEPART.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.PRE_DIAGNOSE.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.AFTER_DIAG.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.BAIDU_DIAGNOSE.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.MINGYIHUI_DIAGNOSE.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.SHOP_RX_DEPART.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.MAYI_DIAG.getId().equals(subsystemDiagSource)
//                || OrderSourceEnum.HUBEI_PSYCHOLOGICAL.getId().equals(subsystemDiagSource)
//                ;
//    }
//
//}