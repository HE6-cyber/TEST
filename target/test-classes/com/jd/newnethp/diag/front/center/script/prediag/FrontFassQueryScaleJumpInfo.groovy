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
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc
import com.jd.newnethp.diag.man.center.export.enums.DiagStatusEnum
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam
import com.jd.newnethp.survey.plan.client.service.task.dto.SendSurveyToolParam
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskSendDTO
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemRelationQueryParam
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.collections4.CollectionUtils
import org.apache.commons.lang3.StringUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

/**
 * 病情卡，量表跳转信息
 * https://cf.jd.com/pages/viewpage.action?pageId=1312041586
 */
public class FrontFassQueryScaleJumpInfo extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    //yanfa03_online   跟对接人申请
    //@JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient", alias = "yanfa03_online", token = "authorization9527")
    @JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy queryItemInfoByRelationJsfActuator;

    //yanfa03_online   跟对接人申请
    //@JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.command.SurveyTaskItemCmdClient", alias = "yanfa03_online", token = "authorization9527")
    @JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.command.SurveyTaskItemCmdClient", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy sendSurveyToolReturlUrlJsfActuator;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassQueryScaleJumpInfo script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("popUpPrompt", false);
        Map param = binding.getVariables();
        if (Objects.isNull(param) || Objects.isNull(binding.getVariable("pin")) || Objects.isNull(binding.getVariable("diagId")) || Objects.isNull(binding.getVariable("scaleId"))) {
            logger.error("FrontFassQueryScaleJumpInfo script param is null");
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        def userPin = binding.getVariable("pin") as String;
        def diagId = binding.getVariable("diagId") as Long;
        def scaleId = binding.getVariable("scaleId") as Long;
        QueryDiagDetailByDiagIdParam diagQueryParam = new QueryDiagDetailByDiagIdParam();
        diagQueryParam.setUserPin(userPin);
        diagQueryParam.setDiagId(diagId);
        DiagDetailDTO diagDetail = diagDetailInfoRpc.queryDiagDetailByDiagId(diagQueryParam);
        if (Objects.isNull(diagDetail)) {
            throw new BusinessException(AppBusinessErrorCode.DATA_ERROR);
        }
        //状态判断，返回不支持修改资料
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagDetail.getDiagInfo().getDiagnoseStatus())) {
            throw new BusinessException(AppBusinessErrorCode.DIAG_STATUS_FINISH_MODIFY_DATA_ERROR);
        }
        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagDetail.getDiagInfo().getCancelStatus())) {
            throw new BusinessException(AppBusinessErrorCode.DIAG_STATUS_CANCELED_MODIFY_DATA_ERROR);
        }
        List<SurveyTaskItemDTO> surveyTaskItemDTOList = getSurveyTaskItemDTOList(diagDetail, scaleId);
        //为空则调用新增接口获取跳转链接
        if (CollectionUtils.isEmpty(surveyTaskItemDTOList)) {
            SurveyTaskSendDTO surveyTaskSendDTO = sendSurveyTool(diagDetail, scaleId);
            result.put("jumpUrl", surveyTaskSendDTO.getJumpUrl());
        } else {
            SurveyTaskItemDTO surveyTaskItemDTO = surveyTaskItemDTOList.stream().filter(item -> {
                return diagId.equals(item.getDiagId()) && 5 == item.getGenType();
            }).findFirst().orElse(null);
            if (null != surveyTaskItemDTO) {
                if (null != surveyTaskItemDTO.getModifyNum() && surveyTaskItemDTO.getModifyNum() >= 5) {
                    throw new BusinessException(AppBusinessErrorCode.MODIFY_DATA_OVER_LIMIT_ERROR);
                } else {
                    result.put("jumpUrl", surveyTaskItemDTO.getJumpUrl());
                }
            } else {
                result.put("popUpPrompt", true);
                result.put("ticketId", surveyTaskItemDTOList.get(0).getTicketId());
                result.put("copyWriting", "您有该问诊表的历史填写记录，是否在之前基础上修改？");
            }
        }
        return result;
    }

    /*
     * 查询量表答题列表
     */

    private List<SurveyTaskItemDTO> getSurveyTaskItemDTOList(DiagDetailDTO diagDetail, Long scaleId) {
        String[] parameterTypes = new String[]{"com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemRelationQueryParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
        SurveyTaskItemRelationQueryParam surveyTaskItemRelationQueryParam = new SurveyTaskItemRelationQueryParam();
        surveyTaskItemRelationQueryParam.setDoctorId(diagDetail.getDiagInfo().getDoctorId());
        surveyTaskItemRelationQueryParam.setTenantType("JD8888");
        surveyTaskItemRelationQueryParam.setToolId(scaleId);
        surveyTaskItemRelationQueryParam.setPatientId(diagDetail.getDiagInfo().getPatientId());
        Object[] args = new Object[]{surveyTaskItemRelationQueryParam, ClientUtil.buildNhpClientInfo(null)};
        //接口文档：https://cf.jd.com/pages/viewpage.action?pageId=233480147
        Object jsfResultObj = queryItemInfoByRelationJsfActuator.generalizationInvoke("queryItemInfoByRelation", parameterTypes, args);
        logger.info("FrontFassQueryScaleJumpInfo getSurveyTaskItemDTOList,surveyTaskItemRelationQueryParam:{},jsfResult:{}", JsonUtil.toJSONString(surveyTaskItemRelationQueryParam), jsfResultObj);
        JsfResult<List<SurveyTaskItemDTO>> jsfResult = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<List<SurveyTaskItemDTO>>>() {
        });
        if (null != jsfResult && !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSQUERYSCALEJUMPINFO_ERROR, String.format("量表跳转信息获取异常, pin=%s, diagId=%s, logId=%s", diagDetail.getDiagInfo().getUserPin(), diagDetail.getDiagInfo().getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
            throw new BusinessException(AppBusinessErrorCode.DATA_ERROR);
        }
        return jsfResult.getData();
    }

    /*
     * 发量表
     */

    private SurveyTaskSendDTO sendSurveyTool(DiagDetailDTO diagDetail, Long scaleId) {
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
        Object[] args = new Object[]{sendSurveyToolParam, ClientUtil.buildNhpClientInfo(null)};
        //接口文档：https://cf.jd.com/pages/viewpage.action?pageId=1313900336
        Object jsfResultObj = sendSurveyToolReturlUrlJsfActuator.generalizationInvoke("sendSurveyToolReturlUrl", parameterTypes, args);
        logger.info("FrontFassQueryScaleJumpInfo sendSurveyTool,sendSurveyToolParam:{},jsfResultObj:{}", JsonUtil.toJSONString(sendSurveyToolParam), jsfResultObj);
        JsfResult<SurveyTaskSendDTO> jsfResult = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj), new TypeReference<JsfResult<SurveyTaskSendDTO>>() {
        });
        if (null != jsfResult && !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSQUERYSCALEJUMPINFO_ERROR, String.format("量表跳转信息获取异常, pin=%s, diagId=%s, logId=%s", diagDetail.getDiagInfo().getUserPin(), diagDetail.getDiagInfo().getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        return jsfResult.getData();
    }
}
