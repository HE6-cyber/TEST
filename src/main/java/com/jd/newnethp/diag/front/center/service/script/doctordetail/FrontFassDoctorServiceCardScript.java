package com.jd.newnethp.diag.front.center.service.script.doctordetail;


import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.ScaleSearchParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctordetail.DoctorDetailInfoService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDiagDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * 获取医生服务卡和相关内容，用于ai数字人底部服务展示
 * @author chaijin12
 * @date 2025-09-15
 */
public class FrontFassDoctorServiceCardScript extends SingletonScript {
    @Resource
    private DoctorDetailInfoService doctorDetailInfoService;

    @Resource
    private GrayscaleService grayscaleService;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private ScaleExportServiceRpc scaleExportServiceRpc;


    private static Logger logger = LogUtil.getLogger(FrontFassDoctorServiceCardScript.class);

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorServiceCardScript-> binding:{}",JsonUtil.toJSONStringWithDateFormat(binding));

        String tenantType = binding.getVariable("tenantType")!="" ? binding.getVariable("tenantType").toString() : null;
        String userPin = binding.getVariable("pin")!="" ? binding.getVariable("pin").toString() : null;
        Integer channel = binding.getVariable("channel")!="" ? Integer.valueOf(binding.getVariable("channel").toString()) : null;
        Long doctorId = binding.getVariable("doctorId")!="" ? Long.valueOf(binding.getVariable("doctorId").toString()) : null;
        String query = binding.getVariable("querySentence")!="" ? binding.getVariable("querySentence").toString() : null;

        if(tenantType==null || userPin==null || channel==null || doctorId==null){
            logger.info("DoctorServiceCardScript-> param invalid，tenantType：{},userPin:{},channel:{},doctorId:{}",tenantType,userPin,channel,doctorId);
            return null;
        }

