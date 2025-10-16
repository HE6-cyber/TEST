package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.annotation.LogAndUmp;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenItemConfigClientRpc;
import com.jd.newnethp.diag.review.center.export.dto.ScreenItemQueryParam;
import com.jd.newnethp.diag.review.center.export.dto.ScreenItemUpdateParam;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenItemDTO;
import com.jd.newnethp.diag.review.center.export.service.screen.ScreenItemConfigClientExport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 流程基础信息和配置信息rpc
 *
 * @author zhangzhuo11
 * @date 2025/6/5 16:02
 */
@Slf4j
@Service
public class ScreenItemConfigClientRpcImpl implements ScreenItemConfigClientRpc {

    @Resource
    private ScreenItemConfigClientExport screenItemConfigClientExport;

    @Override
    @LogAndUmp(jKey = "ScreenItemConfigClientRpc.saveScreenItem")
    public ScreenItemDTO saveScreenItem(ScreenItemUpdateParam param) {
        try {
            log.info("ScreenItemConfigClientRpc.saveScreenItem parma={}",JsonUtil.toJSONString(param));
            JsfResult<ScreenItemDTO> jsfResult = screenItemConfigClientExport.saveScreenItem(param);
            log.info("ScreenItemConfigClientRpc.saveScreenItem.jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return null;
            }
            return jsfResult.getData();
        }catch (Exception e){
            log.error("ScreenItemConfigClientRpc.saveScreenItem error",e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    @Override
    @LogAndUmp(jKey = "ScreenItemConfigClientRpc.queryScreenItemByItemId")
    public ScreenItemDTO queryScreenItemByItemId(ScreenItemQueryParam param) {
        try {
            log.info("ScreenItemConfigClientRpc.queryScreenItemByItemId parma={}",JsonUtil.toJSONString(param));
            JsfResult<ScreenItemDTO> jsfResult = screenItemConfigClientExport.queryScreenItemByItemId(param);
            log.info("ScreenItemConfigClientRpc.queryScreenItemByItemId.jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return null;
            }
            return jsfResult.getData();
        }catch (Exception e){
            log.error("ScreenItemConfigClientRpc.queryScreenItemByItemId error",e);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }
}
