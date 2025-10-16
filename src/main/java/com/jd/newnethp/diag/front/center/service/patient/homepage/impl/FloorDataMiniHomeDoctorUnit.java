package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.HomeMiniPageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.DoctorListUnitBO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorDataWrapperUnit;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 * 处理 小程序 首页医生在线 和本地标签逻辑
 * @author liujiangshan1
 * @date 2022-07-04 22:29
 */
@Service
@Slf4j
public class FloorDataMiniHomeDoctorUnit implements FloorDataWrapperUnit {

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

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public void wrapperData(ParamContext paramContext) {
        log.info("FloorDataMiniHomeDoctorUnit,组件执行");
        if(paramContext == null){
            log.info("FloorDataMiniHomeDoctorUnit,上下文为空");
            return ;
        }
        String pin=paramContext.getParamObjOrDefault(FrontConstant.GW_PARAM_PIN, GrayscaleConstants.DEFAULT_NULL_PIN);
        if(!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_DOCTOR_ONLINE_PIC_SWITCH,pin,true)){
            log.info("FloorDataMiniHomeDoctorUnit,不符合切量");
            return;
        }
        List<HomeMiniPageDoctorDetailDTO> finalDocList= paramContext.getParamObj(DoctorCompConstants.MINI_HOME_RETURN_DATA_KEY);
        if(CollectionUtil.isEmpty(finalDocList)){
            log.info("FloorDataMiniHomeDoctorUnit,上下文数据为空,返回");
            return;
        }
        DoctorListUnitBO.HomeDoctorListTagBO configBo=duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.MINI_HOME_DOCTOR_TAG_CONFIG,DoctorListUnitBO.HomeDoctorListTagBO.class,null);
        if(configBo == null || !configBo.getEnable()){
            log.info("FloorDataMiniHomeDoctorUnit,配置为空或者不启用，返回,{}",configBo);
            return ;
        }
        List<DoctorInfoClientDTO> doctorDataList=doctorSearchRpc.queryDoctorInfoByIdList(finalDocList.stream().map(HomeMiniPageDoctorDetailDTO::getDoctorId).collect(Collectors.toList()), TenantTypeRelationEnum.JD_JD.getCode());
        Map<Long,DoctorInfoClientDTO> doctorDataMap=doctorDataList.stream().collect(Collectors.toMap(item->{return item.getDocId();}, Function.identity(),(k1,k2)->{return k1;}));
        //初始化
        List<Long> fullTimeDoctorIdList=doctorDataList.stream().filter(item->{return Integer.valueOf(2).equals(item.getJobType());}).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
        List<Long> partTimeDoctorIdList=doctorDataList.stream().filter(item->{return Integer.valueOf(1).equals(item.getJobType());}).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
        Map<Long,Boolean> doctorOnlineMap=(configBo.getOnline())?doctorActiveService.queryDoctorIsOnline(fullTimeDoctorIdList,partTimeDoctorIdList):Collections.emptyMap();
        //获取当前用户的省市code
        Division userDivison=getDivison(paramContext.getObject(DoctorCompConstants.PARAM_USER_LNG),paramContext.getObject(DoctorCompConstants.PARAM_USER_LAT));
        //查询医院信息
        Map<Long, HospitalDetailInfoClientDTO> hospiatalMap=(userDivison==null || !configBo.getInlocal())?Collections.emptyMap():hospitalBaseSearchGWExportRpc.queryHospitalInfoMapById(doctorDataList.stream().map(DoctorInfoClientDTO::getHospitalId).distinct().collect(Collectors.toList()));
        //
        finalDocList.forEach(originDoctorItem->{
            originDoctorItem.setHasInlocal(false);
            originDoctorItem.setHasOnline(false);
            DoctorInfoClientDTO doctorData=doctorDataMap.get(originDoctorItem.getDoctorId());
            if(doctorData == null){
                return;
            }
            List<DoctorTagClientDTO> doctorTagList= Optional.ofNullable(doctorData.getDoctorTagDTOMap()).orElse(Collections.emptyMap())
                    .entrySet().stream().flatMap(entryItem->{return entryItem.getValue().stream();}).collect(Collectors.toList());
            //判断是否展示在线标签,如果在黑名单，不展示
            if(!containsTag(doctorTagList, DoctorCompConstants.ONLINE_BLACK_DICTORY_ID)){
                Boolean isOnline=doctorOnlineMap.get(originDoctorItem.getDoctorId());
                if(isOnline!=null && isOnline){
                    originDoctorItem.setHasOnline(true);
                }
            }
            //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
            boolean isExclueHospital=configBo.getExclueHospital().contains(String.valueOf(doctorData.getHospitalId()));
            HospitalDetailInfoClientDTO hospital=hospiatalMap.get(doctorData.getHospitalId());
            boolean isLocalDoctor=!isExclueHospital && hospital!=null && hospital.getProvinceId()!=null && userDivison!=null && String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
            originDoctorItem.setHasInlocal(isLocalDoctor);
        });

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
            log.info("FloorDataMiniHomeDoctorUnit,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}
