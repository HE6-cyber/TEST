package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.service.RightsPackageExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 发追问包接口
 * author zhangshaodi
 *
 * @date 2021/9/23 19:07
 */
@Service
public class RightsPackageExportRpcImpl implements RightsPackageExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private RightsPackageExport rightsPackageExport;
    @Override
    @JProfiler(jKey = "rpc.review.RightsPackageExportRpcImpl.addFollowUpPackage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long addFollowUpPackage(RightsPackageDTO rightsPackageDTO) {
        try {
            logger.info("RightsPackageExportRpcImpl-->addFollowUpPackage rightsPackageDTO={}", JsonUtil.toJSONString(rightsPackageDTO));
            Result<Long> result = rightsPackageExport.addFollowUpPackage(RxClientUtil.getRxClientDTO(null), rightsPackageDTO);
            logger.info("RightsPackageExportRpcImpl-->addFollowUpPackage result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("RightsPackageExportRpcImpl-->addFollowUpPackage exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsPackageExport.addFollowUpPackage exception");
        }

        return 0L;
    }

    @Override
    @JProfiler(jKey = "rpc.review.RightsPackageExportRpcImpl.getFollowUpPackageRestInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public FollowUpPackageDTO getFollowUpPackageRestInfo(RightsPackageDTO rightsPackageDTO) {
        try {
            logger.info("RightsPackageExportRpcImpl-->getFollowUpPackageRestInfo rightsPackageDTO={}", JsonUtil.toJSONString(rightsPackageDTO));
            Result<FollowUpPackageDTO> result = rightsPackageExport.getFollowUpPackageRestInfo(RxClientUtil.getRxClientDTO(null), rightsPackageDTO);
            logger.info("RightsPackageExportRpcImpl-->getFollowUpPackageRestInfo result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("RightsPackageExportRpcImpl-->getFollowUpPackageRestInfo exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsPackageExport.getFollowUpPackageRestInfo exception");
        }

        return null;
    }

    /**
     * 批量查询追问包
     *
     * @param sids
     * @param tenantType
     * @return
     */
    @Override
    public List<RightsPackageDTO> getFollowUpPackageBatch(List<String> sids, String tenantType) {
        try {
            logger.info("RightsPackageExportRpcImpl-->getFollowUpPackageBatch sids={},tenantType={}", JsonUtil.toJSONString(sids),tenantType);
            Result<List<RightsPackageDTO>> result = rightsPackageExport.getFollowUpPackageBatch(RxClientUtil.getRxClientDTO(null),sids, tenantType);
            logger.info("RightsPackageExportRpcImpl-->getFollowUpPackageBatch result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("RightsPackageExportRpcImpl-->getFollowUpPackageBatch exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsPackageExport.getFollowUpPackageBatch exception");
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.review.RightsPackageExportRpcImpl.delAppointFollowUpPackage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean delAppointFollowUpPackage(RightsPackageDTO rightsPackageDTO) {
        try {
            logger.info("RightsPackageExportRpcImpl-->delAppointFollowUpPackage rightsPackageDTO={}", JsonUtil.toJSONString(rightsPackageDTO));
            Result<Boolean> result = rightsPackageExport.delAppointFollowUpPackage(RxClientUtil.getRxClientDTO(null), rightsPackageDTO);
            logger.info("RightsPackageExportRpcImpl-->delAppointFollowUpPackage result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("RightsPackageExportRpcImpl-->delAppointFollowUpPackage exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsPackageExport.delAppointFollowUpPackage exception");
        }
        return false;
    }
}
