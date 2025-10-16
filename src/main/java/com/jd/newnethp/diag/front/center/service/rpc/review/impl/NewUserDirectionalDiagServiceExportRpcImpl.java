package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserDirectionalDiagServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.DirectionalDiagNewUserDataDTO;
import com.jd.newnethp.diag.review.center.export.service.NewUserDirectionalDiagServiceExport;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 根据用户PIN查询是否是下过人医付费定向单或者诊后报道单
 *
 * @author liuxiaoye9
 */
@Slf4j
@Service
public class NewUserDirectionalDiagServiceExportRpcImpl implements NewUserDirectionalDiagServiceExportRpc {

    /**
     * 根据用户PIN查询是否是下过人医付费定向单或者诊后报道单
     */
    @Autowired
    private NewUserDirectionalDiagServiceExport newUserDirectionalDiagServiceExport;

    /**
     * 根据用户PIN查询是否下过人医付费定向单或者诊后报道单
     * @param directionalDiagNewUserDataDTO 包含用户PIN的数据传输对象。
     * @return 如果查询成功，返回包含查询结果的数据传输对象；否则返回null。
     */
    @Override
    @JProfiler(jKey = "front.rpc.NewUserDirectionalDiagServiceExportRpcImpl.queryDirectionalDiagInfoByUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DirectionalDiagNewUserDataDTO queryDirectionalDiagInfoByUserPin(DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO) {
        try {
            log.info("NewUserDirectionalDiagServiceExportRpcImpl->queryDirectionalDiagInfoByUserPin->directionalDiagNewUserDataDTO={}", JsonUtil.toJSONString(directionalDiagNewUserDataDTO));
            Result<DirectionalDiagNewUserDataDTO> result = newUserDirectionalDiagServiceExport.queryDirectionalDiagInfoByUserPin(directionalDiagNewUserDataDTO);
            log.info("NewUserDirectionalDiagServiceExportRpcImpl->queryDirectionalDiagInfoByUserPin->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("NewUserDirectionalDiagServiceExportRpcImpl->queryDirectionalDiagInfoByUserPin->error=", e);
            Profiler.businessAlarm("front.rpc.NewUserDirectionalDiagServiceExportRpcImpl.queryDirectionalDiagInfoByUserPin", String.format("根据用户PIN查询是否是下过人医付费定向单或者诊后报道单异常!!，logId=%s，param=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(directionalDiagNewUserDataDTO)));
        }
        // 兜底数据
        DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO1 = new DirectionalDiagNewUserDataDTO();
        directionalDiagNewUserDataDTO1.setDiagId(999999999999999L);
        return directionalDiagNewUserDataDTO1;
    }


    /**
     * 根据用户PIN和时间范围查询用户下的定向闻着数据
     * @param directionalDiagNewUserDataDTO 包含用户PIN的数据传输对象。
     * @return 如果查询成功，返回包含查询结果的数据传输对象；否则返回null。
     */
    @Override
    @JProfiler(jKey = "front.rpc.NewUserDirectionalDiagServiceExportRpcImpl.queryPreDirectionalDiagListByUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DirectionalDiagNewUserDataDTO> queryPreDirectionalDiagListByUserPin(DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO) {
        try {
            log.info("NewUserDirectionalDiagServiceExportRpcImpl->queryPreDirectionalDiagListByUserPin->directionalDiagNewUserDataDTO={}", JsonUtil.toJSONString(directionalDiagNewUserDataDTO));
            Result<List<DirectionalDiagNewUserDataDTO>> result = newUserDirectionalDiagServiceExport.queryPreDirectionalDiagListByUserPin(directionalDiagNewUserDataDTO);
            log.info("NewUserDirectionalDiagServiceExportRpcImpl->queryPreDirectionalDiagListByUserPin->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("NewUserDirectionalDiagServiceExportRpcImpl->queryPreDirectionalDiagListByUserPin->error=", e);
            Profiler.businessAlarm("front.rpc.NewUserDirectionalDiagServiceExportRpcImpl.queryPreDirectionalDiagListByUserPin", String.format("根据用户PIN查询是否是下过人医付费定向单或者诊后报道单异常!!，logId=%s，param=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(directionalDiagNewUserDataDTO)));
        }
        return null;
    }

}
