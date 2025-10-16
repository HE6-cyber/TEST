package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserVideoServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.VideoDiagNewUserDataDTO;
import com.jd.newnethp.diag.review.center.export.service.NewUserVideoDiagServiceExport;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 根据用户PIN查询是否是下过视频单
 *
 * @author liuxiaoye9
 */
@Slf4j
@Service
public class NewUserVideoServiceExportRpcImpl implements NewUserVideoServiceExportRpc {

    /**
     * 根据用户PIN查询是否是下过视频单
     */
    @Autowired
    private NewUserVideoDiagServiceExport newUserVideoDiagServiceExport;

    /**
     * 根据用户PIN查询是否下过视频单。
     * @param videoDiagNewUserDataDTO 包含用户PIN的数据传输对象。
     * @return 如果查询成功，返回包含查询结果的数据传输对象；否则返回null。
     */
    @Override
    @JProfiler(jKey = "front.rpc.NewUserVideoServiceExportRpcImpl.queryVideoDiagInfoByUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public VideoDiagNewUserDataDTO queryVideoDiagInfoByUserPin(VideoDiagNewUserDataDTO videoDiagNewUserDataDTO) {
        try {
            log.info("NewUserVideoServiceExportRpcImpl->queryVideoDiagInfoByUserPin->videoDiagNewUserDataDTO={}", JsonUtil.toJSONString(videoDiagNewUserDataDTO));
            Result<VideoDiagNewUserDataDTO> result = newUserVideoDiagServiceExport.queryVideoDiagInfoByUserPin(videoDiagNewUserDataDTO);
            log.info("NewUserVideoServiceExportRpcImpl->queryVideoDiagInfoByUserPin->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("NewUserVideoServiceExportRpcImpl->queryVideoDiagInfoByUserPin->error=", e);
            Profiler.businessAlarm("front.rpc.NewUserVideoServiceExportRpcImpl.queryVideoDiagInfoByUserPin", String.format("根据用户PIN查询是否是下过视频单异常!!，logId=%s，param=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(videoDiagNewUserDataDTO)));
        }
        return null;
    }

}
