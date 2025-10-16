package com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.trade.center.export.diag.DiagExport;
import com.jd.medicine.b2c.trade.center.export.domain.diag.DiagInfoDTO;
import com.jd.medicine.b2c.trade.center.export.domain.diag.param.DiagInfoDTOParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.ump.NhpJProfiler;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.TradeBusinessException;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SubmitDiagExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagSumDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShoppingCartParamDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.SimpleRxCouponDto;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.ShoppingCarExport;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.NethpCouponExport;
import com.jd.newnethp.trade.center.export.core.dto.submit.DiagOrderSubmitDTO;
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam;
import com.jd.newnethp.trade.center.export.core.service.submit.SubmitDiagExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * SubmitDiagExport Rpc
 *
 * @author yinqikuo
 * @date 2021-01-04 21:43
 */
@Service
public class SubmitDiagExportRpcImpl implements SubmitDiagExportRpc {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 提单入口
     */
    @Autowired
    private SubmitDiagExport submitDiagExport;

    @Autowired
    private NethpCouponExport nethpCouponExport;

    @Autowired
    private ShoppingCarExport shoppingCarExport;

    @Autowired
    private DiagExport diagExport;

    /**
     * 交易通用下单
     * 忽略code：201093-诊后免费只能下一单，第二次会报异常,无需报警
     *
     * @param diagOrderParam
     * @return
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SubmitDiagExportRpcImpl.submitOrder", mState = {JProEnum.TP, JProEnum.FunctionError}, ignoreCodes = {"201093","201160","210031","201157","201078"})
    public DiagOrderSubmitDTO submitOrder(DiagOrderParam diagOrderParam) {
        logger.info("SubmitDiagExportRpcImpl-->submitOrder rpc, diagOrderParam={}", JsonUtil.toJSONString(diagOrderParam));
        Result<DiagOrderSubmitDTO> result = submitDiagExport.submitOrder(diagOrderParam);
        logger.info("SubmitDiagExportRpcImpl-->submitOrder rpc result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);

        if (result.getData() != null) {
            throw new TradeBusinessException(rpcResultErrorCode,result.getMsg(),result.getData());
        }
        logger.info("SubmitDiagExportRpcImpl-->submitOrder errorMsg:{}",JsonUtil.toJSONString(rpcResultErrorCode));
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SubmitDiagExportRpcImpl.submitDiag", mState = {JProEnum.TP, JProEnum.FunctionError},ignoreCodes = {"600601","600602","600603","600604","600605","600606","600607"})
    public DiagInfoDTO submitDiag(DiagInfoDTOParam diagInfoDTOParam) {
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        logger.info("SubmitDiagExportRpcImpl-->submitDiag diagInfoDTOParam:{}", JsonUtil.toJSONString(diagInfoDTOParam));
        JsfResult<DiagInfoDTO> result =  diagExport.submitDiag(diagInfoDTOParam,rxClientDTO);
        logger.info("SubmitDiagExportRpcImpl-->submitDiag result:{}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }

        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        logger.info("SubmitDiagExportRpcImpl-->submitDiag errorMsg:{}",JsonUtil.toJSONString(rpcResultErrorCode));
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }


    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SubmitDiagExportRpcImpl.getCouponCache", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SimpleRxCouponDto> getCouponCache(String pin, Integer channel) {
        logger.info("SubmitDiagExportRpcImpl-->getCouponCache rpc, pin={},channel={}", pin,channel);
        Result<List<SimpleRxCouponDto>> result = nethpCouponExport.getCouponCacheForFront(pin,channel);
        logger.info("SubmitDiagExportRpcImpl-->getCouponCache rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SubmitDiagExportRpcImpl.recommendUsableCoupons", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void recommendUsableCoupons(String pin, Integer channel) {
        logger.info("SubmitDiagExportRpcImpl-->recommendUsableCoupons rpc, pin={},channel={}", pin,channel);
        Result<Boolean> result = nethpCouponExport.recommendUsableCouponsForFront(pin,channel);
        logger.info("SubmitDiagExportRpcImpl-->recommendUsableCoupons rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            result.getData();
            return;
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SubmitDiagExportRpcImpl.addToCar", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void addToCar(String pin, Integer channel, Long skuId) {
        logger.info("SubmitDiagExportRpcImpl-->addToCar rpc, pin={},channel={},skuId={}", pin,channel,skuId);
        Result<Boolean> result = shoppingCarExport.addToCarForFront(pin,channel,skuId);
        logger.info("SubmitDiagExportRpcImpl-->addToCar rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            result.getData();
            return;
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SubmitDiagExportRpcImpl.checkCartForSku", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean checkCartForSku(ShoppingCartParamDTO shoppingCartParamDTO) {
        logger.info("SubmitDiagExportRpcImpl-->checkCartForSku rpc, param:{}", JsonUtil.toJSONString(shoppingCartParamDTO));
        Result<Boolean> result = shoppingCarExport.checkCartForSku(shoppingCartParamDTO);
        logger.info("SubmitDiagExportRpcImpl-->checkCartForSku rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl.SubmitDiagExportRpcImpl.removeCart", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void removeCart(ShoppingCartParamDTO shoppingCartParamDTO) {
        logger.info("SubmitDiagExportRpcImpl-->removeCart rpc, param:{}", JsonUtil.toJSONString(shoppingCartParamDTO));
        Result<Boolean> result = shoppingCarExport.removeCart(shoppingCartParamDTO);
        logger.info("SubmitDiagExportRpcImpl-->removeCart rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            result.getData();
            return;
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    public DiagSumDTO getNethpOrderSum(String pin, Integer channel, Long skuId) {
        logger.info("SubmitDiagExportRpcImpl-->getNethpOrderSum rpc, pin={},channel={},skuId={}", pin,channel,skuId);
        Result<DiagSumDTO> result = nethpCouponExport.getNethpOrderSumForFront(pin,channel,skuId);
        logger.info("SubmitDiagExportRpcImpl-->getNethpOrderSum rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }
}
