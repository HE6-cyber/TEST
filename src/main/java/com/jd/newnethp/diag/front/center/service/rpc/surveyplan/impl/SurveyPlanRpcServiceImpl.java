package com.jd.newnethp.diag.front.center.service.rpc.surveyplan.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.command.SurveyTaskCmdClient;
import com.jd.newnethp.survey.plan.client.service.task.dto.*;
import com.jd.newnethp.survey.plan.client.service.task.param.*;
import com.jd.newnethp.survey.plan.client.service.task.query.SurveyTaskQueryClient;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.*;
import com.jd.newnethp.survey.plan.client.service.template.query.SurveyTemplateQueryClient;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SortedTemplatePaySkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuParam;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyTemplateSkuDiseaseDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.param.SortedPaySkusParam;
import com.jd.newnethp.survey.plan.client.service.templatesku.query.SurveyPlanTemplateSkuQueryClient;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.springframework.util.StringUtils;


/**
 * 随访sku化一期接口实现
 * @author chenweixu3
 * @date 2022/4/27 8:42 PM
 **/
@Service
public class SurveyPlanRpcServiceImpl implements SurveyPlanRpcService {

    private static final Logger logger = LogUtil.getLogger(SurveyPlanRpcServiceImpl.class);

    @Autowired
    private SurveyPlanTemplateSkuQueryClient surveyPlanTemplateSkuQueryClient;
    @Autowired
    private SurveyTemplateQueryClient surveyTemplateQueryClient;
    @Autowired
    private SurveyTaskQueryClient surveyTaskQueryClient;
    @Autowired
    private SurveyTaskCmdClient surveyTaskCmdClient;

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.getTemplateSku", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyPlanTemplateSkuDTO getTemplateSku(SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam) {
        logger.info("SurveyPlanRpcServiceImpl#getTemplateSku -> surveyPlanTemplateSkuParam:{}", JsonUtil.toJSONString(surveyPlanTemplateSkuParam));
        if (surveyPlanTemplateSkuParam == null ||
                StringUtil.isBlank(surveyPlanTemplateSkuParam.getDocPin()) ||
                StringUtil.isBlank(surveyPlanTemplateSkuParam.getTenantId()) ||
                surveyPlanTemplateSkuParam.getTemplateId() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#getTemplateSku -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<SurveyPlanTemplateSkuDTO> result = surveyPlanTemplateSkuQueryClient.getTemplateSku(surveyPlanTemplateSkuParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#getTemplateSku -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#getTemplateSku -> has error surveyPlanTemplateSkuParam:{}", JsonUtil.toJSONString(surveyPlanTemplateSkuParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.getOtherTemplateSkus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyPlanTemplateSkuDTO> getOtherTemplateSkus(SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam) {
        logger.info("SurveyPlanRpcServiceImpl#getOtherTemplateSkus -> surveyPlanTemplateSkuParam:{}", JsonUtil.toJSONString(surveyPlanTemplateSkuParam));
        if (surveyPlanTemplateSkuParam == null ||
                StringUtil.isBlank(surveyPlanTemplateSkuParam.getDocPin()) ||
                StringUtil.isBlank(surveyPlanTemplateSkuParam.getTenantId()) ||
                surveyPlanTemplateSkuParam.getTemplateId() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#getOtherTemplateSkus -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<List<SurveyPlanTemplateSkuDTO>> result = surveyPlanTemplateSkuQueryClient.getOtherTemplateSkus(surveyPlanTemplateSkuParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#getOtherTemplateSkus -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#getOtherTemplateSkus -> has error surveyPlanTemplateSkuParam:{}", JsonUtil.toJSONString(surveyPlanTemplateSkuParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTemplateBySkuId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyTemplateDTO queryTemplateBySkuId(TemplateQueryBySkuIdParam templateQueryBySkuIdParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTemplateBySkuId -> templateQueryBySkuIdParam:{}", JsonUtil.toJSONString(templateQueryBySkuIdParam));
        if (templateQueryBySkuIdParam == null ||
                templateQueryBySkuIdParam.getSkuId() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTemplateBySkuId -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<SurveyTemplateDTO> result = surveyTemplateQueryClient.queryTemplateBySkuId(templateQueryBySkuIdParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTemplateBySkuId -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTemplateBySkuId -> has error templateQueryBySkuIdParam:{}", JsonUtil.toJSONString(templateQueryBySkuIdParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTemplateByTemplateId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyTemplateDTO queryTemplateByTemplateId(TemplateQueryByTemplateIdParam param) {
        logger.info("SurveyPlanRpcServiceImpl#queryTemplateByTemplateId.param:{}", JsonUtil.toJSONString(param));
        if (param == null || param.getTemplateId() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTemplateByTemplateId -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<SurveyTemplateDTO> result = surveyTemplateQueryClient.queryTemplateByTemplateId(param, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTemplateByTemplateId -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTemplateByTemplateId -> has error templateQueryBySkuIdParam:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTemplate", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyTemplateDTO queryTemplate(TemplateQueryParam templateQueryParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTemplate -> templateQueryParam:{}", JsonUtil.toJSONString(templateQueryParam));
        if (templateQueryParam == null ||
                templateQueryParam.getTemplateId() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTemplate -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<SurveyTemplateDTO> result = surveyTemplateQueryClient.queryTemplate(templateQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTemplate -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTemplate -> has error templateQueryParam:{}", JsonUtil.toJSONString(templateQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTemplateItem", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyTemplateDateGroupDTO> queryTemplateItem(TemplateItemQueryParam templateItemQueryParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTemplateItem -> templateItemQueryParam:{}", JsonUtil.toJSONString(templateItemQueryParam));
        if (templateItemQueryParam == null ||
                StringUtil.isBlank(templateItemQueryParam.getTenantType()) ||
                templateItemQueryParam.getBusinessLine() == null ||
                templateItemQueryParam.getTemplateId() == null ||
                templateItemQueryParam.getPageNo() == null ||
                templateItemQueryParam.getPageSize() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTemplateItem -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<Pagination<SurveyTemplateDateGroupDTO>> result = surveyTemplateQueryClient.queryTemplateItem(templateItemQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTemplateItem -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTemplateItem -> has error templateItemQueryParam:{}", JsonUtil.toJSONString(templateItemQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTaskGroup", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyTaskGroupDTO queryTaskGroup(SurveyTaskGroupQueryParam surveyTaskGroupQueryParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTaskGroup -> surveyTaskGroupQueryParam:{}", JsonUtil.toJSONString(surveyTaskGroupQueryParam));
        if (surveyTaskGroupQueryParam == null ||
                surveyTaskGroupQueryParam.getTaskGroupId() == null ||
                StringUtil.isBlank(surveyTaskGroupQueryParam.getUserPin()) ||
                StringUtil.isBlank(surveyTaskGroupQueryParam.getTenantType()) ||
                surveyTaskGroupQueryParam.getBusinessLine() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTaskGroup -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<SurveyTaskGroupDTO> result = surveyTaskQueryClient.queryTaskGroup(surveyTaskGroupQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTaskGroup -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTaskGroup -> has error surveyTaskGroupQueryParam:{}", JsonUtil.toJSONString(surveyTaskGroupQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTaskDateGroup", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyTaskDateGroupDTO> queryTaskDateGroup(SurveyTaskDateGroupQueryParam surveyTaskDateGroupQueryParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTaskDateGroup -> surveyTaskDateGroupQueryParam:{}", JsonUtil.toJSONString(surveyTaskDateGroupQueryParam));
        if (surveyTaskDateGroupQueryParam == null ||
                surveyTaskDateGroupQueryParam.getTaskGroupId() == null ||
                StringUtil.isBlank(surveyTaskDateGroupQueryParam.getUserPin()) ||
                StringUtil.isBlank(surveyTaskDateGroupQueryParam.getTenantType()) ||
                surveyTaskDateGroupQueryParam.getBusinessLine() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTaskDateGroup -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<List<SurveyTaskDateGroupDTO>> result = surveyTaskQueryClient.queryTaskDateGroup(surveyTaskDateGroupQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTaskDateGroup -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTaskDateGroup -> has error surveyTaskDateGroupQueryParam:{}", JsonUtil.toJSONString(surveyTaskDateGroupQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTaskItem", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyTaskItemDTO> queryTaskItem(SurveyTaskItemQueryParam surveyTaskItemQueryParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTaskItem -> surveyTaskItemQueryParam:{}", JsonUtil.toJSONString(surveyTaskItemQueryParam));
        if (surveyTaskItemQueryParam == null ||
                (surveyTaskItemQueryParam.getTaskGroupId() == null && CollectionUtil.isEmpty(surveyTaskItemQueryParam.getTaskGroupIds())) ||
                (surveyTaskItemQueryParam.getGroupLevel() == null && Objects.isNull(surveyTaskItemQueryParam.getTaskExecuteTime())) ||
                StringUtil.isBlank(surveyTaskItemQueryParam.getUserPin()) ||
                StringUtil.isBlank(surveyTaskItemQueryParam.getTenantType()) ||
                surveyTaskItemQueryParam.getBusinessLine() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTaskItem -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<List<SurveyTaskItemDTO>> result = surveyTaskQueryClient.queryTaskItem(surveyTaskItemQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTaskItem -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTaskItem -> has error surveyTaskItemQueryParam:{}", JsonUtil.toJSONString(surveyTaskItemQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTaskDateGroupByPage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyTaskDateGroupDTO> queryTaskDateGroupByPage(SurveyTaskDateGroupPageQueryParam surveyTaskDateGroupPageQueryParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTaskDateGroupByPage -> surveyTaskDateGroupPageQueryParam:{}", JsonUtil.toJSONString(surveyTaskDateGroupPageQueryParam));
        if (surveyTaskDateGroupPageQueryParam == null ||
                surveyTaskDateGroupPageQueryParam.getTaskGroupId() == null ||
                StringUtil.isBlank(surveyTaskDateGroupPageQueryParam.getUserPin()) ||
                StringUtil.isBlank(surveyTaskDateGroupPageQueryParam.getTenantType()) ||
                surveyTaskDateGroupPageQueryParam.getBusinessLine() == null ||
                surveyTaskDateGroupPageQueryParam.getPageNo() == null ||
                surveyTaskDateGroupPageQueryParam.getPageSize() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTaskDateGroupByPage -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<Pagination<SurveyTaskDateGroupDTO>> result = surveyTaskQueryClient.queryTaskDateGroupByPage(surveyTaskDateGroupPageQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTaskDateGroupByPage -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        } catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTaskDateGroupByPage -> has error surveyTaskDateGroupPageQueryParam:{}", JsonUtil.toJSONString(surveyTaskDateGroupPageQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryTaskGroupByPage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyTaskGroupDTO> queryTaskGroupByPage(SurveyTaskGroupPageQueryParam surveyTaskGroupPageQueryParam) {
        logger.info("SurveyPlanRpcServiceImpl#queryTaskGroupByPage rpc-before ->surveyTaskGroupPageQueryParam:{}", JsonUtil.toJSONString(surveyTaskGroupPageQueryParam));
        try {
            JsfResult<Pagination<SurveyTaskGroupDTO>> jsfResult = surveyTaskQueryClient.queryTaskGroupByPage(surveyTaskGroupPageQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTaskGroupByPage rpc-after ->result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        }catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTaskGroupByPage -> has error surveyTaskDateGroupPageQueryParam:{}", JsonUtil.toJSONString(surveyTaskGroupPageQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.receiveTaskItemReward", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyTaskRewardDTO> receiveTaskItemReward(ReceiveTaskItemRewardParam param) {
        logger.info("SurveyPlanRpcServiceImpl#receiveTaskItemReward rpc-before ->param:{}", JsonUtil.toJSONString(param));
        if (Objects.isNull(param) ||
                Objects.isNull(param.getTaskGroupId()) ||
                Objects.isNull(param.getTaskItemId()) ||
                StringUtil.isBlank(param.getUserPin())
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryInProgressSkuTaskCount -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<List<SurveyTaskRewardDTO>> jsfResult = surveyTaskCmdClient.receiveTaskItemReward(param, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#receiveTaskItemReward rpc-after ->result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(jsfResult);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#receiveTaskItemReward -> has error param:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryInProgressSkuTaskCount", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer queryInProgressSkuTaskCount(InProgressSkuTaskCountQueryParam param) {
        logger.info("SurveyPlanRpcServiceImpl#queryInProgressSkuTaskCount rpc-before ->param:{}", JsonUtil.toJSONString(param));
        if (Objects.isNull(param) ||
                Objects.isNull(param.getBusinessLine()) ||
                Objects.isNull(param.getDoctorId()) ||
                StringUtil.isBlank(param.getTenantType()) ||
                StringUtil.isBlank(param.getUserPin())
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryInProgressSkuTaskCount -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<Integer> jsfResult = surveyTaskQueryClient.queryInProgressSkuTaskCount(param, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryInProgressSkuTaskCount rpc-after ->result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        }catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryInProgressSkuTaskCount -> has error param:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.querySkuTemplateByPage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyTemplateDTO> querySkuTemplateByPage(SkuTemplatePageQueryParam param) {
        logger.info("SurveyPlanRpcServiceImpl#querySkuTemplateByPage rpc-before ->param:{}", JsonUtil.toJSONString(param));
        if (Objects.isNull(param) ||
                Objects.isNull(param.getPageNo()) ||
                Objects.isNull(param.getPageSize()) ||
                Objects.isNull(param.getBusinessLine()) ||
                Objects.isNull(param.getDoctorId()) ||
                Objects.isNull(param.getSkuStatus()) ||
                StringUtil.isBlank(param.getTenantType())
        ) {
            logger.info("SurveyPlanRpcServiceImpl#querySkuTemplateByPage -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<Pagination<SurveyTemplateDTO>> jsfResult = surveyTemplateQueryClient.querySkuTemplateByPage(param, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#querySkuTemplateByPage rpc-after ->result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(jsfResult);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#querySkuTemplateByPage -> has error param:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    public SurveyTaskGroupDTO queryTaskGroupBySourceOrderId(SurveyTaskGroupQueryParam param) {
        logger.info("SurveyPlanRpcServiceImpl#queryTaskGroupBySourceOrderId rpc-before ->param:{}", JsonUtil.toJSONString(param));
        if (param == null ||
                param.getSourceOrderId() == null ||
                StringUtil.isBlank(param.getUserPin()) ||
                StringUtil.isBlank(param.getTenantType()) ||
                param.getBusinessLine() == null
        ) {
            logger.info("SurveyPlanRpcServiceImpl#queryTaskGroup -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<SurveyTaskGroupDTO> jsfResult = surveyTaskQueryClient.queryTaskGroupBySourceOrderId(param, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#queryTaskGroupBySourceOrderId rpc-after ->result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(jsfResult);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#queryTaskGroupBySourceOrderId -> has error param:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.getSortedTemplatePaySkus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SortedTemplatePaySkuDTO> getSortedTemplatePaySkus(SortedPaySkusParam param) {
        logger.info("SurveyPlanRpcServiceImpl#getSortedTemplatePaySkus param :{}",JsonUtil.toJSONString(param));
        if (Objects.isNull(param) || Objects.isNull(param.getEntryMode())
                || Objects.isNull(param.getDoctorId()) || StringUtils.isEmpty(param.getTenantId())){
            logger.info("SurveyPlanRpcServiceImpl#getSortedTemplatePaySkus -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (SurveyDataTypeEnum.SKU.getCode().equals(param.getEntryMode()) && Objects.isNull(param.getSkuId())){
            logger.info("SurveyPlanRpcServiceImpl#getSortedTemplatePaySkus -> 参数错误 SKUID");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(param.getEntryMode()) && Objects.isNull(param.getTaskGroupId())){
            logger.info("SurveyPlanRpcServiceImpl#getSortedTemplatePaySkus -> 参数错误 taskGroupId");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        try {
            JsfResult<List<SortedTemplatePaySkuDTO>> jsfResult = surveyPlanTemplateSkuQueryClient.getSortedTemplatePaySkus(param, ClientUtil.buildNhpClientInfo(null));
            logger.info("SurveyPlanRpcServiceImpl#getSortedTemplatePaySkus rpc-after ->result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(jsfResult);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }catch (Throwable e) {
            logger.error("SurveyPlanRpcServiceImpl#getSortedTemplatePaySkus -> has error param:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.SURVER_PLAN_TEMPLATE_SKU_QUERY_SKU_DISEASE_INFO, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyTemplateSkuDiseaseDTO> querySurveySkuDiseaseInfo(String usageScenario, SurveyPlanTemplateSkuParam param) {
        if (logger.isInfoEnabled()) {
            logger.info("SurveyPlanRpcServiceImpl->querySurveySkuDiseaseInfo->usageScenario={}, param={}", usageScenario, JsonUtil.toJSONString(param));
        }
        if (StringUtil.isBlank(usageScenario)) {
            logger.error("SurveyPlanRpcServiceImpl->querySurveySkuDiseaseInfo->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (Objects.isNull(param) || Objects.isNull(param.getTenantId()) || Objects.isNull(param.getDocId())) {
            logger.error("SurveyPlanRpcServiceImpl->querySurveySkuDiseaseInfo->请求参数异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.SURVER_PLAN_TEMPLATE_SKU_QUERY_SKU_DISEASE_INFO+"_"+usageScenario);
            JsfResult<List<SurveyTemplateSkuDiseaseDTO>> jsfResult = surveyPlanTemplateSkuQueryClient.querySurveySkuDiseaseInfo(param, ClientUtil.buildNhpClientInfo(null));
            if (logger.isInfoEnabled()) {
                logger.info("SurveyPlanRpcServiceImpl->querySurveySkuDiseaseInfo->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            }
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                return jsfResult.getData();
            }
            throw BusinessException.asBusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        } catch (Exception e) {
            logger.error("SurveyPlanRpcServiceImpl->querySurveySkuDiseaseInfo->RPC invoke error=", e);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-SurveyPlanRpcServiceImpl.queryDoctorPatientSurveyInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<QueryDoctorPatientSurveyInfoDTO> queryDoctorPatientSurveyInfo(QueryDoctorPatientSurveyInfoParam param) {
        try {
            logger.info("SurveyTaskServiceRpcImpl-->queryDoctorPatientSurveyInfo param={}", JsonUtil.toJSONString(param));
            JsfResult<List<QueryDoctorPatientSurveyInfoDTO>> jsfResult = surveyTaskQueryClient.queryDoctorPatientSurveyInfo(param);
            logger.info("SurveyTaskServiceRpcImpl-->queryDoctorPatientSurveyInfo jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("SurveyTaskServiceRpcImpl-->queryDoctorPatientSurveyInfo exception", e);
        }
        return null;
    }

}
