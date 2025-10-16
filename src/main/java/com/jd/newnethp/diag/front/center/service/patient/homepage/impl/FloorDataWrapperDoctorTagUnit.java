package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.DoctorListUnitBO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorDataWrapperUnit;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 * 处理 首页医生在线 和本地标签逻辑
 * @author liujiangshan1
 * @date 2022-07-04 22:29
 */
@Service
@Slf4j
public class FloorDataWrapperDoctorTagUnit implements FloorDataWrapperUnit {

    @Autowired
    private DoctorActiveService doctorActiveService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;

    @Autowired
    private GrayscaleService  grayscaleService;

    @Override
    public void wrapperData(ParamContext paramContext) {
        log.info("FloorDataWrapperDoctorTagUnit,组件执行");
        if(paramContext == null){
            log.info("FloorDataWrapperDoctorTagUnit,上下文为空");
            return ;
        }
        String pin=paramContext.getParamObjOrDefault(FrontConstant.GW_PARAM_PIN, GrayscaleConstants.DEFAULT_NULL_PIN);
        if(!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_DOCTOR_ONLINE_PIC_SWITCH,pin,true)){
            log.info("FloorDataWrapperDoctorTagUnit,不符合切量");
            return;
        }
        //设置医生在线标签，设置医生本地标签
        List<HomePageDoctorDetailDTO> finalDocList= paramContext.getParamObj(DoctorCompConstants.HOME_RETURN_DATA_KEY);
        Map<Long, DoctorInfoDetailClientDTO> docotrDataMap=paramContext.getParamObj(DoctorCompConstants.PARAM_DOCTOR_BASE_INFO_MAP);
        if(CollectionUtil.isEmpty(finalDocList) || docotrDataMap == null){
            log.info("FloorDataWrapperDoctorTagUnit,上下文数据为空,返回");
            return;
        }
        DoctorListUnitBO.HomeDoctorListTagBO configBo=duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOME_DOCTOR_TAG_CONFIG,DoctorListUnitBO.HomeDoctorListTagBO.class,null);
        if(configBo == null || !configBo.getEnable()){
            log.info("FloorDataWrapperDoctorTagUnit,配置为空或者不启用，返回,{}",configBo);
            return ;
        }
        List<Long> fullTimeDoctorIdList=finalDocList.stream().filter(item->{return Integer.valueOf(2).equals(item.getJobType());}).map(HomePageDoctorDetailDTO::getDoctorId).collect(Collectors.toList());
        List<Long> partTimeDoctorIdList=finalDocList.stream().filter(item->{return Integer.valueOf(1).equals(item.getJobType());}).map(HomePageDoctorDetailDTO::getDoctorId).collect(Collectors.toList());
        Map<Long,Boolean> doctorOnlineMap=doctorActiveService.queryDoctorIsOnline(fullTimeDoctorIdList,partTimeDoctorIdList);
        //获取当前用户的省市code
        Division userDivison=getDivison(paramContext.getObject(DoctorCompConstants.PARAM_USER_LNG),paramContext.getObject(DoctorCompConstants.PARAM_USER_LAT));
        //查询医院信息，判断是否是本地医生
        Map<Long, HospitalDetailInfoClientDTO> hospiatalMap=(userDivison==null)?Collections.emptyMap():hospitalBaseSearchGWExportRpc.queryHospitalInfoMapById(finalDocList.stream().map(HomePageDoctorDetailDTO::getHospitalId).distinct().collect(Collectors.toList()));
        //
        finalDocList.forEach(originDoctorItem->{
            DoctorInfoDetailClientDTO doctorData=docotrDataMap.get(originDoctorItem.getDoctorId());
            if(doctorData == null){
                return;
            }
            List<DoctorTagClientDTO> doctorTagList= Optional.ofNullable(doctorData.getDoctorTagDTOMap()).orElse(Collections.emptyMap())
                    .entrySet().stream().flatMap(entryItem->{return entryItem.getValue().stream();}).collect(Collectors.toList());
            //判断是否展示在线标签,如果在黑名单，不展示
            if(!containsTag(doctorTagList, DoctorCompConstants.ONLINE_BLACK_DICTORY_ID)){
                Boolean isOnline=doctorOnlineMap.get(originDoctorItem.getDoctorId());
                if(isOnline!=null && isOnline){
                    DoctorTagDTO dto=new DoctorTagDTO();
                    BeanUtils.copyProperties(configBo.getOnlienTag(),dto);
                    originDoctorItem.setOnlineTag(dto);
                }
            }
            //替换本地标签，因为原来有本地标签逻辑,如果原来的逻辑动了，这块判断也要处理一下
            //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
            boolean isExclueHospital=configBo.getExclueHospital().contains(String.valueOf(originDoctorItem.getHospitalId()));
            HospitalDetailInfoClientDTO hospital=hospiatalMap.get(originDoctorItem.getHospitalId());
            boolean isLocalDoctor=!isExclueHospital && hospital!=null && hospital.getProvinceId()!=null && userDivison!=null && String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
            handleDoctorTag(isLocalDoctor,originDoctorItem);
        });

    }

    /**
     * 如果原来有本地标签,但是新的逻辑不是，那么需要删除，否则新加
     * @param isLocalDoctor
     * @param
     */
    private void handleDoctorTag(boolean isLocalDoctor, HomePageDoctorDetailDTO homePageDoctorDetailDTO) {
        if(homePageDoctorDetailDTO == null){
            return ;
        }
        if(CollectionUtil.isEmpty(homePageDoctorDetailDTO.getDoctorTagList())){
            if(isLocalDoctor){
                List<DoctorTagDTO> tagList=new ArrayList<>();
                DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                doctorTagDTO.setTagContent("本地");
                doctorTagDTO.setTagSort(2);
                doctorTagDTO.setTagType(4);
                doctorTagDTO.setTagField(DoctorCompConstants.DOCTOR_TAG_FILED_LOCAL);
                tagList.add(doctorTagDTO);
                homePageDoctorDetailDTO.setDoctorTagList(tagList);;
            }
            return ;
        }
        if(isLocalDoctor){
            DoctorTagDTO existLocalTag= homePageDoctorDetailDTO.getDoctorTagList().stream().filter(item->{return "本地".equals(item.getTagContent());}).findFirst().orElse(null);
            if(existLocalTag == null){
                DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                doctorTagDTO.setTagContent("本地");
                doctorTagDTO.setTagSort(2);
                doctorTagDTO.setTagType(4);
                doctorTagDTO.setTagField(DoctorCompConstants.DOCTOR_TAG_FILED_LOCAL);
                homePageDoctorDetailDTO.getDoctorTagList().add(doctorTagDTO);
            }
            if(existLocalTag !=null){
                existLocalTag.setTagField(DoctorCompConstants.DOCTOR_TAG_FILED_LOCAL);
            }
        }
        if(!isLocalDoctor){
           Iterator<DoctorTagDTO> iterator= homePageDoctorDetailDTO.getDoctorTagList().iterator();
           while(iterator.hasNext()){
               DoctorTagDTO tagDTO=iterator.next();
               if("本地".equals(tagDTO.getTagContent())){
                    iterator.remove();
               }
           }
        }

    }


    public boolean containsTag(List<DoctorTagClientDTO> doctorTagList,String tagFileId){
        if(tagFileId == null || doctorTagList == null){
            return false;
        }
        for(DoctorTagClientDTO dto: doctorTagList){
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
