package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.RightsServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.VenderInfoDTO;
import com.jd.newnethp.diag.review.center.export.service.RightsInfoExport;
import com.jd.newnethp.diag.review.center.export.service.RightsServiceExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 权益相关RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class RightsServiceExportRpcImpl implements RightsServiceExportRpc {

    @Resource
    private RightsInfoExport rightsInfoExport;

    @Resource
    private RightsServiceExport rightsServiceExport;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RightsServiceExportRpcImpl.getVenderInfoByServicePackId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public VenderInfoDTO getVenderInfoByServicePackId(Long servicePackId) {
        log.info("RightsServiceExportRpcImpl -> getVenderInfoByServicePackId|servicePackId:{}", servicePackId);
        VenderInfoDTO venderInfoDTO = null;
        try{
            log.info("RightsServiceExportRpcImpl -> getVenderInfoByServicePackId|rpc call com.jd.newnethp.diag.review.center.export.service.RightsInfoExport.getVenderInfoByServicePackId");
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            Result<VenderInfoDTO> jsfResult = rightsInfoExport.getVenderInfoByServicePackId(rxClientDTO, servicePackId);
            log.info("RightsServiceExportRpcImpl -> getVenderInfoByServicePackId|rpc call com.jd.newnethp.diag.review.center.export.service.RightsInfoExport.getVenderInfoByServicePackId,result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                venderInfoDTO = jsfResult.getData();
                log.info("RightsServiceExportRpcImpl -> getVenderInfoByServicePackId|return:{}",venderInfoDTO == null ? "null" : JsonUtil.toJSONString(jsfResult.getData()));
                return venderInfoDTO;
            }else{
                log.info("RightsServiceExportRpcImpl -> getVenderInfoByServicePackId|exception:{}", jsfResult.getMsg());
                return null;
            }
        }catch (Throwable e){
            log.info("RightsServiceExportRpcImpl -> getVenderInfoByServicePackId|err:{}", e.getMessage());
            return null;
        }
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RightsServiceExportRpcImpl.haveRights", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean haveRights(OccupyDTO occupyDTO) {
        try{
            log.info("RightsServiceExportRpcImpl -> haveRights occupyDTO:{}", occupyDTO);
            RxClientDTO clientInfo = new RxClientDTO();
            clientInfo.setClient("newnethpfront");
            clientInfo.setServerIp(IpUtil.getInet4AddressNoException());
            Result<Boolean> result = rightsServiceExport.haveRights(clientInfo, occupyDTO);
            log.info("RightsServiceExportRpcImpl -> haveRights result:{}", JsonUtil.toJSONString(result));
            if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return false;
            }
            return result.getData();
        }catch (Exception e){
            log.error("RightsServiceExportRpcImpl -> haveRights reviewRight error",e);
        }
        return false;
    }
}
