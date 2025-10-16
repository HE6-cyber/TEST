package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.common.JsfClientInfo;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.jd.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.param.*;
import com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService;
import com.jd.nethp.rx.doctor.export.service.app.RxQueryServiceExport;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/28 21:31
 */
@Service
public class RxCenterDoctorExportServiceRpcImpl implements RxCenterDoctorExportServiceRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private RxCenterDoctorExportService rxCenterDoctorExportService;
    @Autowired
    private RxQueryServiceExport rxQueryServiceExport;

    @Override
    @JProfiler(jKey = "rpc.doctor.RxCenterDoctorExportServiceRpcImpl.applyOpenRxEnable", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean applyOpenRxEnable(String doctorPin, Long patientId) {
        logger.info("RxCenterDoctorExportServiceRpcImpl-->applyOpenRxEnable doctorPin:{},patientId:{}",doctorPin,patientId);
        JsfResult<Boolean> result = rxCenterDoctorExportService.applyOpenRxEnable(doctorPin, patientId);
        logger.info("RxCenterDoctorExportServiceRpcImpl-->applyOpenRxEnable result:{}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return false;

    }

    @Override
    @JProfiler(jKey = "rpc.doctor.RxCenterDoctorExportServiceRpcImpl.findRxInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<RxDetailDTO> findRxInfoByDiagId(RxQueryParam qeQueryParam) {
        logger.info("RxCenterDoctorExportServiceRpcImpl-->findRxInfoByDiagId qeQueryParam:{}", JsonUtil.toJSONString(qeQueryParam));
        JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), "findRxInfoByDiagId", "");
        JsfResult<List<RxDetailDTO>> result = rxCenterDoctorExportService.findRxInfoByDiagId(qeQueryParam, jsfClientInfo);
        logger.info("RxCenterDoctorExportServiceRpcImpl-->findRxInfoByDiagId result:{}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;

    }


    /**
     * 根据问诊单id获取处方信息列表
     * @param qeQueryParam 问诊单ID查询参数
     * @return 处方详情DTO列表
     * @throws Throwable 可能抛出异常
     */
    @Override
    @JProfiler(jKey = "rpc.doctor.RxCenterDoctorExportServiceRpcImpl.newFindRxInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<RxDetailDTO> newFindRxInfoByDiagId(RxQueryParam qeQueryParam) {
        logger.info("RxCenterDoctorExportServiceRpcImpl-->newFindRxInfoByDiagId qeQueryParam:{}", JsonUtil.toJSONString(qeQueryParam));
        try{
            JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.JDOS_APP_NAME, IpUtil.getInet4AddressNoException(), "findRxInfoByDiagId", "");
            JsfResult<List<RxDetailDTO>> result = rxCenterDoctorExportService.findRxInfoByDiagId(qeQueryParam, jsfClientInfo);
            logger.info("RxCenterDoctorExportServiceRpcImpl-->newFindRxInfoByDiagId result:{}", JsonUtil.toJSONString(result));

            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
            return null;
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl-->newFindRxInfoByDiagId,系统异常.", e);
            return null;
        }
    }

    @Override
    @JProfiler(jKey = "rpc.doctor.RxCenterDoctorExportServiceRpcImpl.findRxInfoListByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<com.jd.nethp.rx.doctor.export.dto.RxInfoDTO> findRxInfoListByDiagId(Long diagId, String doctorPin) {
        try {
            logger.info("RxCenterDoctorExportServiceRpcImpl-->findRxInfoListByDiagId diagId:{},doctorPin:{}",diagId,doctorPin);
            JsfResult<List<com.jd.nethp.rx.doctor.export.dto.RxInfoDTO>> result = rxCenterDoctorExportService.findRxInfoListByDiagId(diagId, doctorPin);
            logger.info("RxCenterDoctorExportServiceRpcImpl-->findRxInfoListByDiagId result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl-->findRxInfoListByDiagId,系统异常.", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "rpc.rx.RxCenterDoctorExportServiceRpcImpl.findRxDetailByRxId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RxInfoDTO findRxDetailByRxId(QueryRxInfoParam queryRxInfoParam) {
        try {
            JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), "findRxDetailByRxId", "");
            logger.info("RxCenterDoctorExportServiceRpcImpl->findRxDetailByRxId,queryRxInfoParam:{}", JsonUtil.toJSONString(queryRxInfoParam));
            JsfResult<RxInfoDTO> rxDetailResult = rxQueryServiceExport.queryRxDetailByRxId(queryRxInfoParam, jsfClientInfo);
            logger.info("RxCenterDoctorExportServiceRpcImpl->findRxDetailByRxId, rxDetailResult:{}", JsonUtil.toJSONString(rxDetailResult));
            if (null != rxDetailResult && rxDetailResult.isSuccess()) {
                return rxDetailResult.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl-->findRxDetailByRxId,系统异常.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.RxCenterDoctorExportServiceRpcImpl.listRxInfoByParentRxId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<RxDetailDTO> listRxInfoByParentRxId(Long rxId) {
        try {
            JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), "findRxDetailByRxId", "");
            logger.info("RxCenterDoctorExportServiceRpcImpl->listRxInfoByParentRxId,rxId:{}", rxId);
            JsfResult<List<RxDetailDTO>> listJsfResult = rxCenterDoctorExportService.listRxInfoByParentRxId(rxId, null);
            logger.info("RxCenterDoctorExportServiceRpcImpl->listRxInfoByParentRxId, listJsfResult:{}", JsonUtil.toJSONString(listJsfResult));
            if (null != listJsfResult && listJsfResult.isSuccess()) {
                return listJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl-->listRxInfoByParentRxId,系统异常.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.RxCenterDoctorExportServiceRpcImpl.listRxInfoByRxId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<RxDetailDTO> listRxInfoByRxId(RxInfoParam rxInfoParam) {
        try {
            JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), "listRxInfoByRxId", "");
            logger.info("RxCenterDoctorExportServiceRpcImpl->listRxInfoByRxId,rxId:{},rxInfoParam={}", rxInfoParam.getRxId(), JsonUtil.toJSONString(rxInfoParam));
            JsfResult<List<RxDetailDTO>> listJsfResult = rxCenterDoctorExportService.listRxInfoByRxId(rxInfoParam, jsfClientInfo);
            logger.info("RxCenterDoctorExportServiceRpcImpl->listRxInfoByRxId, listJsfResult:{}", JsonUtil.toJSONString(listJsfResult));
            if (null != listJsfResult && listJsfResult.isSuccess()) {
                return listJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl-->listRxInfoByParentRxId,系统异常.", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.RxCenterDoctorExportServiceRpcImpl.findRxInfoByRxId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public com.jd.nethp.rx.doctor.export.dto.RxInfoDTO findRxInfoByRxId (Long rxId) {
        try {
            logger.info("RxCenterDoctorExportServiceRpcImpl->findRxInfoByRxId->rxId={}", rxId);
            JsfResult<com.jd.nethp.rx.doctor.export.dto.RxInfoDTO> result = rxCenterDoctorExportService.findRxInfoByRxId(rxId, null);
            logger.info("RxCenterDoctorExportServiceRpcImpl->findRxInfoByRxId->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl-->findRxInfoByRxId,系统异常=", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.RxCenterDoctorExportServiceRpcImpl.pageSupport", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object pageSupport (PageSupportParam pageSupportParam) {
        try {
            logger.info("RxCenterDoctorExportServiceRpcImpl->pageSupport->pageSupportParam={}", JsonUtil.toJSONString(pageSupportParam));
            JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), "pageSupport", "");
            JsfResult<Object> result = rxQueryServiceExport.pageSupport(pageSupportParam, jsfClientInfo);
            logger.info("RxCenterDoctorExportServiceRpcImpl->pageSupport->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl-->pageSupport,系统异常=", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.rx.RxCenterDoctorExportServiceRpcImpl.querySaveRxInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean querySaveRxInfoByDiagId(QuerySaveRxParam querySaveRxParam) {
        logger.info("RxCenterDoctorExportServiceRpcImpl#querySaveRxInfoByDiagId -> querySaveRxParam={}", JsonUtil.toJSONString(querySaveRxParam));
        if (Objects.isNull(querySaveRxParam) || Objects.isNull(querySaveRxParam.getDiagId()) || StringUtil.isBlank(querySaveRxParam.getDoctorPin())) {
            logger.info("RxCenterDoctorExportServiceRpcImpl#querySaveRxInfoByDiagId -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfClientInfo jsfClientInfo = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), "querySaveRxInfoByDiagId", "");
            JsfResult<Boolean> result = rxQueryServiceExport.querySaveRxInfoByDiagId(querySaveRxParam, jsfClientInfo);
            logger.info("RxCenterDoctorExportServiceRpcImpl#querySaveRxInfoByDiagId -> result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("RxCenterDoctorExportServiceRpcImpl#querySaveRxInfoByDiagId -> has error", e);
        }
        return null;
    }

}
