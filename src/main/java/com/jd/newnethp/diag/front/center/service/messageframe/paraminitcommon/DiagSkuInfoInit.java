package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * diagSkuInfo初始化
 *
 * @author chenweixu3
 * @date 2022-12-27 16:27
 */
@Slf4j
@Service
public class DiagSkuInfoInit implements MessageDataInit {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DoctorServiceInfoClientDTO diagSkuInfo = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                log.info("DiagSkuInfoInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            Long skuId = diagInfo.getSkuId();
            String tenantType = diagInfo.getTenantType();
            if (skuId == null || StringUtil.isBlank(tenantType)) {
                log.info("DiagSkuInfoInit#initData -> 问诊单sku相关数据不全");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
            clientParam.setSkuId(skuId);
            clientParam.setTenantId(tenantType);
            diagSkuInfo = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
        } catch (DataInitException de) {
            log.error("DiagSkuInfoInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            log.error("DiagSkuInfoInit#initData -> has error", e);
        }
        log.info("DiagSkuInfoInit#initData -> diagSkuInfo={}", JsonUtil.toJSONString(diagSkuInfo));
        return diagSkuInfo;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DIAG_SKU_INFO_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DIAG_SKU_INFO_INIT.getKey();
    }

}