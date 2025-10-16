package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.*;
import com.jd.medicine.b2c.trade.center.export.diag.DiagExport;
import com.jd.medicine.b2c.trade.center.export.domain.diag.query.DiagInfoDTOQuery;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.*;
import com.jd.newnethp.diag.patient.center.export.core.dto.prediag.PrePopupsActsDTO;
import com.jd.newnethp.diag.patient.center.export.core.param.GuideGreetingParam;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.cache.DiagCacheExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.SubmitOrderPageServiceExport;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.PreDiagExport;
import com.jd.newnethp.trade.center.export.core.dto.DiagBaseInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.enums.InnerVisiable;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.CheckProductReceivedParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagnoseEndParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport;
import com.jdh.nethp.trade.client.core.service.DiagProcessExport;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 订单服务 rpc接口
 *
 * @author liudehui1
 * @date 2019-11-14 10:30
 */
@Service
public class OrderServiceRpcImpl implements OrderServiceRpc {

    /***/
    private Logger logger = LogUtil.getLogger(OrderServiceRpcImpl.class);

    /**
     * SubmitOrderPageServiceExport 结算页患者中心服务
     */
    @Autowired
    private SubmitOrderPageServiceExport submitOrderPageServiceExport;

    /**
     * diagCacheExportService
     */
    @Autowired
    private DiagCacheExportService diagCacheExportService;

    /**
     * 查询问诊单信息
     */
    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;

    @Autowired
    private DiagProcessExport diagProcessExport;


    /**
     * 交易查询问诊单信息
     */
    @Autowired
    private DiagInfoQueryExport diagInfoQueryExport;

    /**
     * 交易查询问诊单信息
     */
    @Autowired
    private com.jdh.nethp.trade.client.core.service.DiagMultipleQueryExport diagMultipleQueryExport;



    /**
     * 预问诊相关服务接口（急速问诊）
     */
    @Autowired
    private PreDiagExport preDiagExport;

