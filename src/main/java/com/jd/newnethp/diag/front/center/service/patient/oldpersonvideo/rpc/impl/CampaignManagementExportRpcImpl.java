package com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo.rpc.CampaignManagementExportRpc;
import com.jd.newnethp.diag.man.center.export.CampaignManagementExport;
import com.jd.newnethp.diag.man.center.export.dto.StopServiceDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 查询停诊状态
 *
 * @author wangyongpeng11
 * @date 2019-12-30 15:14
 */
@Service
public class CampaignManagementExportRpcImpl implements CampaignManagementExportRpc {
    /** logger */
    private Logger logger = LoggerFactory.getLogger(getClass());
    /** 活动相关 - 查询停诊状态 */
    @Autowired
    private CampaignManagementExport campaignManagementExport;
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo.rpc.impl.CampaignManagementExportRpcImpl.getStopDiagStatus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public StopServiceDTO getStopDiagStatus() {
        logger.info("CampaignManagementExportRpcImpl-->getStopDiagStatus before rcp call|");
        StopServiceDTO result = null;         // 初始默认返回值
        // 直接远程rpc调用外部服务实现
        JsfResult<StopServiceDTO> stopDiagStatus = campaignManagementExport.getStopDiagStatus();
        logger.info("CampaignManagementExportRpcImpl-->getStopDiagStatus  after rcp call| stopDiagStatus={}", JsonUtil.toJSONString(stopDiagStatus));
        if (stopDiagStatus != null && BusinessErrorCode.SUCCESS.getCode().equals(stopDiagStatus.getCode()) && stopDiagStatus.getData() != null){
            result = stopDiagStatus.getData();
        }
        return result;
    }
}
