package com.jd.newnethp.diag.front.center.service.rpc.hospital.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.hospital.EntityTagRelationExportServiceRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagRelationClientDTO;
import com.jdh.nethp.doctor.base.client.param.relation.EntityTagRelationParam;
import com.jdh.nethp.doctor.base.client.service.entitytag.EntityTagRelationExportService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 实体标签关系RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class EntityTagRelationExportServiceRpcImpl implements EntityTagRelationExportServiceRpc {

    @Autowired
    private EntityTagRelationExportService entityTagRelationExportService;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.ENTITY_TAG_RELATION_QUERY_ENTITY_TAG_RELATION_LIST, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<EntityTagRelationDTO> queryEntityTagRelationList(EntityTagRelationParam param) {
        if (log.isInfoEnabled()) {
            log.info("EntityTagRelationExportServiceRpcImpl->queryEntityTagRelationList->param={}", JsonUtil.toJSONString(param));
        }
        if (Objects.isNull(param) || Objects.isNull(param.getEntityType()) || Objects.isNull(param.getTagType()) || Objects.isNull(param.getEntityIdList())) {
            return null;
        }
        try {
            JsfResult<List<EntityTagRelationDTO>> rpcResult = entityTagRelationExportService.queryEntityTagRelationList(param, ClientUtil.buildNhpClientInfo(null));
            if (log.isInfoEnabled()) {
                log.info("EntityTagRelationExportServiceRpcImpl->queryEntityTagRelationList->rpcResult={}", JsonUtil.toJSONString(rpcResult));
            }
            if (Objects.nonNull(rpcResult) && BusinessErrorCode.SUCCESS.getCode().equals(rpcResult.getCode())) {
                return rpcResult.getData();
            } else {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERY_ENTITY_TAG_RELATION_LIST_ERROR, String.format("批量查询实体标签RPC接口异常，联系主数据queryEntityTagRelationList，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            }
        } catch (Exception e) {
            log.error("EntityTagRelationExportServiceRpcImpl->queryEntityTagRelationList->error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERY_ENTITY_TAG_RELATION_LIST_ERROR, String.format("批量查询实体标签RPC接口异常，联系主数据queryEntityTagRelationList，logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.ENTITY_TAG_RELATION_QUERY_ENTITY_TAG_NFO_LIST, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<EntityTagRelationClientDTO> queryEntityTagInfoList(String usageScenario, EntityTagRelationParam param) {
        if (log.isInfoEnabled()) {
            log.info("EntityTagRelationExportServiceRpcImpl->queryEntityTagInfoList->param={}", JsonUtil.toJSONString(param));
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("ElectricMedicalRecordServiceRpcImpl->queryEntityTagInfoList->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.ENTITY_TAG_RELATION_QUERY_ENTITY_TAG_NFO_LIST+"_"+usageScenario);
            JsfResult<List<EntityTagRelationClientDTO>> rpcResult = entityTagRelationExportService.queryEntityTagInfoList(param, ClientUtil.buildNhpClientInfo(null));
            if (log.isInfoEnabled()) {
                log.info("EntityTagRelationExportServiceRpcImpl->queryEntityTagInfoList->rpcResult={}", JsonUtil.toJSONString(rpcResult));
            }
            if (Objects.nonNull(rpcResult) && BusinessErrorCode.SUCCESS.getCode().equals(rpcResult.getCode())) {
                return rpcResult.getData();
            } else {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERY_ENTITY_TAG_INFO_LIST_ERROR, String.format("批量查询实体标签RPC接口异常，联系主数据queryEntityTagInfoList，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            log.error("EntityTagRelationExportServiceRpcImpl->queryEntityTagInfoList->error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERY_ENTITY_TAG_INFO_LIST_ERROR, String.format("批量查询实体标签RPC接口异常，联系主数据queryEntityTagInfoList，logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
        return null;
    }
}
