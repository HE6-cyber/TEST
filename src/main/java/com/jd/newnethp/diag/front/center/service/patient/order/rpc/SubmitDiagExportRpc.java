package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.trade.center.export.domain.diag.DiagInfoDTO;
import com.jd.medicine.b2c.trade.center.export.domain.diag.param.DiagInfoDTOParam;
import com.jd.medicine.b2c.trade.center.export.domain.diag.query.DiagInfoDTOQuery;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagSumDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShoppingCartParamDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.SimpleRxCouponDto;
import com.jd.newnethp.trade.center.export.core.dto.submit.DiagOrderSubmitDTO;
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam;

import java.util.List;

/**
 * SubmitDiagExport Rpc
 *
 * @author yinqikuo
 * @date 2020-10-20 18:49
 */
public interface SubmitDiagExportRpc {
    /**
     * 交易通用下单
     *
     * @param diagOrderParam
     * @return
     */
    DiagOrderSubmitDTO submitOrder(DiagOrderParam diagOrderParam);

    /**
     * 复诊续方提单
     * @param diagInfoDTOParam
     * @return
     */
    DiagInfoDTO submitDiag(DiagInfoDTOParam diagInfoDTOParam);

    /**
     * 获取优惠券
     * @param pin
     * @param channel
     * @return
     */
    List<SimpleRxCouponDto> getCouponCache(String pin,Integer channel);


    /**
     * 推荐可用优惠券
     * functionId
     * NHPPCoreNethpCoupon/recommendUsableCoupons
     */
    void recommendUsableCoupons(String pin, Integer channel);

    /**
     * 添加购物车
     * @param pin
     * @param channel
     * @param skuId
     */
    void addToCar(String pin, Integer channel, Long skuId);

    /**
     *
     * 购物车中是否有 相关sku
     * @param shoppingCartParamDTO
     * @return
     */
    Boolean checkCartForSku(ShoppingCartParamDTO shoppingCartParamDTO);

    /**
     *
     * 删除购物车
     * @param shoppingCartParamDTO
     */
    void removeCart(ShoppingCartParamDTO shoppingCartParamDTO);

    /**
     * 获取问诊价格信息
     * @param pin
     * @param channel
     * @param skuId
     * @return
     */
    DiagSumDTO getNethpOrderSum(String pin, Integer channel, Long skuId);

}
