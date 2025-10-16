package com.jd.newnethp.diag.front.center.service.rpc.medicine;

import com.jd.medicine.b2c.ds.export.nethp.domain.DsBuyNowParam;
import com.jd.medicine.b2c.trade.center.export.domain.rxnewprescriptive.addcart.RxNewPrescriptAddCartParam;

public interface RxPrescriptiveRpc {

    /**
     * 添加购物车
     * @param rxNewPrescriptAddCartParam
     * @return
     */
    Boolean addCartForPrescriptNowBuy(RxNewPrescriptAddCartParam rxNewPrescriptAddCartParam);

    /**
     * 互联网医院处方卡片验证立即购买
     * @param param
     * @return
     */
    Boolean checkBuyNow(DsBuyNowParam param);

}
