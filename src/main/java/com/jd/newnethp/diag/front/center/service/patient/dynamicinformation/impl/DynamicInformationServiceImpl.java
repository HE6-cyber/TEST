package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CurrentContentFrontDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.base.DynamicInformationAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildServiceV2;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.*;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.in.diag.export.im.query.IMQueryParamDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/6/9 22:01
 */
@Service
public class DynamicInformationServiceImpl implements DynamicInformationService {
    private Logger logger = LogUtil.getLogger(getClass());
    @Resource
    private DuccUtil duccUtil;
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;
    @Autowired
    private Map<String, DynamicInformationBuildService> dynamicInformationBuildService;

    @Autowired
    private Map<String, DynamicInformationBuildServiceV2> dynamicInformationBuildServiceV2;
    @Autowired
    private DynamicInformationAsyncService dynamicInformationAsyncService;
    @Override
    public DynamicInformationDTO getDynamicInformation(DynamicInformationParam dynamicInformationParam) {

        Boolean dynamicInformationSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_INFORMATION_SWITCH, false);
        if(dynamicInformationSwitch){
            DynamicInformationDTO dynamicInformation = new DynamicInformationDTO();

            String pageFrom = dynamicInformationParam.getPageFrom();
            if(StringUtil.isBlank(pageFrom)){
                dynamicInformationParam.setPageFrom("default");
            }

            // 获取动态数据统一配置
            String dynamicCommonConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_COMMON_CONFIG,"");
            DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO = JSONObject.parseObject(dynamicCommonConfig, DynamicInformationConfigV3DTO.class);

