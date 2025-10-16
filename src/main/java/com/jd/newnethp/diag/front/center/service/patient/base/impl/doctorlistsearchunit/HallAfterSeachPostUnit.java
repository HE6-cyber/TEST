package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ConvertUtils;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchPostUnit;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 门诊大厅 图文后置，服务，如果门诊大厅服务存在，需要把查询的图文服务，改成门诊大厅的服务
 *
 * @author liujiangshan1
 * @data 2021年04月07日
 */
@Component(HallAfterSeachPostUnit.UNIT_NAME)
@Slf4j
public class HallAfterSeachPostUnit implements DoctorListSearchPostUnit {

    /**
     * unit名称
     */
    public static final String UNIT_NAME = "hallServAfterUnit";

    /**
     * 服务项key
     */
    public static final String SERV_ITEM_KEY = "servShow";

    /**
     * 专家号 服务key
     */
    public static final String PROFESSIONAL_SERV_ITEM_KEY = "proServShow";

    /**
     * 配置服务名称
     */
    public static final String SERV_NAME_KEY = "serviceName";

    public static final String SERV_PARAM_KEY="doctorServMap";

    /**
     * 提单场景值
     */
    public static final String SERV_BUS_SCENE_KEY="businessScene";

    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 是否切量
     * @return
     */
    public boolean grayResult(DoctorListSearchSupportDTO doctorListSearchSuppor){
        return grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_HALL_SWITCH_V4,doctorListSearchSuppor.getPin()==null?GrayscaleConstants.DEFAULT_NULL_PIN:doctorListSearchSuppor.getPin(),false);
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_hallServAfterUnit", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfoBefore(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        //因为框架 用的是 老的 医生服务信息，doctorInfoDtoMap，里面不会存sceCode, doctorListItemDtos 里面的服务列表 会过滤剩完图文。因此，再过滤前。保留一下服务信息
        log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoBefore 开始");
        if(CollectionUtil.isEmpty(doctorListItemDtos)){
            return;
        }
        Map<Long,List<Services> > doctServMap=new HashMap<>(doctorListItemDtos.size());
        doctorListItemDtos.forEach(item->{
            doctServMap.put(item.getDoctorId(),item.getServiceList());
        });
        doctorListSearchSuppor.getParamContext().put(SERV_PARAM_KEY,doctServMap);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.HallAfterSeachPostUnit.buildDoctorListInfoAfter", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfoAfter(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter开始");
        Map<String, Object> servConfig = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(HallAfterSeachPostUnit.UNIT_NAME);
        if (servConfig == null || servConfig.get(SERV_ITEM_KEY) == null) {
            return;
        }
        //推荐医生只返回一个图文服务，找到门诊大厅的服务
        Map<String, Map<String, Object>> doctorServiceConfig = (Map<String, Map<String, Object>>) servConfig.get(SERV_ITEM_KEY);
        //专家号服务配置
        Map<String, Map<String, Object>> phoneServiceConfig = (Map<String, Map<String, Object>>) servConfig.get(PROFESSIONAL_SERV_ITEM_KEY);
        //获取医生原来的服务
        Object servObj=doctorListSearchSuppor.getParamContext().get(SERV_PARAM_KEY);
        log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter,servObj:{}", JsonUtil.toJSONString(servObj));
        if(servObj == null){
            log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter,获取上下文 医生服务参数为空");
            return;
        }
        Map<Long,List<Services> > doctServMap= (Map<Long, List<Services>>) servObj;
        //新引流需求-切量逻辑 需要返回门诊大厅视频的sku信息
        if(grayResult(doctorListSearchSuppor)){
            for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
                List<Services> originSerList=doctServMap.get(doctorListItemDto.getDoctorId());
                log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter,doctorInfo:{},servInfo:{}", JsonUtil.toJSONString(doctorListItemDto),JsonUtil.toJSONString(originSerList));
                if(CollectionUtil.isEmpty(originSerList) ){
                    log.error("HallAfterSeachPostUnit,docId:{},对应的服务为空",doctorListItemDto.getDoctorId());
                    continue;
                }
                //如果说没有门诊大厅的标签，就不需要展示,
                if (doctorListItemDto.getPatientHallInfo() == null || doctorListItemDto.getPatientHallInfo().getServiceType() == null
                        ) {
                    continue;
                }
                //找到配置的门诊图文服务
                boolean isTextDoc=ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorListItemDto.getPatientHallInfo().getServiceType());
                Services hallTextServ =!isTextDoc?null:originSerList.stream().filter(servItem -> {
                    if (StringUtil.isEmpty(servItem.getSceneCode()) || servItem.getServiceTypeId() == null
                            || servItem.getBusinessTypeId() == null) {
                        return false;
                    }
                    String serviceKey = servItem.getServiceTypeId() + "-" + servItem.getBusinessTypeId() + "-" + servItem.getSceneCode();
                    //先判断图文服务
                    if (!doctorServiceConfig.containsKey(serviceKey)) {
                        return false;
                    }
                    servItem.setServiceTypeName(doctorServiceConfig.get(serviceKey).get(SERV_NAME_KEY).toString());
                    Integer busScene= ConvertUtils.convertToInt(doctorServiceConfig.get(serviceKey).get(SERV_BUS_SCENE_KEY),null);
                    servItem.setBusinessScene(busScene);
                    log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter,找到门诊大厅服务的skuId:{},doctorId:{}",servItem.getSkuId(),doctorListItemDto.getDoctorId());
                    return true;
                }).findFirst().orElse(null);
                if (hallTextServ != null) {
                    doctorListItemDto.setServiceList(Arrays.asList(hallTextServ));
                    continue;
                }
                //再判断是否视频服务
                if(phoneServiceConfig == null || phoneServiceConfig.isEmpty()){
                    continue;
                }
                List<Services> arraList = isTextDoc?null:originSerList.stream().filter(servItem -> {
                    if (StringUtil.isEmpty(servItem.getSceneCode()) || servItem.getServiceTypeId() == null
                            || servItem.getBusinessTypeId() == null) {
                        return false;
                    }
                    String serviceKey = servItem.getServiceTypeId() + "-" + servItem.getBusinessTypeId() + "-" + servItem.getSceneCode();
                    if (!phoneServiceConfig.containsKey(serviceKey)) {
                        return false;
                    }
                    Integer busScene= ConvertUtils.convertToInt(phoneServiceConfig.get(serviceKey).get(SERV_BUS_SCENE_KEY),null);
                    servItem.setBusinessScene(busScene);
                    servItem.setServiceTypeName(phoneServiceConfig.get(serviceKey).get(SERV_NAME_KEY).toString());
                    log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter,找到门诊大厅服务的skuId:{},doctorId:{}",servItem.getSkuId(),doctorListItemDto.getDoctorId());
                    return true;
                }).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(arraList)) {
                    doctorListItemDto.setServiceList(arraList);
                    continue;
                }
            }
            return;
        }
        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            List<Services> originSerList=doctServMap.get(doctorListItemDto.getDoctorId());
            log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter,doctorInfo:{},servInfo:{}", JsonUtil.toJSONString(doctorListItemDto),JsonUtil.toJSONString(originSerList));
            if(CollectionUtil.isEmpty(originSerList) ){
                log.error("HallAfterSeachPostUnit,docId:{},对应的服务为空",doctorListItemDto.getDoctorId());
                continue;
            }
            //如果说没有门诊大厅的标签，就不需要展示,
            if (doctorListItemDto.getPatientHallInfo() == null || doctorListItemDto.getPatientHallInfo().getServiceType() == null
                    || !ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorListItemDto.getPatientHallInfo().getServiceType())) {
                continue;
            }
            //找到配置的门诊大厅的服务
            Services hallTextServ = originSerList.stream().filter(servItem -> {
                if (StringUtil.isEmpty(servItem.getSceneCode()) || servItem.getServiceTypeId() == null
                        || servItem.getBusinessTypeId() == null) {
                    return false;
                }
                String serviceKey = servItem.getServiceTypeId() + "-" + servItem.getBusinessTypeId() + "-" + servItem.getSceneCode();
                //配置中不存在当前服务，跳过当前循环
                if (!doctorServiceConfig.containsKey(serviceKey)) {
                    return false;
                }
                Integer busScene= ConvertUtils.convertToInt(doctorServiceConfig.get(serviceKey).get(SERV_BUS_SCENE_KEY),null);
                servItem.setBusinessScene(busScene);
                //优先判断图文
                servItem.setServiceTypeName(doctorServiceConfig.get(serviceKey).get(SERV_NAME_KEY).toString());
                log.info("HallAfterSeachPostUnit 组件 buildDoctorListInfoAfter,找到门诊大厅服务的skuId:{},doctorId:{}",servItem.getSkuId(),doctorListItemDto.getDoctorId());
                return true;
            }).findFirst().orElse(null);
            if (hallTextServ == null) {
                continue;
            }
            doctorListItemDto.setServiceList(Arrays.asList(hallTextServ));
        }
    }
}
