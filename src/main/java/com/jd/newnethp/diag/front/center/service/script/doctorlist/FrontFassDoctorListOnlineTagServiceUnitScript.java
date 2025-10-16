package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScanDoctorConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.DoctorListUnitBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.diag.client.doctorstatus.dto.BusyIdleDto;
import com.jdh.nethp.doctor.diag.client.doctorstatus.param.BusyIdleParam;
import groovy.lang.Binding;
import org.springframework.beans.BeanUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生列表页 新标签组件
 * 判断是否在线，根据不同的医生类型调用接口  20250401新增是否忙碌的
 * @author liuxiaoye9
 * @date 2022/06/30
 */
public class FrontFassDoctorListOnlineTagServiceUnitScript extends SingletonScript {


    /**
     * 组件名称
     */
    public static final String UNIT_NAME="doctorListOnline";

    /**
     * 医生工作状态
     */
    @Resource
    private DoctorActiveService doctorActiveService;

    /**
     * 灰度
     */
    @Resource
    private GrayscaleService grayscaleService;

    /**
     * 医生忙碌状态服务
     */
    @Resource
    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassDoctorListOnlineTagServiceUnitScript.run-binding={}",JSONObject.toJSONString(binding));
        List<DoctorListItemDTO> doctorItemList = new ArrayList<>();
        try {

            if (binding.hasVariable("doctorItemList")) {
                doctorItemList = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            }
            DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
            if (binding.hasVariable("doctorListSearchSuppor")) {
                doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            }
            Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
            if (binding.hasVariable("doctorInfoMap")) {
                doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            }

            if(CollectionUtil.isEmpty(doctorItemList)){
                return null;
            }
            String pin=StringUtil.isEmpty(doctorListSearchSuppor.getPin())? GrayscaleConstants.DEFAULT_NULL_PIN:doctorListSearchSuppor.getPin();
            if(!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_DOCTOR_ONLINE_PIC_SWITCH,pin,true)){
                logger.info("FrontFassDoctorListOnlineTagServiceUnitScript ->componentExecute 不满足切量返回");
                return null;
            }
            // 获取配置的展示标签
            String tagConfig = JsonUtil.toJSONString(doctorListSearchSuppor.getDoctorListConfig().get(UNIT_NAME));
            if (StringUtil.isEmpty(tagConfig)) {
                logger.error("FrontFassDoctorListOnlineTagServiceUnitScript componentExecute failed,the ducc config is null!!!");
                return null;
            }
            DoctorListUnitBO.TagBO configBo=JsonUtil.parseObject(tagConfig,DoctorListUnitBO.TagBO.class);
            if(configBo == null){
                logger.error("FrontFassDoctorListOnlineTagServiceUnitScript componentExecute failed,the ducc configBo is null!!!");
                return null;
            }
            // 查询医生的忙碌或者在线状态  1是忙碌 3是在线
            Map<Long,BusyIdleDto> doctorBusyMap = queryDoctorBusyStatus(doctorInfoMap);
            logger.info("FrontFassDoctorListOnlineTagServiceUnitScript queryDoctorBusyStatus result:{}",JsonUtil.toJSONString(doctorBusyMap));
            //兼职医生在线状态，全职医生在线状态
            List<Long> fullTimeDoctorIdList=doctorInfoMap.values().stream().filter(item->{return Integer.valueOf(2).equals(item.getJobType());}).map(DoctorDetailInfoDTO::getDoctorId).collect(Collectors.toList());
            List<Long> partTimeDoctorIdList=doctorInfoMap.values().stream().filter(item->{return Integer.valueOf(1).equals(item.getJobType());}).map(DoctorDetailInfoDTO::getDoctorId).collect(Collectors.toList());
            Map<Long,Boolean> doctorOnlineMap=doctorActiveService.queryDoctorIsOnline(fullTimeDoctorIdList,partTimeDoctorIdList);
            //判断是否展示在线
            Map<Long, DoctorDetailInfoDTO> finalDoctorInfoMap = doctorInfoMap;
            doctorItemList.forEach(originDoctorItem->{
                DoctorDetailInfoDTO doctorInfoDto = finalDoctorInfoMap.get(originDoctorItem.getDoctorId());
                if(doctorInfoDto == null){
                    return;
                }
                //初始化对象
                if(originDoctorItem.getDoctorInfo() == null){
                    synchronized (originDoctorItem){
                        if(originDoctorItem.getDoctorInfo() == null){
                            DoctorBaseInfoDTO doctorBaseInfoDto = new DoctorBaseInfoDTO();
                            BeanUtils.copyProperties(doctorInfoDto, doctorBaseInfoDto);
                            originDoctorItem.setDoctorInfo(doctorBaseInfoDto);
                        }
                    }
                }
                List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO> doctorTagList= Optional.ofNullable(doctorInfoDto.getDoctorTagSearchDTOMap()).orElse(Collections.emptyMap())
                        .entrySet().stream().flatMap(entryItem->{return entryItem.getValue().stream();}).collect(Collectors.toList());

                Map<Integer, List<DoctorTagSearchDTO>> doctorTagSearchDTOMap = doctorInfoDto.getDoctorTagSearchDTOMap();
                Map<Long, DoctorTagSearchDTO> tagMap = Optional.ofNullable(doctorTagSearchDTOMap)
                        .orElseGet(Collections::emptyMap)
                        .values()
                        .stream()
                        .filter(Objects::nonNull)
                        .flatMap(List::stream)
                        .filter(Objects::nonNull)
                        .filter(dto -> dto.getDictionaryId() != null)
                        .collect(Collectors.toMap(
                                DoctorTagSearchDTO::getDictionaryId,
                                dto -> dto,
                                (oldValue, newValue) -> newValue // 相同key时保留新值
                        ));
                if(this.containsTagNew(doctorTagList, DoctorCompConstants.ONLINE_BLACK_DICTORY_ID)){
                    //判断是否展示在线标签,如果在黑名单，不展示
                    logger.error("FrontFassDoctorListOnlineTagServiceUnitScript buildDoctorListInfo failed,医生在线黑名单,docId:{}",originDoctorItem.getDoctorId());
                    if(tagMap.containsKey(10796L)){
                        originDoctorItem.getDoctorInfo().setAiTag(Boolean.TRUE);
                    }
                    return ;
                }
                Boolean isOnline=doctorOnlineMap.get(originDoctorItem.getDoctorId());

                // 获取医生是否忙碌的状态
//                Boolean isBusy = false;
                BusyIdleDto busyIdleDto= new BusyIdleDto();

                if(doctorBusyMap.containsKey(originDoctorItem.getDoctorId())){
                    busyIdleDto = doctorBusyMap.get(originDoctorItem.getDoctorId());
                    logger.info("FrontFassDoctorListOnlineTagServiceUnitScript busyIdleDto:{}",JsonUtil.toJSONString(busyIdleDto));
                }
                logger.info("FrontFassDoctorListOnlineTagServiceUnitScript busyBegin:{}",JsonUtil.toJSONString(busyIdleDto));
                if(busyIdleDto.getBusyIdleStatus() == 1){
                    DoctorTagDTO dto=new DoctorTagDTO();
                    dto.setTagContent("忙碌");
                    originDoctorItem.getDoctorInfo().setBusyTag(dto);
                    originDoctorItem.getDoctorInfo().setBusyStatus(ScanDoctorConstants.DOCTOR_BUSY_FLAG);
                }

                if(isOnline!=null && isOnline){
                    DoctorTagDTO dto=new DoctorTagDTO();
                    BeanUtils.copyProperties(configBo,dto);
                    originDoctorItem.getDoctorInfo().setOnlineTag(dto);
                    originDoctorItem.getDoctorInfo().setOnline(ScanDoctorConstants.DOCTOR_ON_LINE);
                }else{
                    // 2025-07-04 https://joyspace.jd.com/pages/3qO2YZ957sYgPG2aqEpO?commentId=1890149&selectedId=TbpOswiDtT5T058JBNmZ
                    // 新增一种医生自己设置在线状态的接口，这个接口在线的话也算在线。
                    if(busyIdleDto.getBusyIdleStatus() == 3){
                        DoctorTagDTO dto=new DoctorTagDTO();
                        BeanUtils.copyProperties(configBo,dto);
                        originDoctorItem.getDoctorInfo().setOnlineTag(dto);
                        originDoctorItem.getDoctorInfo().setOnline(ScanDoctorConstants.DOCTOR_ON_LINE);
                    }
                }

                if(tagMap.containsKey(10796L)){
                    originDoctorItem.getDoctorInfo().setAiTag(Boolean.TRUE);
                }
            });

