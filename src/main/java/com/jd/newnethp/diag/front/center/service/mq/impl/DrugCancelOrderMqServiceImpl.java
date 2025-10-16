package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.export.mq.dto.DrugMqCancelDTO;
import com.jd.newnethp.diag.front.center.service.message.MessageService;
import com.jd.newnethp.diag.front.center.service.mq.DrugCancelOrderMqService;
import com.jd.newnethp.diag.front.center.service.mq.ReceiveMqService;
import com.jd.newnethp.diag.front.center.service.order.cache.CacheContext;
import com.jd.newnethp.diag.front.center.service.order.cache.CacheTypeEnum;
import com.jd.newnethp.diag.front.center.service.order.cache.DiagOrderCacheManager;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.NethpDaigEventTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagBaseInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.*;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.CancelDiagParam;
import com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport;
import com.jdh.nethp.trade.client.core.service.DiagProcessExport;
import org.apache.commons.lang.ArrayUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.jd.newnethp.diag.front.center.common.constants.FrontConstant.BUY_DRUG_RECOMMEND_DOCTOR_SCENE;

/**
 * MQ项目所需接口服务
 *
 * @author yinqikuo
 * @date 2021-01-18 11:26
 */
@Service
public class DrugCancelOrderMqServiceImpl implements DrugCancelOrderMqService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DiagProcessExport diagProcessExport;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 问诊单状态变更事件
     *
     * @param drugMqCancelDTO
     * @return
     */
    @Override
    public Boolean drugCancelOrder(DrugMqCancelDTO drugMqCancelDTO) {
        logger.info("DrugCancelOrderMqServiceImpl-->drugCancelOrder,diagId={},drugMqCancelDTO={}", drugMqCancelDTO.getDiagId(), JsonUtil.toJSONString(drugMqCancelDTO));
        DiagQueryParam diagQueryParam = new DiagQueryParam();
        diagQueryParam.setDiagId(drugMqCancelDTO.getDiagId());
        diagQueryParam.setInner(InnerVisiable.SHOW.getCode());
        DiagBaseInfoDTO diagBaseInfoDTO = null;
        try {
            diagBaseInfoDTO = orderServiceRpc.getNethpDiagInfoAndInnerByDiagId(new NhpClientInfo(),diagQueryParam);
        }catch (Throwable t){
            return false;
        }
        if(diagBaseInfoDTO == null ||
                CancelStatusEnum.CANCELED.getCancelStatus().equals(diagBaseInfoDTO.getCancelStatus())||
                CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagBaseInfoDTO.getCancelStatus())||
                diagBaseInfoDTO.getInnerBusinessDataInfo() == null ||
                diagBaseInfoDTO.getInnerBusinessDataInfo().getBusinessScene() == null){
            return true;
        }

        // 场景99,100 订单
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_CANCEL_SCENE);
        if(StringUtil.isBlank(config)){
            return true;
        }
        String[] configArr = config.split(",");
        if(ArrayUtils.contains(configArr,diagBaseInfoDTO.getInnerBusinessDataInfo().getBusinessScene()+"")){
            CancelDiagParam cancelDiagParam = getCancelDiagParam(diagBaseInfoDTO);
            logger.info("DrugCancelOrderMqServiceImpl-->drugCancelOrder cancel order param:{}",JsonUtil.toJSONString(cancelDiagParam));
            Result<Boolean> cancel = diagProcessExport.cancelDiag(new NhpClientInfo(), cancelDiagParam);
            logger.info("DrugCancelOrderMqServiceImpl-->drugCancelOrder cancel order result:{}",JsonUtil.toJSONString(cancel));
        }
        return true;
    }

    /**
     * 组装取消数据
     * @param diagBaseInfoDTO
     * @return
     */
    private CancelDiagParam getCancelDiagParam(DiagBaseInfoDTO diagBaseInfoDTO){
        CancelDiagParam cancelDiagParam = new CancelDiagParam();
        cancelDiagParam.setDiagId(diagBaseInfoDTO.getPlatformDiagId());
        cancelDiagParam.setTenantType(TenantTypeEnum.JD_JD.getCode());
        cancelDiagParam.setNethpDiagEventSource(NethpDiagEventSourceEnum.MQ.getCode());
        cancelDiagParam.setCancelCode(CancelCodeEnum.BACK_DIAG.getCancelCode());
        if(Integer.valueOf(99).equals(diagBaseInfoDTO.getInnerBusinessDataInfo().getBusinessScene())){
            cancelDiagParam.setCancelReason("用户主动退诊");
        }
        return cancelDiagParam;
    }

}