        QueryDoctorDetailParam queryDoctorDetailParam = new QueryDiagDoctorDetailParam();
        queryDoctorDetailParam.setPin(userPin);
        queryDoctorDetailParam.setDoctorId(doctorId);
        queryDoctorDetailParam.setTenantId(tenantType);
        queryDoctorDetailParam.setChannel(channel);
        queryDoctorDetailParam.setDoctorDetailScence("AIDoctorServiceCard");
        queryDoctorDetailParam.setOnLineChannelName("nethp");
        DoctorDetailConfigDTO doctorDetailDTO = doctorDetailInfoService.getDoctorMainDetail(queryDoctorDetailParam);
        logger.info("DoctorServiceCardScript-> doctorDetailDTO:{}",JsonUtil.toJSONStringWithDateFormat(doctorDetailDTO));
        if(doctorDetailDTO==null || CollectionUtil.isEmpty(doctorDetailDTO.getServiceList())){
            return null;
        }
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setPageName("doctorServiceCard");
//        pageABTestDTO.setParamMap();
//        pageABTestDTO.setBoolDefaultValue();
        pageABTestDTO.setExperimenter(userPin);


        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctorId);
        doctorDetailClientParam.setTenantId(tenantType);
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
        Services aiTools = new Services();
        Map<String,Object> toolExtendInfo = new HashMap<>();
        switch (doctorBaseInfoClientDTO.getDepartId().intValue()){
            case 4:
                aiTools.setServiceTypeName("AI测肤");
                aiTools.setSkuLinkUrl("https://laputa.jd.com/aiCommonCheck/pages/index/index?fid=skinCheck");
                aiTools.setSkuImg("https://img14.360buyimg.com/imagetools/jfs/t1/342618/11/6179/2037/68d0ba26F74ae4706/c64a7ed69d8826dc.png");
                toolExtendInfo.put("type","tool");
                toolExtendInfo.put("button","去测评");
                // 前端埋点使用，无业务
                toolExtendInfo.put("serviceType",14);
                aiTools.setExtendInfo(toolExtendInfo);
                break;
            case 13:
                aiTools.setServiceTypeName("AI舌诊");
                aiTools.setSkuLinkUrl("https://laputa.jd.com/jdh-tongue-diagnose/diagnose/home?sourcechannelid=zhinengti&rephoto=1");
                aiTools.setSkuImg("https://img12.360buyimg.com/imagetools/jfs/t1/340408/39/13675/2043/68d0ba43F7337953d/e387654bc816448c.png");
                toolExtendInfo.put("type","tool");
                toolExtendInfo.put("button","去测评");
                // 前端埋点使用，无业务
                toolExtendInfo.put("serviceType",15);
                aiTools.setExtendInfo(toolExtendInfo);
                break;
            default:
                // 加白名单调用
                boolean isShow = grayscaleService.simpleGrayscale("doctorAgentScaleShow", userPin, false);
                if(isShow){
                    ScaleSearchParam scaleSearchParam = new ScaleSearchParam();
                    scaleSearchParam.setDoctorId(doctorId);
                    scaleSearchParam.setQuery(query);
                    List<ScaleInfoDTO> scaleInfoDTOS = scaleExportServiceRpc.searchScale(scaleSearchParam);
                    if(CollectionUtil.isNotEmpty(scaleInfoDTOS)){
                        aiTools.setServiceTypeName(scaleInfoDTOS.get(0).getScaleName());
                        aiTools.setSkuImg("https://img13.360buyimg.com/imagetools/jfs/t1/293278/36/18027/2507/68d0f663Ff4d2f408/28a1d104ec730966.png");
                        toolExtendInfo.put("type","clickSSE");
                        toolExtendInfo.put("button","去测评");
                        // 前端埋点使用，无业务
                        toolExtendInfo.put("serviceType",17);
                        Map<String,Object> customJsonData = Maps.newHashMap();
                        Map<String,Object> customBiz = Maps.newHashMap();
                        customBiz.put("bizCode","scaleTool_179");
                        List<Map<String,Object>> scaleInfoList = Lists.newArrayList();
                        scaleInfoDTOS.forEach(scaleInfoDTO -> {
                            Map<String,Object> scaleInfo = Maps.newHashMap();
                            scaleInfo.put("scaleId",scaleInfoDTO.getScaleId());
                            scaleInfoList.add(scaleInfo);
                        });
                        customBiz.put("scaleInfoList",scaleInfoList);
                        customJsonData.put("customBiz",customBiz);
                        toolExtendInfo.put("customJsonData",customJsonData);
                        aiTools.setExtendInfo(toolExtendInfo);
                    }else{
                        aiTools = null;
                    }
                }else{
                    aiTools = null;
                }

        }

        //Services
        Services healthProfile = new Services();
        //健康档案
        healthProfile.setServiceTypeName("健康档案");
        healthProfile.setSkuLinkUrl("https://laputa.healthjd.com/healthRecords/recordsInfo/healthAnalysis?tenantUnid=8888_3_hy-DoctorAgent_2_M2yYMq");
        healthProfile.setSkuImg("https://img10.360buyimg.com/imagetools/jfs/t1/325842/22/22941/1602/68d0ba53F5f63f932/9513c95408cef5bf.png");
        Map<String,Object> healthExtentInfo = new HashMap<>();
        healthExtentInfo.put("type","tool");
        healthExtentInfo.put("button","去查看");
        // 前端埋点使用，无业务
        healthExtentInfo.put("serviceType",16);
        healthProfile.setExtendInfo(healthExtentInfo);
        List<Services> serviceList = doctorDetailDTO.getServiceList();
        serviceList.forEach(services -> {
            // 非医处理
            if(!Objects.equals(doctorBaseInfoClientDTO.getProfessionType(),1)){
                Map<String, Object> extendInfo = services.getExtendInfo();
                if(MapUtils.isEmpty(extendInfo)){
                    extendInfo = Maps.newHashMap();
                }
                extendInfo.put("button","去咨询");
                services.setExtendInfo(extendInfo);
            }
        });
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
        if( pageTouchstoneResult.getGrayscaleResultBool()){
            if(aiTools!=null){
                if(serviceList.size()>2){
                    serviceList.add(2,aiTools);
                    serviceList.add(3,healthProfile);
                }else{
                    serviceList.add(aiTools);
                     serviceList.add(healthProfile);
                }
            }else{
                if(serviceList.size()>2){
                    serviceList.add(2,healthProfile);
                }else{
                    serviceList.add(healthProfile);
                }

            }
        }else{
            if(aiTools!=null){
                serviceList.add(aiTools);
            }
            serviceList.add(healthProfile);
        }


        Map<String,Object> result = new HashMap<>();
        result.put("serviceList",serviceList);
        result.put("abResult",pageTouchstoneResult);

        return result;


    }
}
