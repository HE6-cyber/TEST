package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DrugSkuInfo;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 药品sku信息初始化
 *
 * @author chailin6
 * @date 2023-07-18 23:38
 */
@Service
public class DrugSkuInfoInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DrugSkuInfoInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DrugSkuInfo drugSkuInfo = new DrugSkuInfo();
        try {
            JSONObject businessData = (JSONObject) messageDataMap.get(MessageDataInitEnum
                    .COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());

            if (Objects.isNull(businessData)) {
                return null;
            }

            JSONArray drugSkuInfos = businessData.getJSONArray("drugSkuInfos");

            logger.info("DrugSkuInfoInit->initData, drugSkuInfos={}", JsonUtil.toJSONString(drugSkuInfos));

            if (CollectionUtil.isEmpty(drugSkuInfos)) {
                return null;
            }

            // 提单时这里只有一个sku, 但单上还是放的list类型, 所以取首个
            drugSkuInfo = JsonUtil.parseObject(drugSkuInfos.get(0).toString(), DrugSkuInfo.class);

            if (StringUtil.hasBlank(drugSkuInfo.getSkuId(), drugSkuInfo.getPrice())) {
                logger.error("DrugSkuInfoInit->initData, 缺参数, drugSkuInfo={}", JsonUtil.toJSONString(drugSkuInfo));
                Profiler.businessAlarm(UmpCustomKeyConstant.DRUG_SKU_INFO_INIT_CUSTOM_ERR, "缺参数" + MDC.get(SystemConstant.RX_LOGID));
            }

        } catch (DataInitException de) {
            logger.error("DrugSkuInfoInit->initData, de", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);

        } catch (Exception e) {
            logger.error("DrugSkuInfoInit->initData, err", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DRUG_SKU_INFO_INIT_CUSTOM_ERR, "未知异常" + MDC.get(SystemConstant.RX_LOGID));
        }

        logger.info("DrugSkuInfoInit->initData, drugSkuInfoList={}", JsonUtil.toJSONString(drugSkuInfo));
        return drugSkuInfo;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.DRUG_SKU_INFO.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.DRUG_SKU_INFO.getKey();
    }
}
