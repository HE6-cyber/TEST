package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScanDoctorConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.DoctorListUnitBO;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生列表页 新标签组件
 * 判断是否在线，根据不同的医生类型调用接口
 * https://cf.jd.com/pages/viewpage.action?pageId=880265468
 * @author liujiangshan1
 * @date 2022/06/30
 */
@Slf4j
@Component(DoctorListOnlineTagServiceUnitImpl.UNIT_NAME)
public class DoctorListOnlineTagServiceUnitImpl implements DoctorListSearchServiceUnit {

    /**
     * 组件名称
     */
    public static final String UNIT_NAME="doctorListOnline";

    @Autowired
    private DoctorActiveService doctorActiveService;

    @Autowired
    private GrayscaleService grayscaleService;

    @Resource
    private VegaService vegaService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorListOnline_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        log.info("DoctorListOnlineTagServiceUnitImpl,doctorListTag 组件执行");
        if(CollectionUtil.isEmpty(doctorListItemDtos)){
            return;
        }
        String pin=StringUtil.isEmpty(doctorListSearchSuppor.getPin())? GrayscaleConstants.DEFAULT_NULL_PIN:doctorListSearchSuppor.getPin();
        if(!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_DOCTOR_ONLINE_PIC_SWITCH,pin,true)){
            log.info("DoctorListOnlineTagServiceUnitImpl 不满足切量返回");
            return;
        }
        // 获取配置的展示标签
        String tagConfig =
                JsonUtil.toJSONString(doctorListSearchSuppor.getDoctorListConfig().get(UNIT_NAME));
        if (StringUtil.isEmpty(tagConfig)) {
            log.error("DoctorListOnlineTagServiceUnitImpl buildDoctorListInfo failed,the ducc config is null!!!");
            return;
        }
        DoctorListUnitBO.TagBO configBo=JsonUtil.parseObject(tagConfig,DoctorListUnitBO.TagBO.class);
        if(configBo == null){
            log.error("DoctorListOnlineTagServiceUnitImpl buildDoctorListInfo failed,the ducc configBo is null!!!");
            return;
        }
        //兼职医生在线状态，全职医生在线状态
        List<Long> fullTimeDoctorIdList=doctorInfoDtoMap.values().stream().filter(item->{return Integer.valueOf(2).equals(item.getJobType());}).map(DoctorInfoDTO::getDoctorId).collect(Collectors.toList());
        List<Long> partTimeDoctorIdList=doctorInfoDtoMap.values().stream().filter(item->{return Integer.valueOf(1).equals(item.getJobType());}).map(DoctorInfoDTO::getDoctorId).collect(Collectors.toList());
        Map<Long,Boolean> doctorOnlineMap=doctorActiveService.queryDoctorIsOnline(fullTimeDoctorIdList,partTimeDoctorIdList);
        //判断是否展示在线
        doctorListItemDtos.forEach(originDoctorItem->{
            DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(originDoctorItem.getDoctorId());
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
            List<DoctorTagSearchDTO> doctorTagList= Optional.ofNullable(doctorInfoDto.getDoctorTagSearchDTOMap()).orElse(Collections.emptyMap())
                    .entrySet().stream().flatMap(entryItem->{return entryItem.getValue().stream();}).collect(Collectors.toList());

            if(containsTag(doctorTagList, DoctorCompConstants.ONLINE_BLACK_DICTORY_ID)){
                //判断是否展示在线标签,如果在黑名单，不展示
                log.error("DoctorListOnlineTagServiceUnitImpl buildDoctorListInfo failed,医生在线黑名单,docId:{}",originDoctorItem.getDoctorId());
                return ;
            }
            Boolean isOnline=doctorOnlineMap.get(originDoctorItem.getDoctorId());
            if(isOnline!=null && isOnline){
                DoctorTagDTO dto=new DoctorTagDTO();
                BeanUtils.copyProperties(configBo,dto);
                originDoctorItem.getDoctorInfo().setOnlineTag(dto);
                originDoctorItem.getDoctorInfo().setOnline(ScanDoctorConstants.DOCTOR_ON_LINE);
            }
        });

    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorListOnline", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {

        try {
            // 医生列表增加限时优惠显示 定向问诊优惠组件的展示逻辑处理 当前医生服务不可用该优惠券，则不展示该标签
            Map<String, Object> param = new HashMap<>();
            param.put("doctorInfoMap", doctorInfoMap);
            param.put("doctorListSearchSuppor", doctorListSearchSuppor);
            param.put("doctorItemList", doctorItemList);
            log.info("DoctorListOnlineTagServiceUnitImpl->execute-FrontFassDoctorListOnlineTagServiceUnitScript-param={}", JsonUtil.toJSONString(param));
            // 调用优惠信息组件
            Object res = vegaService.executeScript("FrontFassDoctorListOnlineTagServiceUnitScript", param);
            log.info("DoctorListOnlineTagServiceUnitImpl->execute-FrontFassDoctorListOnlineTagServiceUnitScript-res={}", JsonUtil.toJSONString(res));
            if (Objects.nonNull(res)) {
                doctorItemList = ( List<DoctorListItemDTO> ) res;
            }
        } catch (Exception e) {
            log.error("DoctorListOnlineTagServiceUnitImpl->医生状态和忙碌信息组件处理异常=", e);
        }
    }

    public boolean containsTag(List<DoctorTagSearchDTO> doctorTagList,String tagFileId){
        if(tagFileId == null || doctorTagList == null){
            return false;
        }
        for(DoctorTagSearchDTO dto: doctorTagList){
            if(tagFileId.equals(String.valueOf(dto.getDictionaryId()))){
                return true;
            }
        }
        return false;
    }
}
