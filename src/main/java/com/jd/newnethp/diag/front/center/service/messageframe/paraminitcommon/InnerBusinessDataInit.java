package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DrugCommodityInfoInnerData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * innerBusinessData初始化
 *
 * @author chenweixu3
 * @date 2021-04-12 18:27
 */
@Service
public class InnerBusinessDataInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(InnerBusinessDataInit.class);
    @Autowired
    private PriceInfoServiceRpc priceInfoServiceRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        InnerBusinessData innerBusinessData = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("InnerBusinessDataInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            innerBusinessData = diagInfo.getInnerBusinessDataObj();
            // 查SKU真实价格开关
            Boolean priceInfoSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_REAL_PRICE_INFO_SWITCH, false);
            // 设置sku价格
            if (priceInfoSwitch && innerBusinessData != null) {
                DrugCommodityInfoInnerData drugCommodityInfoInnerData = innerBusinessData.getDrugCommodityInfoInnerData();
                if (drugCommodityInfoInnerData != null && drugCommodityInfoInnerData.getSkudId() != null && drugCommodityInfoInnerData.getSkuPrice() == null) {
                    Set<String> skudIds=new HashSet<String>();
                    // 填充商品ID
                    skudIds.add(drugCommodityInfoInnerData.getSkudId()+"");
                    Map<String, String> realPriceInfo = priceInfoServiceRpc.getRealPriceInfo(skudIds);
                    if (StringUtil.isNotBlank(realPriceInfo.get(drugCommodityInfoInnerData.getSkudId()+""))) {
                        drugCommodityInfoInnerData.setSkuPrice(new BigDecimal(realPriceInfo.get(drugCommodityInfoInnerData.getSkudId()+"")));
                    }
                    logger.debug("InnerBusinessDataInit#initData -> drugCommodityInfoInnerData={}", JsonUtil.toJSONString(drugCommodityInfoInnerData));
                }
            }
        } catch (DataInitException de) {
            logger.error("InnerBusinessDataInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("InnerBusinessDataInit#initData -> has error", e);
        }
        logger.info("InnerBusinessDataInit#initData -> innerBusinessData={}", JsonUtil.toJSONString(innerBusinessData));
        return innerBusinessData;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey();
    }

}