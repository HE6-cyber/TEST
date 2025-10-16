package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.service.UserOperateMarkExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/28 14:19
 */
@Service
public class UserOperateMarkExportRpcImpl implements UserOperateMarkExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private UserOperateMarkExport userOperateMarkExport;

    @Resource
    private DuccUtil duccUtil;
    @Override
    @JProfiler(jKey = "rpc.review.UserOperateMarkExportRpcImpl.isRead", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isRead(UserOperateMarkDTO userOperateMarkDTO) {
        // 按标记类型加监控
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpCustomKeyConstant.RPC_USER_OPRATE_MARK_IS_READ_PREFIX+userOperateMarkDTO.getOperateType());
        try {
            logger.info("UserOperateMarkExportRpcImpl-->isRead userOperateMarkDTO={}", JsonUtil.toJSONString(userOperateMarkDTO));
            Result<Boolean> readResult = userOperateMarkExport.isRead(userOperateMarkDTO);
            logger.info("UserOperateMarkExportRpcImpl-->isRead readResult={}", JsonUtil.toJSONString(readResult));
            if (readResult != null && BusinessErrorCode.SUCCESS.getCode().equals(readResult.getCode()) && readResult.getData() != null) {
                return readResult.getData();
            }
        } catch (Exception e) {
            logger.error("UserOperateMarkExportRpcImpl-->isRead exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call userOperateMarkExport.isRead exception");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "rpc.review.UserOperateMarkExportRpcImpl.isReadBatch", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long,Boolean> isReadBatch(List<UserOperateMarkDTO> userOperateMarkDTOList) {
        try {
            logger.info("UserOperateMarkExportRpcImpl-->isReadBatch userOperateMarkDTOList={}", JsonUtil.toJSONString(userOperateMarkDTOList));
            Result<Map<Long,Boolean>> readResult = userOperateMarkExport.isReadBatch(userOperateMarkDTOList);
            logger.info("UserOperateMarkExportRpcImpl-->isReadBatch readResult={}", JsonUtil.toJSONString(readResult));
            if (readResult != null && BusinessErrorCode.SUCCESS.getCode().equals(readResult.getCode()) && readResult.getData() != null) {
                return readResult.getData();
            }
        } catch (Exception e) {
            logger.error("UserOperateMarkExportRpcImpl-->isRead exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call userOperateMarkExport.isRead exception");
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.review.UserOperateMarkExportRpcImpl.markRead", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean markRead(UserOperateMarkDTO userOperateMarkDTO) {
        // 按标记类型加监控
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpCustomKeyConstant.RPC_USER_OPRATE_MARK_MERK_READ_PREFIX+userOperateMarkDTO.getOperateType());
        try {
            logger.info("UserOperateMarkExportRpcImpl-->markRead userOperateMarkDTO={}", JsonUtil.toJSONString(userOperateMarkDTO));
            Result<Boolean> markResult = userOperateMarkExport.markRead(userOperateMarkDTO);
            logger.info("UserOperateMarkExportRpcImpl-->markRead markResult={}", JsonUtil.toJSONString(markResult));
            if (markResult != null && BusinessErrorCode.SUCCESS.getCode().equals(markResult.getCode()) && markResult.getData() != null) {
                return markResult.getData();
            }
        } catch (Exception e) {
            logger.error("UserOperateMarkExportRpcImpl-->markRead exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call userOperateMarkExport.markRead exception");

        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return false;
    }

    /**
     * 用户标记详情
     * @param userOperateMarkDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.review.UserOperateMarkExportRpcImpl.operateDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserOperateMarkDTO operateDetail(UserOperateMarkDTO userOperateMarkDTO) {
        try {
            String whiteListStr = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.NEW_USER_COUPON_NOT_MARK_WHITE_LIST,"{\"a\":[]}");
            Map<String, Set<String>> whiteList = JsonUtil.parseObject(whiteListStr, new TypeReference<Map<String, Set<String>>>() {});
            if(MapUtils.isNotEmpty(whiteList)){
                Set<String> whitePins = whiteList.get(userOperateMarkDTO.getOperateType().toString());
                if(CollectionUtil.isNotEmpty(whitePins) && whitePins.contains(userOperateMarkDTO.getPin())){
                    // 表示未被标记过
                    return null;
                }
            }
            logger.info("UserOperateMarkExportRpcImpl-->operateDetail userOperateMarkDTO={}", JsonUtil.toJSONString(userOperateMarkDTO));
            Result<UserOperateMarkDTO> markResult = userOperateMarkExport.operateDetail(userOperateMarkDTO);
            logger.info("UserOperateMarkExportRpcImpl-->operateDetail markResult={}", JsonUtil.toJSONString(markResult));
            if (markResult != null && BusinessErrorCode.SUCCESS.getCode().equals(markResult.getCode()) && markResult.getData() != null) {
                return markResult.getData();
            }
        } catch (Exception e) {
            logger.error("UserOperateMarkExportRpcImpl-->operateDetail exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call userOperateMarkExport.markRead exception");
        }
        return null;
    }
}
