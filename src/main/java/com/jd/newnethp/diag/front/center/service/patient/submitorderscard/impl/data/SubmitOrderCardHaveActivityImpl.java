package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivitySkuInfoDTO;
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO;
import com.jd.medicine.inventory.export.param.ClientInfo;
import com.jd.medicine.inventory.export.param.DoctorActivityInfoParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.ActivityListUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service("submitOrderCardHaveActivity")
public class SubmitOrderCardHaveActivityImpl implements GetCardInfoService {
    private final Logger logger = LogUtil.getLogger(SubmitOrderCardHaveActivityImpl.class);

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Autowired
    private PriceInfoServiceRpc priceInfoServiceRpc;

    @Resource
    private ActivityListUtil activityListUtil;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {
        logger.info("SubmitOrderCardHaveActivityImpl-->buildCardInfo,submitOrderCardContext:{}",JsonUtil.toJSONString(submitOrderCardContext));
        DoctorSKUDTO doctorSKUDTO  = (DoctorSKUDTO) submitOrderCardContext.getContextParam().get(SubmitOrderCardConstant.DOCTOR_SKU_DTO);
        // 先看是否是配置内医生
        ActivityListUtil.LimitExplain limit = activityListUtil.checkLimit(submitOrdersCardParam.getUserPin(), (Long) submitOrderCardContext.getContextParam().get("doctorId"));
        // 没有义诊活动次数
        if(!Objects.equals(ActivityListUtil.LimitExplain.ALL_HAVE.getKey(),limit.getKey())){
            return;
        }
        DoctorSkuInfoDTO activitySku = getEffectActivity((DoctorDiagDTO) submitOrderCardContext.getContextParam().get(SubmitOrderCardConstant.DOCTOR_DIAG_DTO),doctorSKUDTO);
        if(Objects.nonNull(activitySku)){
            submitOrderCardContext.getContextParam().put("activity",activitySku);
        }
    }

    /**
     * 获取生效活动
     * @param doctorDiagDTO
     * @param doctorSKUDTO
     * @return
     */
    private DoctorSkuInfoDTO getEffectActivity(DoctorDiagDTO doctorDiagDTO, DoctorSKUDTO doctorSKUDTO){
        logger.info("DirectionalSkuGetServiceImpl.getEffectActivity doctorDiagDTO:{},doctorSKUDTO:{}", JsonUtil.toJSONString(doctorDiagDTO),JsonUtil.toJSONString(doctorSKUDTO));
        ClientInfo clientInfo = buildClientInfo();
        DoctorActivityInfoParam param = new DoctorActivityInfoParam();
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(doctorDiagDTO.getDoctorId());
        param.setDoctorIds(doctorIds);
        param.setClientInfo(clientInfo);
        List<ActivitySkuInfoDTO> list = deductionInfoRpc.getDoctorActivityInfoList(param);
        List<DoctorSkuInfoDTO> skuList = new ArrayList<>();
        Set<String> skuIds = new HashSet<>();
        if(CollectionUtil.isNotEmpty(list)){
            for(ActivitySkuInfoDTO activitySkuInfoDTO : list){
                List<DoctorSkuInfoDTO> doctorSkuInfoDTOS = activitySkuInfoDTO.getDoctorSkuLists();
                if(CollectionUtil.isNotEmpty(doctorSkuInfoDTOS)){
                    for(DoctorSkuInfoDTO doctorSkuInfoDTO : doctorSkuInfoDTOS){
                        long nowTime = System.currentTimeMillis();
                        if(doctorSKUDTO.getSkuId().equals(doctorSkuInfoDTO.getSkuId()) &&
                                nowTime > doctorSkuInfoDTO.getEffectiveTime() &&
                                nowTime < doctorSkuInfoDTO.getDeadTime() &&
                                doctorSkuInfoDTO.getRemainingNum() > 0){
                            skuList.add(doctorSkuInfoDTO);
                            skuIds.add(doctorSkuInfoDTO.getRelationSku()+"");
                        }
                    }
                }
            }
        }
        if(CollectionUtil.isEmpty(skuList)){
            return null;
        }
        logger.info("DirectionalSkuGetServiceImpl.getEffectActivity--生效活动:{}",JsonUtil.toJSONString(skuList));
        Map<String, BigDecimal> skuPrices = null;
        try{
            skuPrices = priceInfoServiceRpc.getRealPriceInfoList(new ArrayList<>(skuIds));
        }catch (Throwable e){
            logger.info("DirectionalSkuGetServiceImpl.getEffectActivity--查询价格异常",e);
        }
        // 根据sku
        if(MapUtils.isNotEmpty(skuPrices)){
            for(DoctorSkuInfoDTO doctorSkuInfoDTO : skuList){
                BigDecimal price = skuPrices.get(doctorSkuInfoDTO.getRelationSku()+"");
                // 主站价格不为空
                if(price != null){
                    // 小于0
                    if(price.compareTo(BigDecimal.ZERO) >= 0){
                        doctorSkuInfoDTO.setActivityPrice(price);
                    }
                }
            }
        }

        // 排序 取金额最小的
        skuList.sort(Comparator.comparing(DoctorSkuInfoDTO::getActivityPrice));

        // 义诊优化逻辑：如果活动价格大于医生服务价格则取医生服务价格
        DoctorSkuInfoDTO doctorSkuInfo = skuList.get(0);
        if (doctorSkuInfo.getActivityPrice().compareTo(doctorSKUDTO.getOriginPrice()) >= 0) {
            return null;
        }
        return doctorSkuInfo;
    }

    private ClientInfo buildClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setAppCode(FrontConstant.APP_ID);
        clientInfo.setAppName(FrontConstant.APP_NAME);
        return clientInfo;
    }
}