            logger.info("DoctorListOnlineTagServiceUnitImpl ->componentExecute doctorItemList={}",JSONObject.toJSONString(doctorItemList));
        } catch (Exception e) {
            logger.error("FrontFassDoctorListOnlineTagServiceUnitScript run error", e);
        }
         return doctorItemList;
    }

    /**
     * 根据医生信息查询医生的忙碌状态。
     * @param doctorInfoMap 医生信息映射，key为医生ID，value为医生详细信息DTO。
     * @return 医生PIN与其忙碌状态的映射，key为医生PIN，value为忙碌状态（true表示忙碌，false表示空闲）。
     */
    private Map<Long, BusyIdleDto> queryDoctorBusyStatus(Map<Long, DoctorDetailInfoDTO> doctorInfoMap) {
        // 医生PIN-忙碌\\在线状态
        Map<Long, BusyIdleDto> map = new HashMap<>();
        // 医生的PIN和ID的映射
        Map<String, Long> relation = new HashMap<>();
        List<BusyIdleParam> busyIdleParamList = new ArrayList<>();
        doctorInfoMap.values().forEach(doctorInfoDTO -> {
            BusyIdleParam busyIdleParam = new BusyIdleParam();
            busyIdleParam.setDoctorPin(doctorInfoDTO.getDoctorPin());
            relation.put(doctorInfoDTO.getDoctorPin(),doctorInfoDTO.getDoctorId());
            busyIdleParam.setTenantType(doctorInfoDTO.getTenantId());
            busyIdleParamList.add(busyIdleParam);
        });
        List<BusyIdleDto> busyIdleDtoList = doctorWorkStatusExportServiceRpc.queryDoctorBusyIdleCurrentStatusByList(busyIdleParamList);
        if(CollectionUtil.isNotEmpty(busyIdleDtoList)){
            for (BusyIdleDto busyIdleDto : busyIdleDtoList){
//                boolean busyStatus = false;
//                if(busyIdleDto.getBusyIdleStatus() == 1){
//                    busyStatus = true;
//                }
                if(StringUtil.isNotBlank(busyIdleDto.getDoctorPin())){
                    map.put(relation.get(busyIdleDto.getDoctorPin()),busyIdleDto);
                }
            }
        }
        return map;
    }

    private boolean containsTagNew(List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO> doctorTagList, String tagFileId) {
        if(tagFileId == null || doctorTagList == null){
            return false;
        }
        for(com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO dto: doctorTagList){
            if(tagFileId.equals(String.valueOf(dto.getDictionaryId()))){
                return true;
            }
        }
        return false;
    }

}
