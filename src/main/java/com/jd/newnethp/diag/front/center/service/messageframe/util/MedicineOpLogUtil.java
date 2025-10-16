package com.jd.newnethp.diag.front.center.service.messageframe.util;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.ttl.LogIdTtlRunable;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.oplog.center.export.dto.OpExtendsInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OpLogInfoDTO;
import com.jd.newnethp.diag.front.center.common.callable.FrontRunable;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.OpLogStatusEnum;
import com.jd.newnethp.diag.front.center.service.rpc.medical.LogExportServiceRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 主数据hbase日志工具类
 *
 * @author chenweixu3
 */
@Component
public class MedicineOpLogUtil {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private LogExportServiceRpc logExportServiceRpc;
    @Resource
    private ThreadPoolTaskExecutor msgLogThreadPoolTaskExecutor;

    public void addLog(String objectId, String event, String eventType, OpLogStatusEnum opLogStatusEnum, Object param) {
        try {
            final OpLogInfoDTO opLogInfoDTO = new OpLogInfoDTO();
            opLogInfoDTO.setOpBusinessName(opLogStatusEnum.getOpDesc());
            opLogInfoDTO.setOpObjectId(objectId);
            opLogInfoDTO.setOpPin(event + "-" + eventType);
            final OpExtendsInfoDTO opExtendsInfoDTO = new OpExtendsInfoDTO();
            opExtendsInfoDTO.setOpType(opLogStatusEnum.getOpType());
            opExtendsInfoDTO.setOldValue(null);
            opExtendsInfoDTO.setNewValue(opLogStatusEnum.getOpExtraData() + JsonUtil.toJSONString(param));
            opExtendsInfoDTO.setOpDesc(opLogStatusEnum.getOpDesc());
            opExtendsInfoDTO.setOpExtraData(null);
            opExtendsInfoDTO.setClientIp(IpUtil.getInet4AddressNoException());

            msgLogThreadPoolTaskExecutor.execute(FrontRunable.get(new Runnable() {
                @Override
                public void run() {
                    logExportServiceRpc.insertOpLog(opLogInfoDTO, opExtendsInfoDTO);
                }
            }));

        } catch (Exception e) {
            logger.error("MedicineOpLogUtil#addLog -> has error", e);
        }
    }

}