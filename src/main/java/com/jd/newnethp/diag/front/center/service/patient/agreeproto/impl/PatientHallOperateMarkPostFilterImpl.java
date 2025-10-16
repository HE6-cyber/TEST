package com.jd.newnethp.diag.front.center.service.patient.agreeproto.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.SingleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.OperateMarkPostFilter;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 请填写类的描述
 * 门诊大厅 图文标记接口
 *
 * @author liujiangshan1
 * @date 2022-08-03 20:44
 */
@Component
public class PatientHallOperateMarkPostFilterImpl implements OperateMarkPostFilter {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 门诊大厅-提醒 标记类型
     */
    public static Long HALL_OPERATION_TYPE = 33L;

    @Autowired
    private MessageFrameUtil messageFrameUtil;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;


    public boolean isHandler(UserOperateMarkDTO userOperateMarkDTO) {
        return HALL_OPERATION_TYPE.equals(userOperateMarkDTO.getOperateType());
    }

    @Override
    public void postMarkBefore(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext) {
        //设置之前。门诊大厅的图文，每天可提醒一次，所以标记有效时间是 要根据当前时间倒计时的
        if (!isHandler(userOperateMarkDTO)) {
            return;
        }
        Integer testTimeOut = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIEMT_HALL_MASK_TIMEOUT, Integer.class,null);
        if (testTimeOut != null) {
            userOperateMarkDTO.setTimeout((long) testTimeOut);
        } else {
            Date date = new Date();
            Date MaxDate = TimeUtil.getEndOfDay(date);
            userOperateMarkDTO.setTimeout((MaxDate.getTime() - date.getTime()) / 1000);
        }

    }

    @Override
    public void postMarkAfter(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext, Boolean result) {
        //设置成功后，发送一个延迟短信提醒
        if (!isHandler(userOperateMarkDTO) || !result) {
            return;
        }
        Map<String, Object> param = new HashMap<>();
        //里面有两个字段，用的是pin
        param.put("userPin", userOperateMarkDTO.getPin());
        //
        JSONObject requestBody = paramContext.getParamObjOrDefault(PageDisplayConstant.CONTEXT_PARAM_REQUEST_BODY, SingleConstants.DEFAULT_JSONOBJECT);
        param.put("deptId", requestBody.get("deptId"));
        param.put("userPhone",nethpDiagInfoRpc.getMobileByPin(userOperateMarkDTO.getPin()));
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("nhp_front_hall");
        sendMessageData.setEventType("send_hall_tip");
        sendMessageData.setBusinessId(MessageConstants.BUSINESS_ID_HALL_TIP);
        sendMessageData.setParam(param);
        Map<String, MessageSendResultData> msgResult=messageFrameUtil.senMsg(sendMessageData);
        if(logger.isInfoEnabled()){
            logger.info("PatientHallOperateMarkPostFilterImpl.postMarkAfter,result:{}", JsonUtil.toJSONString(msgResult));
        }
    }

    @Override
    public void postReadBefore(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext) {

    }

    @Override
    public void postReadAfter(UserOperateMarkDTO userOperateMarkDTO, ParamContext paramContext, Boolean result) {

    }
}
