package com.jd.newnethp.diag.front.center.script.prediag

import com.alibaba.fastjson.TypeReference
import com.jd.health.scale.export.response.JsfResult
import com.jd.medicine.b2c.base.export.util.JsfResultUtil
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam
import com.jd.newnethp.survey.plan.client.service.task.dto.SendSurveyToolParam
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskSendDTO
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.lang3.StringUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

/**
 * 病情补充卡，问诊卡答题新增/修改获取链接
 * https://cf.jd.com/pages/viewpage.action?pageId=1312041907
 */
public class FrontFassSendSurveyTool extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    //yanfa03_online   跟对接人申请
    //@JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.command.SurveyTaskItemCmdClient", alias = "yanfa03_online", token = "authorization9527")
    @JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.command.SurveyTaskItemCmdClient", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy sendSurveyToolReturlUrlJsfActuator;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSendSurveyTool script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        Map param = binding.getVariables();
        if (Objects.isNull(param) || Objects.isNull(binding.getVariable("pin")) || Objects.isNull(binding.getVariable("diagId")) || Objects.isNull(binding.getVariable("scaleId"))) {
            logger.error("FrontFassSendSurveyTool script param is null");
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        def userPin = binding.getVariable("pin") as String;
        def diagId = binding.getVariable("diagId") as Long;
        def scaleId = binding.getVariable("scaleId") as Long;
        def ticketId = null;
        if (Objects.nonNull(binding.getVariable("ticketId")) && StringUtils.isNotBlank(binding.getVariable("ticketId").toString())) {
            ticketId = binding.getVariable("ticketId") as Long;
        }
        QueryDiagDetailByDiagIdParam diagQueryParam = new QueryDiagDetailByDiagIdParam();
        diagQueryParam.setUserPin(userPin);
        diagQueryParam.setDiagId(diagId);
        DiagDetailDTO diagDetail = diagDetailInfoRpc.queryDiagDetailByDiagId(diagQueryParam);
        if (Objects.isNull(diagDetail)) {
            throw new BusinessException(AppBusinessErrorCode.DATA_ERROR);
        }
        SurveyTaskSendDTO surveyTaskSendDTO = sendSurveyTool(diagDetail, scaleId, ticketId);
        result.put("jumpUrl", surveyTaskSendDTO.getJumpUrl());
        return result;
    }

    /*
     * 发量表
     */

    private SurveyTaskSendDTO sendSurveyTool(DiagDetailDTO diagDetail, Long scaleId, Long ticketId) {
        String[] parameterTypes = new String[]{"com.jd.newnethp.survey.plan.client.service.task.dto.SendSurveyToolParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
        SendSurveyToolParam sendSurveyToolParam = new SendSurveyToolParam();
        sendSurveyToolParam.setTenantType("JD8888");
        sendSurveyToolParam.setBusinessLine(1);
        sendSurveyToolParam.setToolType(6);
        sendSurveyToolParam.setToolId(scaleId);
        sendSurveyToolParam.setDoctorPin(diagDetail.getDiagInfo().getDoctorPin());
        sendSurveyToolParam.setPatientId(diagDetail.getDiagInfo().getPatientId());
        if (StringUtils.isNotBlank(diagDetail.getDiagInfo().getSid())) {
            sendSurveyToolParam.setSid(StringUtil.isNotBlank(diagDetail.getDiagInfo().getSid()) ? diagDetail.getDiagInfo().getSid() : diagDetail.getDiagInfo().getGid());
        } else {
            try {
                InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagDetail.getDiagInfo().getInnerBusinessData(), InnerBusinessData.class);
                if (null != innerBusinessData) {
                    sendSurveyToolParam.setSid(StringUtil.isNotBlank(innerBusinessData.getSid()) ? innerBusinessData.getSid() : innerBusinessData.getGid());
                }
            } catch (Exception e) {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSSENDSURVEYTOOL_ERROR, String.format("问诊卡答题新增/修改获取链接异常, pin=%s, diagId=%s, logId=%s", diagDetail.getDiagInfo().getUserPin(), diagDetail.getDiagInfo().getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
            }
        }
        sendSurveyToolParam.setUserPin(diagDetail.getDiagInfo().getUserPin());
        sendSurveyToolParam.setGenType(5);
        sendSurveyToolParam.setTicketId(ticketId);
        Object[] args = new Object[]{sendSurveyToolParam, ClientUtil.buildNhpClientInfo(null)};
        //接口文档：https://cf.jd.com/pages/viewpage.action?pageId=1313900336
        Object jsfResultObj = sendSurveyToolReturlUrlJsfActuator.generalizationInvoke("sendSurveyToolReturlUrl", parameterTypes, args);
        logger.info("FrontFassSendSurveyTool sendSurveyTool,sendSurveyToolParam:{},jsfResultObj:{}", JsonUtil.toJSONString(sendSurveyToolParam), jsfResultObj);
        JsfResult<SurveyTaskSendDTO> jsfResult = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<SurveyTaskSendDTO>>() {
        });
        if (null != jsfResult && !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSSENDSURVEYTOOL_ERROR, String.format("问诊卡答题新增/修改获取链接异常, pin=%s, diagId=%s, logId=%s", diagDetail.getDiagInfo().getUserPin(), diagDetail.getDiagInfo().getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
            throw new BusinessException(AppBusinessErrorCode.DATA_ERROR);
        }
        return jsfResult.getData();
    }
}
