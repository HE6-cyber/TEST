package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 提单sku是否在权益可用sku列表内
 *
 * @author xuheng
 */
@Slf4j
@Service("skuIsUserBeneficiaUsableSkulList")
public class SkuIsUserBeneficiaUsableSkulListImpl implements GetCardInfoService {

    @Resource
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {

        boolean skuIsUsable = false;
        List<Long> skuUsableList = null;
        List<EquityCategoryDoctorDTO> itemDoctorInfo = null;
        try {
            itemDoctorInfo = rightItemRecordServiceRpc.getItemDoctorInfo(submitOrdersCardParam.getBeneficialId());
        } catch (Exception e) {
            log.error("SkuIsUserBeneficiaUsableSkulListImpl -> buildCardInfo -> rightItemRecordServiceRpc.getItemDoctorInfo error", e);
        }
        if (CollectionUtil.isNotEmpty(itemDoctorInfo)){
            //提取所有医生ID
            skuUsableList = itemDoctorInfo.stream().map(info -> info.getSkuId()).collect(Collectors.toList());
        }
        log.info("SkuIsUserBeneficiaUsableSkulListImpl -> buildCardInfo -> SkuId={}skuUsableList={}", submitOrderCardContext.getSkuId(),JsonUtil.toJSONString(skuUsableList));
        if (CollectionUtil.isNotEmpty(skuUsableList)){
            skuIsUsable = skuUsableList.contains(submitOrderCardContext.getSkuId());
        }
        submitOrderCardContext.setSkuIsUsable(skuIsUsable);
    }

}
