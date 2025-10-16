package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Sets;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.health.management.platform.employee.export.dto.terse.UserServicePackageStandardDTO;
import com.jd.health.management.platform.employee.export.param.terse.QueryUserServicePackageParam;
import com.jd.health.management.platform.employee.export.service.UserServicePackageStandardExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.VenderInfoDTO;
import com.jd.newnethp.diag.review.center.export.service.OrderRightsExport;
import com.jd.newnethp.diag.review.center.export.service.RightsInfoExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Set;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/10/25 00:48
 */
@Service
public class RightsInfoExportRpcImpl implements RightsInfoExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private RightsInfoExport rightsInfoExport;

    @Resource
    private OrderRightsExport orderRightsExport;

    @Autowired
    private UserServicePackageStandardExportService userServicePackageStandardExportService;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "rpc.review.RightsInfoExportRpcImpl.isApplyServicePackageByConfigSucc", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isApplyServicePackageByConfigSucc(Long servicePackId, String userPin) {
        try {
            RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
            logger.info("RightsInfoExportRpcImpl#isApplyServicePackageByConfigSucc -> 入参 rxClientDTO={},servicePackId={}, userPin={}", JsonUtil.toJSONString(rxClientDTO), servicePackId, userPin);
            Result<Boolean> result = rightsInfoExport.isApplyServicePackageByConfigSucc(rxClientDTO, servicePackId,userPin);
            logger.info("MyRightsServiceImpl#isApplyServicePackageByConfigSucc -> 返回 result={}", JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("RightsInfoExportRpcImpl#isApplyServicePackageByConfigSucc exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsInfoExport.isApplyServicePackageByConfigSucc exception");
        }

        return false;
    }

    @Override
    @JProfiler(jKey = "rpc.review.RightsInfoExportRpcImpl.receiveVenderMemberServicePackNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean receiveVenderMemberServicePackNew(String userPin, Long servicePackId, Long venderId, String type) {
        try {
            RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
            logger.info("RightsInfoExportRpcImpl#receiveVenderMemberServicePackNew -> 入参 rxClientDTO={},servicePackId={}, userPin={}, type={}", JsonUtil.toJSONString(rxClientDTO), servicePackId, userPin,type);
            Result<Boolean> result = rightsInfoExport.receiveVenderMemberServicePackNew(rxClientDTO, venderId, servicePackId, userPin,type);
            logger.info("MyRightsServiceImpl#receiveVenderMemberServicePackNew -> 返回 result={}", JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("RightsInfoExportRpcImpl#receiveVenderMemberServicePackNew exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsInfoExport.receiveVenderMemberServicePackNew exception");
        }

        return false;
    }

    @Override
    @JProfiler(jKey = "rpc.review.RightsInfoExportRpcImpl.getVenderInfoByServicePackId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public VenderInfoDTO getVenderInfoByServicePackId(Long servicePackId) {
        try {
            RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
            logger.info("RightsInfoExportRpcImpl#getVenderInfoByServicePackId -> 入参 rxClientDTO={},servicePackId={}", JsonUtil.toJSONString(rxClientDTO), servicePackId);
            Result<VenderInfoDTO> result = rightsInfoExport.getVenderInfoByServicePackId(rxClientDTO, servicePackId);
            logger.info("MyRightsServiceImpl#getVenderInfoByServicePackId -> 返回 result={}", JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("RightsInfoExportRpcImpl#getVenderInfoByServicePackId exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsInfoExport.getVenderInfoByServicePackId exception");
        }
        return null;
    }

    /**
     * 判断用户是否新人
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.review.RightsInfoExportRpcImpl.isNewUser", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isNewUser(String userPin) {
        try {
            String whiteListStr = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.NEW_USER_WHITE_LIST,"[]");
            Set<String> whiteList = JsonUtil.parseObject(whiteListStr,new TypeReference<Set<String>>(){});
            if(whiteList.contains(userPin)){
                return true;
            }
            RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
            logger.info("RightsInfoExportRpcImpl#isNewUser -> 入参 rxClientDTO={}, userPin={}", JsonUtil.toJSONString(rxClientDTO), userPin);
            Result<Boolean> result = orderRightsExport.isNewUser(rxClientDTO, userPin);
            logger.info("MyRightsServiceImpl#isNewUser -> 返回 result={}", JsonUtil.toJSONString(result));
            if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
                return result.getData();
            }
        }catch (Exception e){
            logger.error("RightsInfoExportRpcImpl#isNewUser exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call rightsInfoExport.isNewUser exception");
        }
        return false;
    }

    /**
     * 查询单个用户服务包详情
     *
     * @param userPin          用户pin
     * @param servicePackageId 服务包ID
     * @return
     */
    @Override
    @JProfiler(jKey = "RightsInfoExportRpcImpl.queryStandardUserServicePackageInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserServicePackageStandardDTO queryStandardUserServicePackageInfo(String userPin, Long servicePackageId) {

        try {
            logger.info(
                    "RightsInfoExportRpcImpl -> queryStandardUserServicePackageInfo -> 入参 userPin={}, servicePackageId={}",
                    userPin, servicePackageId);

            QueryUserServicePackageParam param = new QueryUserServicePackageParam();
            param.setUserPin(userPin);
            param.setRecordId(servicePackageId);
            JsfResult<UserServicePackageStandardDTO> jsfResult = userServicePackageStandardExportService
                    .queryStandardUserServicePackageInfo(param);

            logger.info(
                    "RightsInfoExportRpcImpl -> queryStandardUserServicePackageInfo -> result |  jsfResult={}",
                    JsonUtil.toJSONString(jsfResult));

            if (jsfResult == null || jsfResult.getData() == null) {
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return jsfResult.getData();

        } catch (Exception e) {
            logger.error("RightsInfoExportRpcImpl -> queryStandardUserServicePackageInfo | error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    /**
     * 兑换真实plus权益
     *
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "RightsInfoExportRpcImpl.exchangeRealPlusRight", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserServicePackageDTO exchangeRealPlusRight(String userPin) {
        logger.info("RightsInfoExportRpcImpl->exchangeRealPlusRight->入参 userPin={}", userPin);

        JsfResult<UserServicePackageDTO> jsfResult = userServicePackageStandardExportService.exchangeRealPlusRight(userPin);

        logger.info("RightsInfoExportRpcImpl->exchangeRealPlusRight->result |  jsfResult={}", JsonUtil.toJSONString(jsfResult));

        if (jsfResult == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

        if (!jsfResult.isSuccess()) {
            throw BusinessException.asBusinessException(new ErrorCode() {
                @Override
                public String getCode() {
                    return jsfResult.getCode();
                }

                @Override
                public String getDescription() {
                    return jsfResult.getMsg();
                }
            });
        }

        return jsfResult.getData();
    }

}
