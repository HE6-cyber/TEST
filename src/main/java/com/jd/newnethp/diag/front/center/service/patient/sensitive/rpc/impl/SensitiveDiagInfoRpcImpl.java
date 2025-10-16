package com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.PageRequest;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc.SensitiveDiagInfoRpc;
import com.jd.newnethp.diag.man.center.export.SensitiveDiagInfoExport;
import com.jd.newnethp.diag.man.center.export.dto.DiagSeoMapDTO;
import com.jd.newnethp.diag.man.center.export.dto.Sensitive.SensitiveDiagDTO;
import com.jd.newnethp.diag.man.center.export.dto.SeoResultDTO;
import com.jd.newnethp.diag.man.center.export.param.QueryDiagSeoMapParam;
import com.jd.newnethp.diag.man.center.export.param.QueryDiagSeoResultParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 订单敏感信息相关服务
 *
 * @author dupenglun
 * @date 2021-12-16 10:27
 */
@Slf4j
@Service
public class SensitiveDiagInfoRpcImpl implements SensitiveDiagInfoRpc {

    /**
     * 订单敏感信息相关服务
     */
    @Resource
    private SensitiveDiagInfoExport sensitiveDiagInfoExport;

    /**
     * 查询订单SEO相关信息
     * @param queryDiagSeoResultParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SensitiveDiagInfoRpcImpl.queryDiagSEOResult", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SeoResultDTO queryDiagSEOResult(QueryDiagSeoResultParam queryDiagSeoResultParam) {
        log.info("SensitiveDiagInfoRpcImpl-->queryDiagSEOResult, queryDiagSeoResultParam:{}", JsonUtil.toJSONString(queryDiagSeoResultParam));
        if (queryDiagSeoResultParam == null || queryDiagSeoResultParam.getDiagId() == null
                || queryDiagSeoResultParam.getRuleType() == null) {

            return new SeoResultDTO(false);
        }
        try {
            JsfResult<SeoResultDTO> seoResult = sensitiveDiagInfoExport.queryDiagSEOResult(queryDiagSeoResultParam);
            log.info("SensitiveDiagInfoRpcImpl-->queryDiagSEOResult, seoResult:{}", JsonUtil.toJSONString(seoResult));
            if(seoResult == null || !DefaultErrorCode.SUCCESS.getCode().equals(seoResult.getCode())){
                log.error("SensitiveDiagInfoRpcImpl-->queryDiagSEOResult,resultcode error");
                return new SeoResultDTO(false);
            }
            return seoResult.getData();
        } catch (Throwable t) {
            log.error("SensitiveDiagInfoRpcImpl-->queryDiagSEOResult, error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    /**
     * 查询医生问诊记录
     * @param doctorId
     * @param pageRequest
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SensitiveDiagInfoRpcImpl.queryDiagRecordByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SensitiveDiagDTO> queryDiagRecordByDoctorId(Long doctorId, PageRequest pageRequest) {
        log.info("SensitiveDiagInfoRpcImpl-->queryDiagRecordByDoctorId, doctorId:{}, pageRequest:{}", doctorId, JsonUtil.toJSONString(pageRequest));
        if (doctorId == null || pageRequest == null) {
            return null;
        }
        try {
            JsfResult<Pagination<SensitiveDiagDTO>> response = sensitiveDiagInfoExport.getSensitiveDiagListByDoctorId(doctorId, pageRequest);
            log.info("SensitiveDiagInfoRpcImpl-->queryDiagRecordByDoctorId, response:{}", JsonUtil.toJSONString(response));
            if(response == null || !DefaultErrorCode.SUCCESS.getCode().equals(response.getCode())){
                log.error("SensitiveDiagInfoRpcImpl-->queryDiagRecordByDoctorId,resultcode error");
                return null;
            }
            return response.getData();
        } catch (Throwable t) {
            log.error("SensitiveDiagInfoRpcImpl-->queryDiagRecordByDoctorId, error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    /**
     * 查询问诊单SEO网站地图信息
     * @param queryDiagSeoMapParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SensitiveDiagInfoRpcImpl.queryDiagSEOMap", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<DiagSeoMapDTO> queryDiagSEOMap(QueryDiagSeoMapParam queryDiagSeoMapParam) {
        log.info("SensitiveDiagInfoRpcImpl-->queryDiagSEOMap,  queryDiagSeoMapParam:{}",  JsonUtil.toJSONString(queryDiagSeoMapParam));
        if (queryDiagSeoMapParam == null) {
            return null;
        }
        try {
            JsfResult<Pagination<DiagSeoMapDTO>> response = sensitiveDiagInfoExport.queryDiagSEOMap(queryDiagSeoMapParam);
            log.info("SensitiveDiagInfoRpcImpl-->queryDiagSEOMap, response:{}", JsonUtil.toJSONString(response));
            if(response == null || !DefaultErrorCode.SUCCESS.getCode().equals(response.getCode())){
                log.error("SensitiveDiagInfoRpcImpl-->queryDiagSEOMap,resultcode error");
                return null;
            }
            return response.getData();
        } catch (Throwable t) {
            log.error("SensitiveDiagInfoRpcImpl-->queryDiagSEOMap, error", t);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
