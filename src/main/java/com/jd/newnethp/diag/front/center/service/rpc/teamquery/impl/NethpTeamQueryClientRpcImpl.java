package com.jd.newnethp.diag.front.center.service.rpc.teamquery.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamQueryParam;
import com.jdh.nethp.doctor.base.client.service.relation.NethpTeamQueryClient;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author pengdeman
 */
@Slf4j
@Service
public class NethpTeamQueryClientRpcImpl implements NethpTeamQueryClientRpc {

    @Autowired
    NethpTeamQueryClient nethpTeamQueryClient;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.TEAM_QUERY_GET_DOCTOR_PAGE_LIST, mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<NethpTeamDTO> getDoctorPageList(NethpTeamListQueryParam param) {
        try {
            log.info("NethpTeamQueryClientRpcImpl->getDoctorPageList->param={}", JsonUtil.toJSONString(param));
            JsfResult<Pagination<NethpTeamDTO>> result = nethpTeamQueryClient.getDoctorPageList(param, this.buildNhpClientInfo());
            log.info("NethpTeamQueryClientRpcImpl->getDoctorPageList->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("NethpTeamQueryClientRpcImpl->getDoctorPageList->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_RPC_NETHPTEAMQUERYCLIENT_GETDOCTORPAGELIST_ERROR, String.format("查询专家团队列表RPC接口异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "nethpTeamQueryClient.getDoctorPageList exception:"+e.getMessage());
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.TEAM_QUERY_GET_DOCTOR_TEAM_BASE_INFO, mState = {JProEnum.TP, JProEnum.FunctionError})
    public NethpTeamDTO getDoctorTeamBaseInfo(NethpTeamQueryParam param) {
        try {
            log.info("NethpTeamQueryClientRpcImpl->getDoctorTeamBaseInfo->param={}", JsonUtil.toJSONString(param));
            JsfResult<NethpTeamDTO> result = nethpTeamQueryClient.getDoctorTeamBaseInfo(param, this.buildNhpClientInfo());
            log.info("NethpTeamQueryClientRpcImpl->getDoctorTeamBaseInfo->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("NethpTeamQueryClientRpcImpl->getDoctorTeamBaseInfo->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_RPC_NETHPTEAMQUERYCLIENT_GETDOCTORTEAMBASEINFO_ERROR, String.format("查询专家团队信息RPC接口异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "nethpTeamQueryClient.getDoctorTeamBaseInfo exception:"+e.getMessage());
        }
        return null;
    }

    private NhpClientInfo buildNhpClientInfo() {
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        nhpClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        nhpClientInfo.setAppCode(FrontConstant.APP_NAME);
        nhpClientInfo.setAppToken(FrontConstant.APP_ID);
        return nhpClientInfo;
    }
}
