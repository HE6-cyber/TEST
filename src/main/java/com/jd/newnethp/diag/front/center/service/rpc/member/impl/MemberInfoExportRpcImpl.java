package com.jd.newnethp.diag.front.center.service.rpc.member.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.diag.review.center.export.service.MemberInfoExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/10/26 22:55
 */
@Service
public class MemberInfoExportRpcImpl implements MemberInfoExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    MemberInfoExport memberInfoExport;

    @Override
    @JProfiler(jKey = "front.rpc.MemberInfoExportRpcImpl.insert", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean insert(MemberInfoDTO param) {
        logger.info("MemberInfoExportRpcImpl-->insert param:{}", JsonUtil.toJSONString(param));
        Result<Boolean> result = memberInfoExport.insert(param);
        logger.info("MemberInfoExportRpcImpl-->insert result:{}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "front.rpc.MemberInfoExportRpcImpl.queryMultiDimensionByCondition", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MemberInfoDTO> queryMultiDimensionByCondition(MemberInfoQueryDTO memberInfoQueryDTO) {
        try {
            logger.info("MemberInfoExportRpcImpl-->queryMultiDimensionByCondition memberInfoQueryDTO={}", JsonUtil.toJSONString(memberInfoQueryDTO));
            Result<List<MemberInfoDTO>> listResult = memberInfoExport.queryMultiDimensionByCondition(memberInfoQueryDTO);
            logger.info("MemberInfoExportRpcImpl-->queryMultiDimensionByCondition listResult={}", JsonUtil.toJSONString(listResult));
            if (listResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && listResult.getData() != null) {
                return listResult.getData();
            }
        } catch (Exception e) {
            logger.error("MemberInfoExportRpcImpl-->queryMultiDimensionByCondition exception", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.MEMBER_INFO_EXPORT_QUERY_MULTI_DIMENSION_BY_CONDITION_ERROR, String.format("查是复诊否内部员工异常,userPin=%s,logId=%s", memberInfoQueryDTO.getPatientPin(), MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

}