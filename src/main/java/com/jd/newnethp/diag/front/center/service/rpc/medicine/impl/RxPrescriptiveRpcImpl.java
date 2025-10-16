package com.jd.newnethp.diag.front.center.service.rpc.medicine.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.ds.export.nethp.DsRxStoreExport;
import com.jd.medicine.b2c.ds.export.nethp.domain.DsBuyNowDTO;
import com.jd.medicine.b2c.ds.export.nethp.domain.DsBuyNowParam;
import com.jd.medicine.b2c.trade.center.export.domain.rxnewprescriptive.RxClientDTO;
import com.jd.medicine.b2c.trade.center.export.domain.rxnewprescriptive.addcart.RxNewPrescriptAddCartParam;
import com.jd.medicine.b2c.trade.center.export.rxnewprescriptive.RxNewPrescriptiveExport;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nb.framework.api.ApiResult;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.RxPrescriptiveRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.UUID;

@Service
public class RxPrescriptiveRpcImpl implements RxPrescriptiveRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private RxNewPrescriptiveExport rxNewPrescriptiveExport;

    @Resource
    private DsRxStoreExport dsRxStoreExport;

    /**
     * https://cf.jd.com/pages/viewpage.action?pageId=628774621
     * @param rxNewPrescriptAddCartParam
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.medical.RxPrescriptiveRpcImpl.addCartForPrescriptNowBuy", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addCartForPrescriptNowBuy(RxNewPrescriptAddCartParam rxNewPrescriptAddCartParam) {
        try {
            RxClientDTO rxClientDTO = new RxClientDTO();
            rxClientDTO.setServerIp(IpUtil.getInet4AddressNoException());
            rxClientDTO.setClient(FrontConstant.APP_NAME);
            rxClientDTO.setExtraParas("");
            rxClientDTO.setReqUuid(UUID.randomUUID().toString());
            logger.info("RxPrescriptiveRpcImpl->addCartForPrescriptNowBuy,rxNewPrescriptAddCartParam={}", JsonUtil.toJSONString(rxNewPrescriptAddCartParam));
            JsfResult<Boolean> result = rxNewPrescriptiveExport.addCartForPrescriptNowBuy(rxNewPrescriptAddCartParam, rxClientDTO);
            logger.info("RxPrescriptiveRpcImpl->addCartForPrescriptNowBuy,result={}", JsonUtil.toJSONString(result));
            if(null!=result && result.isSuccess()){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("RxPrescriptiveRpcImpl->addCartForPrescriptNowBuy,error", e);
        }
        return false;
    }



    @Override
    @JProfiler(jKey = "rpc.medical.RxPrescriptiveRpcImpl.checkBuyNow", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean checkBuyNow(DsBuyNowParam param) {

        try {
            logger.info("RxPrescriptiveRpcImpl->checkBuyNow,param={}", JsonUtil.toJSONString(param));
            ApiResult<DsBuyNowDTO> result = dsRxStoreExport.checkBuyNow(param);
            logger.info("RxPrescriptiveRpcImpl->checkBuyNow,result={}", JsonUtil.toJSONString(result));
            if(null!=result && result.getData() != null){
                return result.getData().getRes();
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
