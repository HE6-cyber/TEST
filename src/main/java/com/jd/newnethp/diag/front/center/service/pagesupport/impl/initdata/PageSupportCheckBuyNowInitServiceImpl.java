
package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.ds.export.nethp.domain.DsBuyNowParam;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.RxPrescriptiveRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 处方卡片 - 健康档案信息
 *
 * @author shizhanwei3
 * @date 2021-11-01 9:15 上午
 **/
@Slf4j
@Service("pageSupportCheckBuyNowInit")
public class PageSupportCheckBuyNowInitServiceImpl implements PageSupportInitData {

    @Autowired
    private RxPrescriptiveRpc rxPrescriptiveRpc;

    /**
     * jdos id
     */
    private final static Long addressId = 1021590L;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_CHECK_BUY_NOW, false);
        RxInfoDTO rxInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_PRESCRIPTION_INFO, RxInfoDTO.class);
        if(rxInfoDTO == null || rxInfoDTO.getStoreId() == null || rxInfoDTO.getStoreId() <= 0){
            return;
        }
        DsBuyNowParam dsBuyNowParam = new DsBuyNowParam();
        dsBuyNowParam.setPin(pageSupportContext.getUserPin());
        dsBuyNowParam.setVenderId(rxInfoDTO.getVenderId());
        dsBuyNowParam.setStoreId(rxInfoDTO.getStoreId());
        dsBuyNowParam.setAddressId(addressId);
        dsBuyNowParam.setIp(IpUtil.getInet4AddressNoException());
        dsBuyNowParam.setLocationId("newnethpfront");
        dsBuyNowParam.setAgent(pageSupportContext.getAgent());
        Boolean result = rxPrescriptiveRpc.checkBuyNow(dsBuyNowParam);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_CHECK_BUY_NOW, result);
    }
}
