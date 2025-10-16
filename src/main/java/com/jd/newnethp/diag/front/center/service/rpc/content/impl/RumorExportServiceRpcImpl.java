package com.jd.newnethp.diag.front.center.service.rpc.content.impl;

import com.alibaba.fastjson.JSON;
import com.jd.cmp.soa.ugc.common.JsfResult;
import com.jd.cmp.soa.ugc.common.Pagination;
import com.jd.cmp.soa.ugc.dto.RumorAnsweredDTO;
import com.jd.cmp.soa.ugc.dto.RumorDTO;
import com.jd.cmp.soa.ugc.dto.RumorStatisticsDTO;
import com.jd.cmp.soa.ugc.param.RumorParam;
import com.jd.cmp.soa.ugc.service.RumorExportService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.service.rpc.content.RumorExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class RumorExportServiceRpcImpl implements RumorExportServiceRpc {
    @Autowired(required = false)
    private RumorExportService rumorExportService;
    @Override
    @JProfiler(jKey = "rpc.RumorExportServiceRpc.getUnAnswerRumor",mState = {JProEnum.TP, JProEnum.FunctionError})
    public RumorDTO getUnAnswerRumor(RumorParam rumorParam) {
        try {
            log.info("RumorExportServiceRpc.getUnAnswerRumor rumorParam:{}", JSON.toJSONString(rumorParam));
            JsfResult<RumorDTO> jsfResult = rumorExportService.getUnAnswerRumor(rumorParam);
            log.info("RumorExportServiceRpc.getUnAnswerRumor jsfResult:{}", JSON.toJSONString(jsfResult));
            if(null == jsfResult || !jsfResult.isSuccess()){
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return jsfResult.getData();
        }catch (Exception e){
            log.info("RumorExportServiceRpc.getUnAnswerRumor error.",e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "rpc.RumorExportServiceRpc.queryRumor",mState = {JProEnum.TP, JProEnum.FunctionError})
    public RumorDTO queryRumor(Long rumorId) {
        RumorParam rumorParam = new RumorParam();
        rumorParam.setRumorId(rumorId);
        try {
            log.info("RumorExportServiceRpc.queryRumor rumorParam:{}", JSON.toJSONString(rumorParam));
            JsfResult<RumorDTO> jsfResult = rumorExportService.queryRumor(rumorParam);
            log.info("RumorExportServiceRpc.queryRumor jsfResult:{}", JSON.toJSONString(jsfResult));
            if(null == jsfResult || !jsfResult.isSuccess()){
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return jsfResult.getData();
        }catch (Exception e){
            log.info("RumorExportServiceRpc.queryRumor error.",e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "rpc.RumorExportServiceRpc.saveRumorAnswerReturnDetail",mState = {JProEnum.TP, JProEnum.FunctionError})
    public RumorAnsweredDTO saveRumorAnswerReturnDetail(RumorAnsweredDTO rumorAnsweredRpcDTO) {
        try {
            log.info("saveRumorAnswerReturnDetail.saveRumorAnswerReturnDetail rumorParam:{}", JSON.toJSONString(rumorAnsweredRpcDTO));
            JsfResult<RumorAnsweredDTO> jsfResult = rumorExportService.saveRumorAnswerReturnDetail(rumorAnsweredRpcDTO);
            log.info("saveRumorAnswerReturnDetail.saveRumorAnswerReturnDetail jsfResult:{}", JSON.toJSONString(jsfResult));
            if(null == jsfResult){
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            if(!jsfResult.isSuccess()){
                if(!jsfResult.getCode().equals("1204")){
                    throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
                }
            }
            return jsfResult.getData();
        }catch (Exception e){
            log.info("saveRumorAnswerReturnDetail.saveRumorAnswerReturnDetail error.",e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "rpc.RumorExportServiceRpc.queryStatistics",mState = {JProEnum.TP, JProEnum.FunctionError})
    public RumorStatisticsDTO queryStatistics(Integer channelId, Long rumorId) {
        RumorParam rumorParam = new RumorParam();
        rumorParam.setPageNo(1);
        rumorParam.setPageSize(1);
        rumorParam.setChannelId(channelId);
        rumorParam.setRumorId(rumorId);
        // 查询统计信息
        try {
            log.info("RumorExportServiceRpc.queryStatistics rumorParam:{}", JSON.toJSONString(rumorParam));
            JsfResult<Pagination<RumorStatisticsDTO>> jsfResult = rumorExportService.queryRumorStatistics(rumorParam);
            log.info("RumorExportServiceRpc.queryStatistics jsfResult:{}", JSON.toJSONString(jsfResult));
            if(null == jsfResult || !jsfResult.isSuccess()){
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            Pagination<RumorStatisticsDTO> pagination = jsfResult.getData();
            if(null != pagination && CollectionUtils.isNotEmpty(pagination.getData())){
                return pagination.getData().get(0);
            }
            return null;
        }catch (Exception e){
            log.info("saveRumorAnswerReturnDetail.queryStatistics error.",e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
