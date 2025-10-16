package com.jd.newnethp.diag.front.center.service.submitorder.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DiagOrderParamInner;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto;
import com.jd.newnethp.diag.front.center.service.submitorder.CurrencySubmitOrderService;
import com.jd.newnethp.trade.center.export.core.dto.coupon.DiagOrderCouponDetail;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CurrencySubmitOrderServiceImpl implements CurrencySubmitOrderService {

    private static final Logger logger = LoggerFactory.getLogger(CurrencySubmitOrderServiceImpl.class);


    /**
     * seo提单标识
     */
    private static final String SEO_TAG = "1";

    /**
     * seo订单统一source
     */
    private static final Integer SEO_DIAG_SOURCE = 39;

    /**
     * SEO提单需要处理的场景，{businessScene-source}
     */
    private static final Set<String> SEO_DIAG_SET = new HashSet<>();

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public DiagOrderSubmitDTO submitOrder(DiagOrderParam diagOrderParam) {
        DiagOrderParamInner diagOrderParamInner = this.getDiagOrderParamInner(diagOrderParam);

        try{

        }catch (Throwable throwable){

        }finally {

        }
        // 校验
        // build

        return null;
    }

    private DiagOrderParamInner getDiagOrderParamInner(DiagOrderParam diagOrderParam){
        DiagOrderParamInner param = new DiagOrderParamInner();
        param.setDoctorId(diagOrderParam.getDoctorId());
        param.setNeedRx(diagOrderParam.getNeedRx());
        param.setBeneficialId(diagOrderParam.getBeneficialId());
        param.setGwParams(diagOrderParam.getGwParams());
        if (diagOrderParam.getDiagOrderCouponDetail() != null) {
            DiagOrderCouponDetail diagOrderCouponDetail = new DiagOrderCouponDetail();
            diagOrderCouponDetail.setCouponSum(diagOrderParam.getDiagOrderCouponDetail().getCouponSum());
            List<SimpleRxCouponDto> couponCache = diagOrderParam.getDiagOrderCouponDetail().getCouponCache();
            if (CollectionUtil.isNotEmpty(couponCache)) {
                List<com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto> couponCacheTrade = new ArrayList<>();
                for (com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.SimpleRxCouponDto simpleRxCouponDTO : couponCache) {
                    com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto simpleRxCouponDto = new com.jd.newnethp.trade.center.export.core.dto.coupon.SimpleRxCouponDto();
                    simpleRxCouponDto.setId(simpleRxCouponDTO.getId());
                    simpleRxCouponDto.setCouponType(simpleRxCouponDTO.getCouponType());
                    simpleRxCouponDto.setCouponStyle(simpleRxCouponDTO.getCouponStyle());
                    simpleRxCouponDto.setDiscount(simpleRxCouponDTO.getDiscount());
                    simpleRxCouponDto.setSupportSkuSet(simpleRxCouponDTO.getSupportSkuSet());
                    couponCacheTrade.add(simpleRxCouponDto);
                }
                diagOrderCouponDetail.setCouponCache(couponCacheTrade);
            }
            param.setDiagOrderCouponDetail(diagOrderCouponDetail);
        }
        param.setUserPin(diagOrderParam.getUserPin());
        param.setChannel(diagOrderParam.getChannel());
        param.setSource(diagOrderParam.getSource());
        param.setPayType(diagOrderParam.getPayType());
        param.setPatientId(diagOrderParam.getPatientId());
        param.setDiseaseDesc(diagOrderParam.getDiseaseDesc());
        param.setDiseasePic(diagOrderParam.getDiseasePic());
        param.setProductId(diagOrderParam.getProductId());
        param.setParamExtendData(StringUtil.isNotBlank(diagOrderParam.getParamExtendData()) ? JsonUtil.parseObject(diagOrderParam.getParamExtendData()) : new JSONObject());
        param.setBusinessExtendData(StringUtil.isNotBlank(diagOrderParam.getBusinessExtendData()) ? JsonUtil.parseObject(diagOrderParam.getBusinessExtendData()) : new JSONObject());
        param.setVenderId(diagOrderParam.getVenderId());
        param.setTenantType(diagOrderParam.getTenantType());
        param.setJdv(diagOrderParam.getJdv());
        param.setBusinessScene(diagOrderParam.getBusinessScene());
        param.setPicInfo(diagOrderParam.getPicInfo());
//        //SEO提单参数处理
//        setSeoDiagSource(param);
        return param;
    }


    /**
     * 设置SEO提单相关参数
     * @param param
     */
    private void setSeoDiagSource(DiagOrderParamInner param) {
        logger.info("CurrencySubmitOrderServiceImpl-->setSeoDiagSource, param:{}", JsonUtil.toJSONString(param));
        //根据开关判断是否设置提单参数
        boolean setSeoSourceSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SET_SEO_SOURCE_SWITCH, false);
        if (!setSeoSourceSwitch) {
            return;
        }
        if(MapUtils.isEmpty(param.getBusinessExtendData())){
            return;
        }
        try {
            JSONObject businessExtendObject = param.getBusinessExtendData();
            if (!SEO_TAG.equals(businessExtendObject.getString("seoTag"))) {
                logger.info("CurrencySubmitOrderServiceImpl-->setSeoDiagSource, seoTag:{}",businessExtendObject.getString("seoTag"));
                return;
            }
            if (!SEO_DIAG_SET.contains(String.format("%s%s%s", param.getBusinessScene(), "-", param.getSource()))) {
                logger.info("CurrencySubmitOrderServiceImpl-->setSeoDiagSource, sceneSource:{}",String.format("%s%s%s", param.getBusinessScene(), "-", param.getSource()));
                return;
            }
            param.setSource(SEO_DIAG_SOURCE);
        } catch (Throwable e) {
            logger.error("CurrencySubmitOrderServiceImpl-->setSeoDiagSource", e);
        }
    }
}
