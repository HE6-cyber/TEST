package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NHFEnterDiagOpenInputBox extends SingletonScript {

    private static final List<Integer> mediaBusinessSceneList = new ArrayList<>();

    static {
        mediaBusinessSceneList.add(66);
        mediaBusinessSceneList.add(68);
        mediaBusinessSceneList.add(69);
        mediaBusinessSceneList.add(319);
        mediaBusinessSceneList.add(320);
        mediaBusinessSceneList.add(409);
        mediaBusinessSceneList.add(499);
        mediaBusinessSceneList.add(507);
    }

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("diagInfo");
        if(Objects.isNull(paramObj)){
            logger.error("NHFEnterDiagOpenInputBox paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        NethpDiagInfo diagInfo = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(paramObj), NethpDiagInfo.class);
        //待接诊 默认值不能设置任何值，防止覆盖进入问诊原有逻辑赋值，因为还有一部分逻辑没迁移进来
        Integer openInputBox = null;
        //待接诊
        if(!CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())
                && !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())
                && DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())
        ){
            String businessGraySign = diagInfo.getInnerBusinessDataInfo() != null ? diagInfo.getInnerBusinessDataInfo().getBusinessGraySign() : null;
            //因为电话问诊修改预约时间进行了整体改造，所有只有新单才走新逻辑，所以当非新单时直接返回空，businessGraySign倒数第二位是1表明为新单
            boolean oldPhone = StringUtil.isBlank(businessGraySign) || businessGraySign.length() < 2 || !Objects.equals(businessGraySign.substring(businessGraySign.length() - 2, businessGraySign.length() - 1), "1");
            if(Objects.equals(diagInfo.getDiagType(), 30000) || Objects.equals(diagInfo.getDiagType(), 20000)){
                openInputBox = 0;
                if(oldPhone && !getMeetingMode(diagInfo)){
                    openInputBox = 1;
                }
            }
            if(Objects.equals(diagInfo.getDiagType(), 10013) || Objects.equals(diagInfo.getDiagType(), 10000) || Objects.equals(diagInfo.getDiagType(), 10008) || Objects.equals(diagInfo.getDiagType(), 10030)){
                openInputBox = 1;
            }
        }
        //问诊中
        if(!CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())
                && !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())
                && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())
        ){
            String businessGraySign = diagInfo.getInnerBusinessDataInfo() != null ? diagInfo.getInnerBusinessDataInfo().getBusinessGraySign() : null;
            //因为电话问诊修改预约时间进行了整体改造，所有只有新单才走新逻辑，所以当非新单时直接返回空，businessGraySign倒数第二位是1表明为新单
            boolean oldPhone = StringUtil.isBlank(businessGraySign) || businessGraySign.length() < 2 || !Objects.equals(businessGraySign.substring(businessGraySign.length() - 2, businessGraySign.length() - 1), "1");
            if(Objects.equals(diagInfo.getDiagType(), 30000) || Objects.equals(diagInfo.getDiagType(), 20000)){
                openInputBox = 0;
                if(diagInfo.getAppointmentTime().getTime() < System.currentTimeMillis() || (oldPhone && !getMeetingMode(diagInfo))){
                    openInputBox = 1;
                }
            }
            if(Objects.equals(diagInfo.getDiagType(), 10013)|| Objects.equals(diagInfo.getDiagType(), 10000) || Objects.equals(diagInfo.getDiagType(), 10008) || Objects.equals(diagInfo.getDiagType(), 10030)){
                openInputBox = 1;
            }
            //读取医生的诊前交流设置开关
            InnerBusinessData innerBusinessDataInfo = diagInfo.getInnerBusinessDataInfo();
            if (innerBusinessDataInfo != null && diagInfo.getAppointmentTime()!= null && diagInfo.getAppointmentTime().getTime() > System.currentTimeMillis() && mediaBusinessSceneList.contains(innerBusinessDataInfo.getBusinessScene())){
                if(diagInfo.getBusinessData() != null) {
                    JSONObject jsonObject = JsonUtil.parseObject(diagInfo.getBusinessData());
                    Object allowImageTextContact = jsonObject.get("allowImageTextContact");
                    logger.info("NHFEnterDiagOpenInputBox -> run, allowImageTextContact={}", allowImageTextContact);
                    if (allowImageTextContact != null && (Boolean)allowImageTextContact){
                        openInputBox = 1;
                    } else {
                        openInputBox = 0;
                    }
                }
            }
        }
        JSONObject jsonObject = new JSONObject();
        if(openInputBox != null) {
            jsonObject.put("openInputBox", openInputBox);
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
