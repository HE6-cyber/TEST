package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.dto.EnterDiagDetailDTO;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

public class NHFEnterDiagBuildStatu extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private VegaService vegaService;

    private static final List<Integer> medicineBusinessSceneList = new ArrayList<>();

    static {
        medicineBusinessSceneList.add(203);
        medicineBusinessSceneList.add(204);
        medicineBusinessSceneList.add(215);
        medicineBusinessSceneList.add(525);
        medicineBusinessSceneList.add(563);
        medicineBusinessSceneList.add(564);
        medicineBusinessSceneList.add(565);
        medicineBusinessSceneList.add(566);
        medicineBusinessSceneList.add(567);
        medicineBusinessSceneList.add(568);
        medicineBusinessSceneList.add(569);
        medicineBusinessSceneList.add(570);
    }
    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("diagInfo");
        if(Objects.isNull(paramObj)){
            logger.error("NHFEnterDiagBuildStatu paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Object enterDiagDetailDTOObj = binding.getVariable("enterDiagDetailDTO");
        EnterDiagDetailDTO enterDiagDetailDTO = JsonUtil.parseObject(JsonUtil.toJSONString(enterDiagDetailDTOObj), EnterDiagDetailDTO.class);
        Integer professionTypeCode = enterDiagDetailDTO.getProfessionTypeCode() != null ? enterDiagDetailDTO.getProfessionTypeCode() : 1;
        String professionTypeName = StringUtil.isNotBlank(enterDiagDetailDTO.getProfessionType()) ? enterDiagDetailDTO.getProfessionType() : "医生";
        boolean isDoctor = professionTypeCode == null || Objects.equals(professionTypeCode, 1);
        NethpDiagInfo diagInfo = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(paramObj), NethpDiagInfo.class);
        int status = 1; //默认待接诊
        String statusDesc = "";
        Long diagStuDescTimeOut = null;
        InnerBusinessData innerBusinessDataInfo = diagInfo.getInnerBusinessDataInfo();
        //这里表明文案逻辑从前端迁移到后端的问诊单类型或场景值
        boolean defalut = Objects.equals(diagInfo.getDiagType(), 30000)  || Objects.equals(diagInfo.getDiagType(), 20000) || Objects.equals(diagInfo.getDiagType(), 10013)
                || Objects.equals(diagInfo.getDiagType(), 10000) || Objects.equals(diagInfo.getDiagType(), 10008) || Objects.equals(diagInfo.getDiagType(), 10030)
                || (innerBusinessDataInfo !=null && medicineBusinessSceneList.contains(innerBusinessDataInfo.getBusinessScene()));
        long currentTimeMillis = System.currentTimeMillis();

        // 已取消状态
        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus()) || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())) {
            status = 3; //已取消
            //因为前端逻辑在慢慢往后迁移，所有根据类型进行迁移，statusDesc其他类型返回空
            if(defalut){
                statusDesc = "已取消";
            }
        } else {
            // 待接诊
            if (com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
                status = 1; //待接诊
                if(defalut){
                    statusDesc = isDoctor ? "待接诊" : "待咨询";
                    if(Objects.equals(diagInfo.getDiagType(), 10013)){
                        statusDesc = isDoctor ? "等待团队接诊" : "等待团队接单";
                    }
                }
            // 问诊中
            } else if (com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
                // 问诊中
                status = 2;
                if(defalut){
                    statusDesc = isDoctor ? "问诊中" : "咨询中";
                    //药房的单不展示倒计时
                    if(!medicineBusinessSceneList.contains(innerBusinessDataInfo.getBusinessScene())){
                        diagStuDescTimeOut = enterDiagDetailDTO.getTimeoutSecond();
                        //diagStuDescTimeOut = (diagInfo.getDiagnoseStartTime().getTime() + diagInfo.getDiagLimitTimes() * 60 * 1000 - currentTimeMillis) / 1000;
                    }
                }
                if(innerBusinessDataInfo != null && medicineBusinessSceneList.contains(innerBusinessDataInfo.getBusinessScene()) && !Objects.equals(diagInfo.getHasRxInteger(), 0)){
                    statusDesc = "处方已开具";
                }

                //电话问诊、视频问诊处理预约信息
                if(Objects.equals(diagInfo.getDiagType(), 30000) || Objects.equals(diagInfo.getDiagType(), 20000)){
                    String businessGraySign = diagInfo.getInnerBusinessDataInfo() != null ? diagInfo.getInnerBusinessDataInfo().getBusinessGraySign() : null;
                    //因为电话问诊修改预约时间进行了整体改造，所有只有新单才走新逻辑，所以当非新单时直接返回空，businessGraySign倒数第二位是1表明为新单
                    boolean oldPhone = StringUtil.isBlank(businessGraySign) || businessGraySign.length() < 2 || !Objects.equals(businessGraySign.substring(businessGraySign.length() - 2, businessGraySign.length() - 1), "1");
                    if(oldPhone && !getMeetingMode(diagInfo)){
                        statusDesc = "";
                    } else if (innerBusinessDataInfo != null && MapUtils.isNotEmpty(innerBusinessDataInfo.getMediaFlag()) && Objects.equals(innerBusinessDataInfo.getMediaFlag().get("appointTimeChange"), 1)) {
                        statusDesc = isDoctor ? "已申请改约 等待医生确认" : "已申请改约 等待" + professionTypeName +"确认";
                        diagStuDescTimeOut = null;
                    } else {
                        //mobileStatus value:1代表无效接通;2代表有效接通,3代表未接通,map里修改预约时间相关状态的key为:appointTimeChange value:1代表申请中 2代表已确认
                        //还没到预约时间
                        if (diagInfo.getAppointmentTime().getTime() > currentTimeMillis) {
                            if (innerBusinessDataInfo != null && MapUtils.isNotEmpty(innerBusinessDataInfo.getMediaFlag())
                                    && innerBusinessDataInfo.getMediaFlag().get("mediaStatus") != null
                                    && Objects.equals(innerBusinessDataInfo.getMediaFlag().get("mediaStatus"), 2)) {
                                statusDesc = isDoctor ? "问诊中，已通话" : "咨询中，已通话";
                            } else {
                                statusDesc = isDoctor ? "问诊中，#{diagStuDescTimeOut}后通话" : "咨询中，#{diagStuDescTimeOut}后通话";
                                diagStuDescTimeOut = (diagInfo.getAppointmentTime().getTime() - currentTimeMillis) / 1000;
                            }
                        }
                        //预约结束时间
                        Integer telephoneServiceLength = innerBusinessDataInfo != null && innerBusinessDataInfo.getTelephoneServiceLength() != null ? innerBusinessDataInfo.getTelephoneServiceLength() : 15 * 60;
                        long appointmentEndTime = diagInfo.getAppointmentTime().getTime() + telephoneServiceLength * 1000;
                        //在预约时间内
                        if (diagInfo.getAppointmentTime().getTime() <= currentTimeMillis && appointmentEndTime >= currentTimeMillis) {
                            statusDesc = isDoctor ? "问诊中，已通话" : "咨询中，已通话";
                            if (innerBusinessDataInfo != null
                                    && (MapUtils.isEmpty(innerBusinessDataInfo.getMediaFlag()) || innerBusinessDataInfo.getMediaFlag().get("mediaStatus") == null
                                    || Objects.equals(innerBusinessDataInfo.getMediaFlag().get("mediaStatus"), 3) || Objects.equals(innerBusinessDataInfo.getMediaFlag().get("mediaStatus"), 1))) {
                                statusDesc = isDoctor ? "问诊中，如未接通请回拨" : "咨询中，如未接通请回拨";
                            }
                        }
                        //超过预约时间
                        if (appointmentEndTime < currentTimeMillis) {
                            statusDesc = isDoctor ? "问诊中" : "咨询中";
                            diagStuDescTimeOut = (appointmentEndTime + diagInfo.getDiagLimitTimes() * 60 * 1000 - currentTimeMillis) / 1000;
                            if (diagStuDescTimeOut > 0){
                                statusDesc = isDoctor ? "问诊中，#{diagStuDescTimeOut}后问诊结束" : "咨询中，#{diagStuDescTimeOut}后咨询结束";
                            }
                        }
                    }
                }
            // 已结束
            } else if (com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())) {
                status = 4; // 已结束
                if(defalut){
                    statusDesc = isDoctor ? "本次问诊已完成" : "本次咨询已完成";
                }
            }
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("diagStu", status);
        if(StringUtil.isNotBlank(statusDesc)) {
            jsonObject.put("diagStuDesc", statusDesc);
        }
        if(diagStuDescTimeOut != null) {
            jsonObject.put("diagStuDescTimeOut", diagStuDescTimeOut);
        }
        return jsonObject;
    }

    /**
     * 获取问诊单上视频会议标记
     */
    private boolean getMeetingMode(NethpDiagInfo diagInfo){
        JSONObject businessDataJson = JsonUtil.parseObject(diagInfo.getBusinessData());
        if (businessDataJson == null){
            return false;
        }
        JSONObject orderTagsJsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(businessDataJson.get("orderTags")));
        if (orderTagsJsonObject == null){
            return false;
        }
        if ("1".equals(orderTagsJsonObject.getString("meetingMode"))){
            return true;
        }
        return false;
    }
}
