package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorPracticeAchievementClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.FictitiousDoctorClientParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/12 14:05
 */
@Service
public class DoctorInfoSearchExportClientRpcImpl implements DoctorInfoSearchExportClientRpc {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;

    @Override
    @JProfiler(jKey = "com.jdh.nethp.doctor.base.client.service.doctor.doctorInfoSearchExportClient.queryDoctorBaseInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorBaseInfoClientDTO queryDoctorBaseInfo(DoctorDetailClientParam clientParam) {
        try {
            logger.info("DoctorInfoSearchExportClientRpcImpl#queryDoctorBaseInfo ->clientParam={}", JsonUtil.toJSONString(clientParam));
            JsfResult<DoctorBaseInfoClientDTO> jsfResult = doctorInfoSearchExportClient.queryDoctorBaseInfo(clientParam, new NhpClientInfo());
            logger.info("DoctorInfoSearchExportClientRpcImpl#queryDoctorBaseInfo -> 返回 result={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                logger.info("MainSiteRemoteServiceImpl#queryDoctorBaseInfo result={}", JsonUtil.toJSONString(jsfResult));
                return jsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("MainSiteRemoteServiceImpl#queryDoctorBaseInfo -> has error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "front-center.DoctorInfoSearchExportClientRpcImpl.queryDoctorInfoByDocId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailClientDTO queryDoctorInfoByDocId(DoctorDetailClientParam param) {
        try {
            logger.info("DoctorInfoSearchExportClientRpcImpl#queryDoctorInfoByDocId ->param={}", JsonUtil.toJSONString(param));
            JsfResult<DoctorInfoDetailClientDTO> jsfResult = doctorInfoSearchExportClient.queryDoctorInfoByDocId(param, new NhpClientInfo());
            logger.info("DoctorInfoSearchExportClientRpcImpl#queryDoctorInfoByDocId -> 返回 result={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                logger.info("MainSiteRemoteServiceImpl#queryDoctorInfoByDocId result={}", JsonUtil.toJSONString(jsfResult));
                return jsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("MainSiteRemoteServiceImpl#queryDoctorInfoByDocId -> has error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "front-center.DoctorInfoSearchExportClientRpcImpl.queryFictitiousDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailClientDTO queryFictitiousDoctor(Integer fictitiousType, String tenantId) {
        FictitiousDoctorClientParam param = new FictitiousDoctorClientParam();
        param.setFictitiousType(fictitiousType);
        param.setTenantId(tenantId);
        logger.info("DoctorInfoSearchExportClientRpcImpl -> queryFictitiousDoctor, param = {}", JsonUtil.toJSONString(param));
        JsfResult<DoctorInfoDetailClientDTO> jsfResult = doctorInfoSearchExportClient.queryFictitiousDoctor(param, new NhpClientInfo());
        logger.info("DoctorInfoSearchExportClientRpcImpl -> queryFictitiousDoctor, jsfResult = {}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) || jsfResult.getData() == null) {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return jsfResult.getData();
    }

    @Override
    @JProfiler(jKey = "front-center.DoctorInfoSearchExportClientRpcImpl.queryDoctorPracticeAchievement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorPracticeAchievementClientDTO> queryDoctorPracticeAchievement(DoctorDetailClientParam doctorDetailClientParam) {
        logger.info("DoctorInfoSearchExportClientRpcImpl -> queryDoctorPracticeAchievement, param = {}", JsonUtil.toJSONString(doctorDetailClientParam));
        JsfResult<List<DoctorPracticeAchievementClientDTO>> jsfResult = doctorInfoSearchExportClient.queryDoctorPracticeAchievement(doctorDetailClientParam, new NhpClientInfo());
        logger.info("DoctorInfoSearchExportClientRpcImpl -> queryDoctorPracticeAchievement, jsfResult = {}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) || jsfResult.getData() == null) {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return jsfResult.getData();
    }
}
