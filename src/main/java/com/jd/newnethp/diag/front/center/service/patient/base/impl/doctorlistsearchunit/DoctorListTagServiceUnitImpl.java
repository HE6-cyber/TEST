package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.DoctorListUnitBO;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生列表页 新标签组件
 * 该组件已过时，请使用最新组件
 *
 * https://cf.jd.com/pages/viewpage.action?pageId=880265468
 * @author liujiangshan1
 * @date 2022/06/30
 */
@Deprecated
@Slf4j
@Component(DoctorListTagServiceUnitImpl.UNIT_NAME)
public class DoctorListTagServiceUnitImpl implements DoctorListSearchServiceUnit {

    /**
     * 组件名称
     */
    public static final String UNIT_NAME="doctorListTag";

    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorListTag_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        log.info("DoctorListTagServiceUnitImpl,doctorListTag 组件执行");
        if(CollectionUtil.isEmpty(doctorListItemDtos)){
            return;
        }
        String pin=StringUtil.isEmpty(doctorListSearchSuppor.getPin())? GrayscaleConstants.DEFAULT_NULL_PIN:doctorListSearchSuppor.getPin();
        if(!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_DOCTOR_ONLINE_PIC_SWITCH,pin,true)){
            log.info("DoctorListOnlineTagServiceUnitImpl 不满足切量返回");
            return ;
        }
        // 获取配置的展示标签
        String tagConfig =
                JsonUtil.toJSONString(doctorListSearchSuppor.getDoctorListConfig().get(UNIT_NAME));
        if (StringUtil.isEmpty(tagConfig)) {
            log.error("DoctorListTagServiceUnitImpl buildDoctorListInfo failed,the ducc config is null!!!");
            return;
        }
        DoctorListUnitBO.DoctorListTagBO configBo=JsonUtil.parseObject(tagConfig,DoctorListUnitBO.DoctorListTagBO.class);
        if(configBo == null){
            log.error("DoctorListTagServiceUnitImpl buildDoctorListInfo failed,the ducc configBo is null!!!");
            return;
        }
        //获取当前用户的省市code
        Division userDivison=getDivison(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LNG),doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LAT));
        //查询医院信息，判断是否是本地医生
        Map<Long, HospitalDetailInfoClientDTO> hospiatalMap= (userDivison==null)?Collections.emptyMap():hospitalBaseSearchGWExportRpc.queryHospitalInfoMapById(doctorInfoDtoMap.values().stream().map(DoctorInfoDTO::getHospitalId).distinct().collect(Collectors.toList()));
        //循环处理，主数据返回了标签，这边新增了标签，ducc配置了标签，优先以ducc配置的标签显示为主，没有返回则不显示
        doctorListItemDtos.forEach((originDoctoritem)->{
            DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(originDoctoritem.getDoctorId());
            if(doctorInfoDto == null){
                return;
            }
            //初始化对象
            if(originDoctoritem.getDoctorInfo() == null){
                synchronized (originDoctoritem){
                    if(originDoctoritem.getDoctorInfo() == null){
                        DoctorBaseInfoDTO doctorBaseInfoDto = new DoctorBaseInfoDTO();
                        BeanUtils.copyProperties(doctorInfoDto, doctorBaseInfoDto);
                        originDoctoritem.setDoctorInfo(doctorBaseInfoDto);
                    }
                }
            }
            List<DoctorTagSearchDTO> doctorTagList= Optional.ofNullable(doctorInfoDto.getDoctorTagSearchDTOMap()).orElse(Collections.emptyMap())
                    .entrySet().stream().flatMap(entryItem->{return entryItem.getValue().stream();}).collect(Collectors.toList());

            //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
            boolean isExclueHospital=configBo.getExclueHospital().contains(String.valueOf(doctorInfoDto.getHospitalId()));
            HospitalDetailInfoClientDTO hospital=hospiatalMap.get(doctorInfoDto.getHospitalId());
            boolean isLocalDoctor=!isExclueHospital && hospital!=null && hospital.getProvinceId()!=null && userDivison!=null &&String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
            //设置第一层标签,
            List<DoctorTagDTO> firstTagList =configBo.getFirstTags().stream().filter(tagConfigItem->{ return filterTag(doctorInfoDto,doctorTagList,tagConfigItem,isLocalDoctor);}).map(tagConfigItem->{
                DoctorTagDTO dto=new DoctorTagDTO();
                BeanUtils.copyProperties(tagConfigItem,dto);
                return dto;
            }).sorted(Comparator.comparing(DoctorTagDTO::getTagSort)).collect(Collectors.toList());
            //设置二层标签
            List<DoctorTagDTO> secondTagList =configBo.getSecondTags().stream().filter(tagConfigItem->{ return filterTag(doctorInfoDto,doctorTagList,tagConfigItem,isLocalDoctor);}).map(tagConfigItem->{
                DoctorTagDTO dto=new DoctorTagDTO();
                BeanUtils.copyProperties(tagConfigItem,dto);
                return dto;
            }).sorted(Comparator.comparing(DoctorTagDTO::getTagSort)).collect(Collectors.toList());
            log.debug("DoctorListTagServiceUnitImpl,医生id:{},标签1:{},标签2:{}",originDoctoritem.getDoctorId(),JsonUtil.toJSONString(firstTagList),JsonUtil.toJSONString(secondTagList));
            originDoctoritem.getDoctorInfo().setFirstTagList(firstTagList);
            originDoctoritem.getDoctorInfo().setSecondTagList(secondTagList);
        });

    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorListTag", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        if(CollectionUtil.isEmpty(doctorItemList)){
            return;
        }
        String pin=StringUtil.isEmpty(doctorListSearchSuppor.getPin())? GrayscaleConstants.DEFAULT_NULL_PIN:doctorListSearchSuppor.getPin();
        if(!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_DOCTOR_ONLINE_PIC_SWITCH,pin,true)){
            log.info("doctor_list_frame_doctorListTag componentExecute->不满足切量返回");
            return ;
        }
        // 获取配置的展示标签
        String tagConfig =
                JsonUtil.toJSONString(doctorListSearchSuppor.getDoctorListConfig().get(UNIT_NAME));
        if (StringUtil.isEmpty(tagConfig)) {
            log.warn("doctor_list_frame_doctorListTag componentExecute failed,the ducc config is null!!!");
            return;
        }
        DoctorListUnitBO.DoctorListTagBO configBo=JsonUtil.parseObject(tagConfig,DoctorListUnitBO.DoctorListTagBO.class);
        if(configBo == null){
            log.warn("doctor_list_frame_doctorListTag componentExecute failed,the ducc configBo is null!!!");
            return;
        }
        //获取当前用户的省市code
        Division userDivison=getDivison(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LNG),doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LAT));
        //查询医院信息，判断是否是本地医生
        Map<Long, HospitalDetailInfoClientDTO> hospiatalMap= (userDivison==null)?Collections.emptyMap():hospitalBaseSearchGWExportRpc.queryHospitalInfoMapById(doctorInfoMap.values().stream().map(DoctorDetailInfoDTO::getHospitalId).distinct().collect(Collectors.toList()));
        //循环处理，主数据返回了标签，这边新增了标签，ducc配置了标签，优先以ducc配置的标签显示为主，没有返回则不显示
        doctorItemList.forEach((originDoctoritem)->{
            DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(originDoctoritem.getDoctorId());
            if(doctorInfoDto == null){
                return;
            }
            //初始化对象
            if(originDoctoritem.getDoctorInfo() == null){
                synchronized (originDoctoritem){
                    if(originDoctoritem.getDoctorInfo() == null){
                        DoctorBaseInfoDTO doctorBaseInfoDto = new DoctorBaseInfoDTO();
                        BeanUtils.copyProperties(doctorInfoDto, doctorBaseInfoDto);
                        originDoctoritem.setDoctorInfo(doctorBaseInfoDto);
                    }
                }
            }
            List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO> doctorTagList= Optional.ofNullable(doctorInfoDto.getDoctorTagSearchDTOMap()).orElse(Collections.emptyMap())
                    .entrySet().stream().flatMap(entryItem->{return entryItem.getValue().stream();}).collect(Collectors.toList());

            //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
            boolean isExclueHospital=configBo.getExclueHospital().contains(String.valueOf(doctorInfoDto.getHospitalId()));
            HospitalDetailInfoClientDTO hospital=hospiatalMap.get(doctorInfoDto.getHospitalId());
            boolean isLocalDoctor=!isExclueHospital && hospital!=null && hospital.getProvinceId()!=null && userDivison!=null &&String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
            //设置第一层标签,
            List<DoctorTagDTO> firstTagList =configBo.getFirstTags().stream().filter(tagConfigItem->{ return this.filterTagNew(doctorInfoDto,doctorTagList,tagConfigItem,isLocalDoctor);}).map(tagConfigItem->{
                DoctorTagDTO dto=new DoctorTagDTO();
                BeanUtils.copyProperties(tagConfigItem,dto);
                return dto;
            }).sorted(Comparator.comparing(DoctorTagDTO::getTagSort)).collect(Collectors.toList());
            //设置二层标签
            List<DoctorTagDTO> secondTagList =configBo.getSecondTags().stream().filter(tagConfigItem->{ return this.filterTagNew(doctorInfoDto,doctorTagList,tagConfigItem,isLocalDoctor);}).map(tagConfigItem->{
                DoctorTagDTO dto=new DoctorTagDTO();
                BeanUtils.copyProperties(tagConfigItem,dto);
                return dto;
            }).sorted(Comparator.comparing(DoctorTagDTO::getTagSort)).collect(Collectors.toList());
            log.debug("DoctorListTagServiceUnitImpl,医生id:{},标签1:{},标签2:{}",originDoctoritem.getDoctorId(),JsonUtil.toJSONString(firstTagList),JsonUtil.toJSONString(secondTagList));
            originDoctoritem.getDoctorInfo().setFirstTagList(firstTagList);
            originDoctoritem.getDoctorInfo().setSecondTagList(secondTagList);
        });
    }

    private boolean filterTagNew(DoctorDetailInfoDTO doctorInfoDto, List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO> doctorTagList, DoctorListUnitBO.TagBO tagConfigItem, boolean isLocalDoctor) {
        //是否三甲
        if(Objects.nonNull(doctorInfoDto.getHospitalGradeId()) && doctorInfoDto.getHospitalGradeId() == 3 && "hospitalGradeId".equals(tagConfigItem.getTagField())){
            return true;
        }
        //是否开方
        if(Objects.nonNull(doctorInfoDto.getOpenRx()) && doctorInfoDto.getOpenRx() && "openRx".equals(tagConfigItem.getTagField())){
            return true;
        }
        //不可开方
        if(Objects.nonNull(doctorInfoDto.getOpenRx()) && !doctorInfoDto.getOpenRx() && "notOpenRx".equals(tagConfigItem.getTagField())){
            return true;
        }
        //判断主数据返回的标签
        if(this.containsTagNew(doctorTagList,tagConfigItem.getTagField())){
            return true;
        }
        //判断医生是否是本地医生
        if(isLocalDoctor && DoctorCompConstants.DOCTOR_TAG_FILED_LOCAL.equals(tagConfigItem.getTagField())){
            return true;
        }
        //如果即时名医并且是力荐，不返回力荐
        if(doctorInfoDto.getFamous()!=null && doctorInfoDto.getFamous() && doctorInfoDto.getFullRecommend()!=null && doctorInfoDto.getFullRecommend()!=null && DoctorCompConstants.DOCTOR_TAG_FILED_FULL_RECOMMEND.equals(tagConfigItem.getTagField())){
            return false;
        }
        //是否名医
        if(doctorInfoDto.getFamous()!=null && doctorInfoDto.getFamous() && DoctorCompConstants.DOCTOR_TAG_FILED_FAMOUS.equals(tagConfigItem.getTagField()) ){
            return true;
        }
        //是否力荐
        if(doctorInfoDto.getFullRecommend()!=null && doctorInfoDto.getFullRecommend() && DoctorCompConstants.DOCTOR_TAG_FILED_FULL_RECOMMEND.equals(tagConfigItem.getTagField())){
            return true;
        }
        return false;
    }

    private boolean containsTagNew(List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO> doctorTagList, String tagField) {
        if(tagField == null || doctorTagList == null){
            return false;
        }
        for(com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO dto: doctorTagList){
            if(tagField.equals(String.valueOf(dto.getDictionaryId()))){
                return true;
            }
        }
        return false;
    }

    public  boolean filterTag(DoctorInfoDTO doctorInfoDto,List<DoctorTagSearchDTO> doctorTagList,DoctorListUnitBO.TagBO tagConfigItem,boolean isLocalDoctor){
        //是否三甲
        if(Objects.nonNull(doctorInfoDto.getHospitalGradeId()) && doctorInfoDto.getHospitalGradeId() == 3 && "hospitalGradeId".equals(tagConfigItem.getTagField())){
            return true;
        }
        //是否开方
        if(Objects.nonNull(doctorInfoDto.getOpenRx()) && doctorInfoDto.getOpenRx() && "openRx".equals(tagConfigItem.getTagField())){
            return true;
        }
        //不可开方
        if(Objects.nonNull(doctorInfoDto.getOpenRx()) && !doctorInfoDto.getOpenRx() && "notOpenRx".equals(tagConfigItem.getTagField())){
            return true;
        }
        //判断主数据返回的标签
        if(containsTag(doctorTagList,tagConfigItem.getTagField())){
            return true;
        }
        //判断医生是否是本地医生
        if(isLocalDoctor && DoctorCompConstants.DOCTOR_TAG_FILED_LOCAL.equals(tagConfigItem.getTagField())){
            return true;
        }
        //如果即时名医并且是力荐，不返回力荐
        if(doctorInfoDto.getFamous()!=null && doctorInfoDto.getFamous() && doctorInfoDto.getFullRecommend()!=null && doctorInfoDto.getFullRecommend()!=null && DoctorCompConstants.DOCTOR_TAG_FILED_FULL_RECOMMEND.equals(tagConfigItem.getTagField())){
            return false;
        }
        //是否名医
        if(doctorInfoDto.getFamous()!=null && doctorInfoDto.getFamous() && DoctorCompConstants.DOCTOR_TAG_FILED_FAMOUS.equals(tagConfigItem.getTagField()) ){
            return true;
        }
        //是否力荐
        if(doctorInfoDto.getFullRecommend()!=null && doctorInfoDto.getFullRecommend() && DoctorCompConstants.DOCTOR_TAG_FILED_FULL_RECOMMEND.equals(tagConfigItem.getTagField())){
            return true;
        }
        return false;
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


    public Division getDivison(Object lng,Object lat){
        if(lng == null || lat == null){
            return null;
        }
        Double lngConv=null;
        Double latConv=null;
        try{
            lngConv=Double.valueOf(lng.toString());
            latConv=Double.valueOf(lat.toString());
        }catch (Exception e){
            log.info("DoctorListTagServiceUnitImpl,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }

}