    @Autowired
    private DiagExport diagExport;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getQuickShowSkuInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ShowSkuResultDTO getQuickShowSkuInfo(Integer businessScene, String userPin, String body) {
        logger.info("OrderServiceRpcImpl-->getQuickShowSkuInfo rpc businessScene={} userPin={} body={} ", businessScene, userPin, body);
        Result<ShowSkuResultDTO> showSkuInfo = submitOrderPageServiceExport.getQuickShowSkuInfo(businessScene, userPin, body);
        logger.info("OrderServiceRpcImpl-->getQuickShowSkuInfo rpc result={}", JsonUtil.toJSONStringWithDateFormat(showSkuInfo));
        if (showSkuInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(showSkuInfo.getCode())) {
            return showSkuInfo.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getSkuList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ShowSkuResultDTO getSkuList(GuideGreetingParam param) {
        logger.info("OrderServiceRpcImpl-->getSkuList rpc param={} ", JsonUtil.toJSONString(param));
        Result<ShowSkuResultDTO> result = preDiagExport.getSkuList(param);
        logger.info("OrderServiceRpcImpl-->getSkuList rpc result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getPopupsActs", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PrePopupsActsDTO getPopupsActs(Map map) {
        logger.info("OrderServiceRpcImpl-->getPopupsActs rpc map={} ", JsonUtil.toJSONString(map));
        Result<PrePopupsActsDTO> result = preDiagExport.getPopupsActs(map);
        logger.info("OrderServiceRpcImpl-->getPopupsActs rpc result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public CardResultDTO getQuickShowSkuInfoTransformation(Integer businessScene, String userPin, String body) {
        logger.info("OrderServiceRpcImpl-->getQuickShowSkuInfo rpc businessScene={} userPin={} body={} ", businessScene, userPin, body);
        Result<ShowSkuResultDTO> showSkuInfo = submitOrderPageServiceExport.getQuickShowSkuInfo(businessScene, userPin, body);
        logger.info("OrderServiceRpcImpl-->getQuickShowSkuInfo rpc result={}", JsonUtil.toJSONStringWithDateFormat(showSkuInfo));
        if (showSkuInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(showSkuInfo.getCode())) {
            return this.transformationCardResultDTO(showSkuInfo.getData());
        }
        return null;
    }

    @Override
    public CardResultDTO getSkuListTransformation(GuideGreetingParam param) {
        logger.info("OrderServiceRpcImpl-->getSkuList rpc param={} ", JsonUtil.toJSONString(param));
        Result<ShowSkuResultDTO> result = preDiagExport.getSkuList(param);
        logger.info("OrderServiceRpcImpl-->getSkuList rpc result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return this.transformationCardResultDTO(result.getData());
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    private CardResultDTO transformationCardResultDTO(ShowSkuResultDTO showSkuResultDTO){
        if(Objects.isNull(showSkuResultDTO)){
            return null;
        }
        CardResultDTO cardResultDTO = new CardResultDTO();
        cardResultDTO.setUserPin(showSkuResultDTO.getUserPin());
        if(CollectionUtil.isNotEmpty(showSkuResultDTO.getShowSkuInfoList())){
            List<DoctorServiceCard> doctorServiceCardList = Lists.newArrayList();
            for(ShowSkuInfoDTO showSkuInfoDTO : showSkuResultDTO.getShowSkuInfoList()){
                DoctorServiceCard doctorServiceCard = new DoctorServiceCard();
                BeanUtil.copyProperties(showSkuInfoDTO,doctorServiceCard);
                doctorServiceCard.setExtendsInfo(showSkuInfoDTO.getExtendsInfo());
                doctorServiceCardList.add(doctorServiceCard);
            }
            cardResultDTO.setDoctorServiceCardList(doctorServiceCardList);
        }
        cardResultDTO.setCardExtendInfo(showSkuResultDTO.getCardExtendInfo());
        return cardResultDTO;
    }

    /**
     * 获取sku信息系
     * TODO
     *
     * @param skuId
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getSkuJdPrice", mState = {JProEnum.TP, JProEnum.FunctionError})
    public BigDecimal getSkuJdPrice(Long skuId) {
        logger.info("OrderServiceRpcImpl-->getSkuJdPrice rpc skuId={}", skuId);
        Result<BigDecimal> skuJdPriceResult = submitOrderPageServiceExport.getSkuJdPrice(skuId);
        logger.info("OrderServiceRpcImpl-->getSkuJdPrice rpc skuId={}, result={}", skuId, JsonUtil.toJSONStringWithDateFormat(skuJdPriceResult));
        return skuJdPriceResult.getData();
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getNethpDiagFixedInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagFixedInfoDTO getNethpDiagFixedInfoByDiagId(Long diagId, String userPin) {
        logger.info("OrderServiceRpcImpl-->getNethpDiagFixedInfoByDiagId rpc diagId={},userPin={}", diagId, userPin);
        Result<DiagFixedInfoDTO> result = diagCacheExportService.getNethpDiagFixedInfoByDiagId(diagId, userPin);
        logger.info("OrderServiceRpcImpl-->getNethpDiagFixedInfoByDiagId rpc diagId={},result={}", diagId, JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getNethpDiagDetailByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagDetailDTO getNethpDiagDetailByDiagId(Long diagId, String userPin) {
        if (StringUtils.isBlank(userPin) || "null".equals(userPin)) {
            userPin = null;
        }
        logger.info("OrderServiceRpcImpl-->getNethpDiagDetailByDiagId rpc diagId={},userPin={}", diagId, userPin);
        Result<DiagDetailDTO> result = nethpDiagInfoExportService.getNethpDiagDetailByDiagId(diagId, userPin);
        logger.info("OrderServiceRpcImpl-->getNethpDiagDetailByDiagId rpc diagId={},result={}", diagId, JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public List<DiagInfoDTO> getNethpDiagDetailByDiagIdBatch(List<Long> diagIds) {
        if (CollectionUtil.isEmpty(diagIds)) {
            return new ArrayList<>(0);
        }
        logger.info("OrderServiceRpcImpl-->getNethpDiagDetailByDiagIdBatch rpc diagIds={}", JsonUtil.toJSONString(diagIds));
        Result<List<DiagInfoDTO>> result = nethpDiagInfoExportService.getDiagInfoListByDiagIdList(diagIds);
        logger.info("OrderServiceRpcImpl-->getNethpDiagDetailByDiagIdBatch rpc result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getNethpDiagInfoByOrderId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO getNethpDiagInfoByOrderId(Long orderId, String userPin) {
        logger.info("OrderServiceRpcImpl#getNethpDiagInfoByOrderId -> nethpDiagInfoExportService.getNethpDiagInfoByOrderId 入参 orderId={}, userPin={}", orderId, userPin);
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.getNethpDiagInfoByOrderId(orderId, userPin);
        logger.info("OrderServiceRpcImpl#getNethpDiagInfoByOrderId -> nethpDiagInfoExportService.getNethpDiagInfoByOrderId 返回 result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.queryDiagnosingByBeneficialId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO queryDiagnosingByBeneficialId(String userPin, Long beneficialId) {
        logger.info("OrderServiceRpcImpl-->queryDiagnosingByBeneficialId rpc userPin={},beneficialId={}", userPin, beneficialId);
        Result<DiagInfoDTO> result = nethpDiagInfoExportService.queryDiagnosingByBeneficialId(userPin, beneficialId);
        logger.info("OrderServiceRpcImpl-->queryDiagnosingByBeneficialId rpc result={}", JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getNethpDiagInfoAndInnerByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagBaseInfoDTO getNethpDiagInfoAndInnerByDiagId(NhpClientInfo nhpClientInfo, DiagQueryParam diagQueryParam) {
        diagQueryParam.setInner(InnerVisiable.SHOW.getCode());
        logger.info("OrderServiceRpcImpl-->getNethpDiagInfoAndInnerByDiagId rpc diagQueryParam={}", JsonUtil.toJSONString(diagQueryParam));
        Result<DiagBaseInfoDTO> result = diagInfoQueryExport.getNethpDiagInfoAndInnerByDiagId(nhpClientInfo, diagQueryParam);
        logger.info("OrderServiceRpcImpl-->getNethpDiagInfoAndInnerByDiagId rpc result={}", JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getNethpDiagInfoByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO getNethpDiagInfoByDiagId(NhpClientInfo nhpClientInfo, DiagQueryParam diagQueryParam) {
        logger.info("OrderServiceRpcImpl-->getNethpDiagInfoByDiagId rpc diagQueryParam={}", JsonUtil.toJSONString(diagQueryParam));
        Result<com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO> result = diagInfoQueryExport.getNethpDiagInfoByDiagId(nhpClientInfo, diagQueryParam);
        logger.info("OrderServiceRpcImpl-->getNethpDiagInfoByDiagId rpc result={}", JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getTradeNethpDiagDetailByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO getTradeNethpDiagDetailByDiagId(NhpClientInfo nhpClientInfo, DiagQueryParam diagQueryParam) {
        logger.info("OrderServiceRpcImpl-->getTradeNethpDiagInfoByDiagId rpc diagQueryParam={}", JsonUtil.toJSONString(diagQueryParam));
        Result<com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO> result = diagInfoQueryExport.getNethpDiagDetailByDiagId(nhpClientInfo, diagQueryParam);
        logger.info("OrderServiceRpcImpl-->getTradeNethpDiagInfoByDiagId rpc result={}", JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.diagnoseEnd", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean diagnoseEnd(NhpClientInfo nhpClientInfo, DiagnoseEndParam diagnoseEndParam) {
        logger.info("OrderServiceRpcImpl-->diagnoseEnd rpc diagnoseEndParam={}", JsonUtil.toJSONString(diagnoseEndParam));
        Result<Boolean> result = diagProcessExport.diagnoseEnd(nhpClientInfo, diagnoseEndParam);
        logger.info("OrderServiceRpcImpl-->diagnoseEnd rpc result={}", JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.getDiagInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public com.jd.medicine.b2c.trade.center.export.domain.diag.DiagInfoDTO getDiagInfo(DiagInfoDTOQuery diagInfoDTOQuery) {
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        logger.info("SubmitDiagExportRpcImpl-->getDiagInfo diagInfoDTOQuery:{}", JsonUtil.toJSONString(diagInfoDTOQuery));
        JsfResult<com.jd.medicine.b2c.trade.center.export.domain.diag.DiagInfoDTO> result =  diagExport.getDiagInfo(diagInfoDTOQuery,rxClientDTO);
        logger.info("SubmitDiagExportRpcImpl-->getDiagInfo result:{}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.FIND_NOT_DIAG_ORDER);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.queryAllDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<QueryDiagListDTO> queryAllDiagInfoList(NhpClientInfo nhpClientInfo, QueryEsListParam param) {
        logger.info("OrderServiceRpcImpl->queryAllDiagInfoList rpc param={}", JsonUtil.toJSONString(param));
        Result<Pagination<QueryDiagListDTO>> result = diagInfoQueryExport.queryAllDiagInfoList(nhpClientInfo, param);
        logger.info("OrderServiceRpcImpl->queryAllDiagInfoList rpc result={}", JsonUtil.toJSONString(result));
        if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
            return result.getData().getData();
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 判断是否待收货
     *
     * @param nhpClientInfo
     * @param checkProductReceivedParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.checkProductReceived", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean checkProductReceived(NhpClientInfo nhpClientInfo, CheckProductReceivedParam checkProductReceivedParam) {
        logger.info("OrderServiceRpcImpl->checkProductReceived rpc param={}", JsonUtil.toJSONString(checkProductReceivedParam));
        Result<Boolean> result = diagProcessExport.checkProductReceived(nhpClientInfo, checkProductReceivedParam);
        logger.info("OrderServiceRpcImpl->checkProductReceived rpc result={}", JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return Boolean.FALSE;
    }

    /**
     * 查询多个缓存列表
     *
     * @param param 参数
     * @return {@link List}<{@link DiagBaseInfoDTO}>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderServiceRpcImpl.queryMultipleCacheList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO> queryMultipleCacheList( DiagQueryParam param) {
        NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo(null,"frontinquiry");
        logger.info("OrderServiceRpcImpl-->queryMultipleCacheList rpc param={},nhpClientInfo={}", JsonUtil.toJSONString(param), JSON.toJSONString(nhpClientInfo));
        // 明辉说该接口只支持JD8888，目前其他租户会报错
        if (Objects.nonNull(param.getTenantType()) && !"JD8888".equals(param.getTenantType())) {
            logger.info("OrderServiceRpcImpl-->queryMultipleCacheList->TenantType只支持JD8888！");
            return null;
        }
        Result<List<com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO>> result = diagMultipleQueryExport.queryMultipleCacheList(nhpClientInfo, param);
        logger.info("OrderServiceRpcImpl-->queryMultipleCacheList rpc result={}", JsonUtil.toJSONString(result));
        if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