            // 动态数据页面组件
            String dynamicPageComponent = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_PAGE_COMPONENT+dynamicInformationParam.getPageFrom(),"");
            List<PageComponentV3DTO> pageComponentV3DTOs = JsonUtil.parseObject(dynamicPageComponent, new TypeReference<List<PageComponentV3DTO>>() {});
            buildDynamicInformationDTO(dynamicInformation,pageComponentV3DTOs,dynamicInformationConfigV3DTO,dynamicInformationParam);
            return dynamicInformation;
        }else{
            //获取ducc配置
            String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_INFORMATION_CONFIG_V2,"");
            DynamicInformationConfigDTO dynamicInformationConfigDTO = JSONObject.parseObject(config, DynamicInformationConfigDTO.class);
            Map<String, List<String>> pageFromMap = dynamicInformationConfigDTO.getPageFromMap();

            String pageFrom = dynamicInformationParam.getPageFrom();
            if(StringUtil.isBlank(pageFrom)){
                pageFrom= "default";
            }
            List<String> dynamicInformations = pageFromMap.get(pageFrom);
            //如果没有该页面来源没有配置，兜底到默认配置
            if (CollectionUtil.isEmpty(dynamicInformations)){
                pageFrom= "default";
                dynamicInformations = pageFromMap.get(pageFrom);
            }
            DynamicInformationDTO dynamicInformation = new DynamicInformationDTO();
            for (String information : dynamicInformations){
                DynamicInformationBuildService dynamicInformationBuildService = this.dynamicInformationBuildService.get(information);
                dynamicInformationBuildService.dynamicInformationBuild(information,dynamicInformationParam,dynamicInformationConfigDTO,dynamicInformation);
            }
            return dynamicInformation;
        }

    }

    @Override
    public DynamicInformationDTO getDynamicInformationFront(DynamicInformationParam dynamicInformationParam) {
        logger.info("getDynamicInformationFront dynamicInformationParam={}",JsonUtil.toJSONString(dynamicInformationParam));
        DynamicInformationDTO dynamicInformation = new DynamicInformationDTO();

        Boolean dynamicInformationSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_INFORMATION_SWITCH, false);

        if(dynamicInformationSwitch){
            // 获取动态数据统一配置
            String dynamicCommonConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_COMMON_CONFIG,"");
            DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO = JSONObject.parseObject(dynamicCommonConfig, DynamicInformationConfigV3DTO.class);

            // 动态数据页面组件
            String dynamicPageComponent = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_PAGE_COMPONENT+dynamicInformationParam.getPageFrom(),"");
            List<PageComponentV3DTO> pageComponentV3DTOs = JsonUtil.parseObject(dynamicPageComponent, new TypeReference<List<PageComponentV3DTO>>() {});


            buildDynamicInformationDTO(dynamicInformation,pageComponentV3DTOs,dynamicInformationConfigV3DTO,dynamicInformationParam);
        }else {
            //获取ducc配置
            String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_INFORMATION_CONFIG_V2,"");
            DynamicInformationConfigDTO dynamicInformationConfigDTO = JSONObject.parseObject(config, DynamicInformationConfigDTO.class);
            Map<String, List<String>> pageFromMap = dynamicInformationConfigDTO.getPageFromMap();
            List<String> dynamicInformations = pageFromMap.get(dynamicInformationParam.getPageFrom());
            logger.info("getDynamicInformationFront dynamicInformations={}",JsonUtil.toJSONString(dynamicInformations));
            if (CollectionUtil.isEmpty(dynamicInformations)){
                return null;
            }

            for (String information : dynamicInformations){
                logger.info("before information={}",information);
                DynamicInformationBuildService dynamicInformationBuildService = this.dynamicInformationBuildService.get(information);
                dynamicInformationBuildService.dynamicInformationBuild(information,dynamicInformationParam,dynamicInformationConfigDTO,dynamicInformation);
                logger.info("after information={},dynamicInformation={}",information,JsonUtil.toJSONString(dynamicInformation));
            }
        }
        return dynamicInformation;
    }

    @Override
    public List<CurrentContentFrontDTO> queryCurrentSessionList(String userPin, String tenantType,String startTime,String endTime) {
        List<CurrentContentFrontDTO> currentContentFrontDTOs = new ArrayList<>();
        try {
            IMQueryParamDTO iMQueryParamDTO = new IMQueryParamDTO();
            //端： 医生端传 TO_DOCTOR  、 患者端传  TO_PATIENT、 通讯录 TO_ABOOK
            iMQueryParamDTO.setApp("TO_PATIENT");
            iMQueryParamDTO.setPin(userPin);
            //租户
            ArrayList tenantTypes = new ArrayList();
            if(StringUtil.isBlank(tenantType)){
                tenantType= "JD8888";
            }
            tenantTypes.add(tenantType);
            iMQueryParamDTO.setTenantTypes(tenantTypes);

            //开始时间,结束时间
            Long longStartTime = TimeUtil.getLongTime(startTime);
            Double doubleStartTime = Double.valueOf(longStartTime);
            iMQueryParamDTO.setStartTime(doubleStartTime);

            Long longEndTime = TimeUtil.getLongTime(endTime);
            iMQueryParamDTO.setEndTime(longEndTime);

            // 是否查询@标记 和未读数
            iMQueryParamDTO.setAtFlag(false);
            iMQueryParamDTO.setUnreadFlag(false);

            List<CurrentContentDTO> currentContentDTOS = imQueryExportRpc.queryCurrentSessionList(iMQueryParamDTO);
            if(CollectionUtil.isNotEmpty(currentContentDTOS)){
                for (CurrentContentDTO currentContentDTO : currentContentDTOS){
                    CurrentContentFrontDTO currentContentFrontDTO = buildCurrentContentFrontDTO(currentContentDTO);
                    currentContentFrontDTOs.add(currentContentFrontDTO);
                }
            }
        }catch (Exception e){
            logger.error("DynamicInformationServiceImpl-->queryCurrentSessionList error",e);
        }
        return currentContentFrontDTOs;
    }

    public CurrentContentFrontDTO buildCurrentContentFrontDTO(CurrentContentDTO currentContentDTO){
        CurrentContentFrontDTO currentContentFrontDTO = new CurrentContentFrontDTO();

        currentContentFrontDTO.setUserPin(currentContentDTO.getUserPin());
        currentContentFrontDTO.setPatientName(currentContentDTO.getPatientName());
        currentContentFrontDTO.setDoctorName(currentContentDTO.getDoctorName());
        currentContentFrontDTO.setDoctorTitle(currentContentDTO.getDoctorTitle());
        currentContentFrontDTO.setDoctorPortrait(currentContentDTO.getDoctorPortrait());
        currentContentFrontDTO.setHospital(currentContentDTO.getHospital());
        currentContentFrontDTO.setDepartment(currentContentDTO.getDepartment());
        currentContentFrontDTO.setTenantType(currentContentDTO.getTenantType());
        currentContentFrontDTO.setPrefix(currentContentDTO.getPrefix());
        currentContentFrontDTO.setSid(currentContentDTO.getSid());
        currentContentFrontDTO.setCurrentTime(currentContentDTO.getCurrentTime());

        return currentContentFrontDTO;
    }

    /**
     *
     * @param dynamicInformationDTO
     * @param pageComponentV3DTOs
     * @param dynamicInformationConfigV3DTO
     * @param dynamicInformationParam
     * @return
     */
    private DynamicInformationDTO buildDynamicInformationDTO(DynamicInformationDTO dynamicInformationDTO,List<PageComponentV3DTO> pageComponentV3DTOs,DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO,DynamicInformationParam dynamicInformationParam){
        Collection<Future<List<String>>> futures = new ArrayList<>();
        for (PageComponentV3DTO pageComponentV3DTO : pageComponentV3DTOs){
            logger.info("before component={}",JsonUtil.toJSONString(pageComponentV3DTO));
            Future<List<String>> listFuture = dynamicInformationAsyncService.dynamicInformationBuild(dynamicInformationDTO,pageComponentV3DTO,dynamicInformationConfigV3DTO,dynamicInformationParam,MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID));
            logger.info("after componentName={},dynamicInformation={}",pageComponentV3DTO.getComponentName(),JsonUtil.toJSONString(dynamicInformationDTO));
            futures.add(listFuture);
        }

        //阻塞主线程，等到其他线程返回结果才取消阻塞  超时时间设置为500毫秒
        for (Future<List<String>> future : futures) {
            try {
                List<String> strings = future.get(500, TimeUnit.MILLISECONDS);
                buildDynamicInformation(dynamicInformationDTO,strings);
            } catch (Exception e) {
                logger.error("LocalLifeServiceImpl-->getDoctorDetailDataForLocalLifeBatch --> future.get", e);
            }
        }

        return dynamicInformationDTO;
    }


    /**
     * 构建动态信息最终数据
     * @param dynamicInformation
     * @param dynamicInformationList
     */
    public void buildDynamicInformation(DynamicInformationDTO dynamicInformation,List<String> dynamicInformationList){

        //打乱后的数据
        if(CollectionUtils.isEmpty(dynamicInformation.getHybridInformation())){
            Set<String> informationSet = new HashSet<String>();
            informationSet.addAll(dynamicInformationList);
            dynamicInformation.setHybridInformation(informationSet);
        }else {
            dynamicInformation.getHybridInformation().addAll(dynamicInformationList);
        }

        //原数据顺序返回
        if(CollectionUtils.isEmpty(dynamicInformation.getTotalInformation())){
            List<String> list = new ArrayList<String>();
            list.addAll(dynamicInformationList);
            dynamicInformation.setTotalInformation(list);
        }else {
            dynamicInformation.getTotalInformation().addAll(dynamicInformationList);
        }
    }
}
