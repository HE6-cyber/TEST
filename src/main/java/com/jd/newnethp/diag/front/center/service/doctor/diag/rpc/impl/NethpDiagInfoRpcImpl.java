package com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.doctor.center.export.core.dto.DiagOptionDTO;
import com.jd.newnethp.diag.doctor.center.export.core.service.diag.NhdNethpDiagInfoExport;
import com.jd.newnethp.diag.export.doctor.dto.DoctorDiagNumInfoDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorStatusInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.color.UserBaseInfoColorExport;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.newnethp.trade.center.identify.export.service.DoctorPatientExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import javax.annotation.Resource;

import java.util.List;

/**
 * 问诊服务rpcimpl
 *
 * @author xuheng
 * @date 2019-12-03 10:28
 */
@Service
public class NethpDiagInfoRpcImpl implements NethpDiagInfoRpc {
    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private NhdNethpDiagInfoExport nhdNethpDiagInfoExport;

    @Autowired
    private UserBaseInfoColorExport userBaseInfoColorExport;

    @Autowired
    private DoctorPatientExport doctorPatientExport;
    /**
     * 根据医生pin和租户code查询问诊数量统计
     *
     * @param doctorPin
     * @param tenantType
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.NethpDiagInfoRpcImpl.getDiagNumForTenantType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorDiagNumInfoDTO getDiagNumForTenantType(String doctorPin, String tenantType) {
        logger.info("NethpDiagInfoRpcImpl->getDiagNumForTenantType,入参pin={},tenantType={}", doctorPin, tenantType);
        Result<DoctorDiagNumInfoDTO> result = nhdNethpDiagInfoExport.getDiagNumForTenantType(ClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.impl.NethpDiagInfoRpcImpl.getDiagNumForTenantType"), doctorPin, tenantType);
        logger.info("pin={},NethpDiagInfoRpcImpl->getDiagNumForTenantType结果jsfResult={}", doctorPin, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }

    /**
     * 根据pin查询用户手机号
     *
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.NethpDiagInfoRpcImpl.getMobileByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getMobileByPin(String pin) {
        //根据pin获取手机号
        logger.info("NethpDiagInfoRpcImpl->getMobileByPin,入参pin={}", pin);
        Result<String> result = userBaseInfoColorExport.getMobileByPin(RxClientUtil.getRxClientDTO("newnethp-diag-front-center.NethpDiagInfoRpcImpl.getMobileByPin"), pin);
        //logger.info("pin={},NethpDiagInfoRpcImpl->getMobileByPin结果jsfResult={}", pin, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }

    /**
     * 医生端问诊列表筛选项
     *
     * @param tenantType
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.NethpDiagInfoRpcImpl.listDiagOptions", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagOptionDTO> listDiagOptions(String tenantType) {
        logger.info("NethpDiagInfoRpcImpl->listDiagOptions,入参tenantType={}", tenantType);
        Result<List<DiagOptionDTO>> result = nhdNethpDiagInfoExport.listDiagOptions(ClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.impl.NethpDiagInfoRpcImpl.listDiagOptions"), tenantType);
        logger.info("pin={},NethpDiagInfoRpcImpl->listDiagOptions,结果jsfResult={}", JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }
}
