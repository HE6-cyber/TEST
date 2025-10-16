package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivitySkuInfoDTO;
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO;
import com.jd.medicine.inventory.export.param.ClientInfo;
import com.jd.medicine.inventory.export.param.DoctorActivityInfoParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.ActivityListUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 义诊服务
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryActivityScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryActivityScript.class);

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Autowired
    private PriceInfoServiceRpc priceInfoServiceRpc;

    @Resource
    private ActivityListUtil activityListUtil;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");

        DoctorDiagDTO doctorDiagDTO = context.findContextVal("doctorInfo",DoctorDiagDTO.class);
        DoctorSKUDTO doctorSKUDTO = context.findContextVal("doctorInfoService",DoctorSKUDTO.class);
        if(Objects.isNull(doctorDiagDTO) || Objects.isNull(doctorSKUDTO)){
            return null;
        }
        // 先看是否是配置内医生
        ActivityListUtil.LimitExplain limit = activityListUtil.checkLimit(context.getUserPin(), doctorDiagDTO.getDoctorId());
        // 没有义诊活动次数
        if(!Objects.equals(ActivityListUtil.LimitExplain.ALL_HAVE.getKey(),limit.getKey())){
            return null;
        }
        DoctorSkuInfoDTO activitySku = getEffectActivity(doctorDiagDTO,doctorSKUDTO);
        if(Objects.nonNull(activitySku)){
            Map<String,Object> result = Maps.newConcurrentMap();
            result.put("activity",activitySku);
            return result;
        }
        return null;
    }
    /**
     * 获取生效活动
     * @param doctorDiagDTO
     * @param doctorSKUDTO
     * @return
     */
    private DoctorSkuInfoDTO getEffectActivity(DoctorDiagDTO doctorDiagDTO, DoctorSKUDTO doctorSKUDTO){
        logger.info("SubmitOrderCardQueryActivityScript.getEffectActivity doctorDiagDTO:{},doctorSKUDTO:{}", JsonUtil.toJSONString(doctorDiagDTO),JsonUtil.toJSONString(doctorSKUDTO));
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
        logger.info("SubmitOrderCardQueryActivityScript.getEffectActivity--生效活动:{}",JsonUtil.toJSONString(skuList));
        Map<String, BigDecimal> skuPrices = null;
        try{
            skuPrices = priceInfoServiceRpc.getRealPriceInfoList(new ArrayList<>(skuIds));
        }catch (Throwable e){
            logger.info("SubmitOrderCardQueryActivityScript.getEffectActivity--查询价格异常",e);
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
