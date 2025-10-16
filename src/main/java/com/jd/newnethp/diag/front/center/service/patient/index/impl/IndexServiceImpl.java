package com.jd.newnethp.diag.front.center.service.patient.index.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommendQuery;
import com.jd.health.recommend.export.domain.RecommendDepartmentInfo;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertParam;
import com.jd.material.jsf.data.advert.AdvertResult;
import com.jd.material.jsf.service.AdvertInfoService;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.dto.HomePageDepartmentDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorRecommendRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.PageIndexService;
import com.jd.newnethp.diag.front.center.service.patient.index.IndexService;
import com.jd.newnethp.diag.front.center.service.rpc.Advert.AdvertInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.diag.front.center.service.utils.DeviceNumUtil;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class IndexServiceImpl implements IndexService {
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private DoctorRecommendRpc doctorRecommendRpc;

    @Resource
    private DuccUtil duccUtil;
    @Resource
    private PageIndexService pageIndexService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private AdvertInfoServiceRpc advertInfoServiceRpc;

    @Resource
    private ExecutorService doctorThreadPoolTaskExecutor;


    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;

    @Override
    public List<HomePageDepartmentDetailDTO> homePageInfoDepartmentDetail(String userPin) {
        DepartmentDoctorRecommendQuery departmentDoctorRecommendQuery = new DepartmentDoctorRecommendQuery();
        departmentDoctorRecommendQuery.setPin(userPin);
        DepartmentDoctorRecommend departmentDoctorRecommend = doctorRecommendRpc.getDepartmentDoctorRecommend(departmentDoctorRecommendQuery);
        if(null == departmentDoctorRecommend || CollectionUtil.isEmpty(departmentDoctorRecommend.getDepartmentList())){
            return null;
        }
        List<HomePageDepartmentDetailDTO> homePageDepartmentDetailDTOList = new ArrayList<>();
        JSONObject config = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOME_PAGE_DEPARTMENT_DETAIL_LIST, JSONObject.class, null);
        String defaultMoreDoctorButtonJumpUrl = null;
        if(config != null){
            defaultMoreDoctorButtonJumpUrl = config.getString("defaultMoreDoctorButtonJumpUrl");

            JSONArray departList = config.getJSONArray("departList");
            if(CollectionUtil.isNotEmpty(departList)){
                homePageDepartmentDetailDTOList = departList.toJavaList(HomePageDepartmentDetailDTO.class);
                for (HomePageDepartmentDetailDTO homePageDepartmentDetailDTO : homePageDepartmentDetailDTOList) {
                    if(homePageDepartmentDetailDTO.getDepartLevel() == 1){
                        homePageDepartmentDetailDTO.setMoreDoctorButtonJumpUrl(String.format(homePageDepartmentDetailDTO.getMoreDoctorButtonJumpUrl(), homePageDepartmentDetailDTO.getDepartId()));
                    } else {
                        homePageDepartmentDetailDTO.setMoreDoctorButtonJumpUrl(String.format(homePageDepartmentDetailDTO.getMoreDoctorButtonJumpUrl(), homePageDepartmentDetailDTO.getFirstDepartId(), homePageDepartmentDetailDTO.getDepartId()));
                    }
                }
            }
        }
        for(RecommendDepartmentInfo recommendDepartmentInfo : departmentDoctorRecommend.getDepartmentList()){
            HomePageDepartmentDetailDTO homePageDepartmentDetailDTO = new HomePageDepartmentDetailDTO();
            homePageDepartmentDetailDTO.setDepartId(recommendDepartmentInfo.getDepartId());
            homePageDepartmentDetailDTO.setDepartName(recommendDepartmentInfo.getDepartName());
            homePageDepartmentDetailDTO.setHot(recommendDepartmentInfo.getHot());
            homePageDepartmentDetailDTO.setDepartLevel(recommendDepartmentInfo.getDepartLevel());
            homePageDepartmentDetailDTO.setDataType(1);
            //这里默认都是一级科室
            homePageDepartmentDetailDTO.setMoreDoctorButtonJumpUrl(String.format(defaultMoreDoctorButtonJumpUrl, recommendDepartmentInfo.getDepartId()));
            homePageDepartmentDetailDTOList.add(homePageDepartmentDetailDTO);
        }
        return homePageDepartmentDetailDTOList;
    }

    /**
     * 互医首页找医生模块，点击科室后旧接口：NHPFCorePatientIndex_getPageFloorElement，但是科室列表中增加了运营位的科室，需要有个性化数据，所有新增接口对旧接口进行封装处理
     * @param map
     * @return
     */
    @Override
    public HomePageDoctorInfoDTO homePageInfoDoctorInfoByDepId(Map map) {
        JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
        Map param = JsonUtil.parseObject(jsfGwRequest.getBody(), Map.class);
        Object departId = param.get("departId");
        if(ObjectUtils.isEmpty(departId)){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Integer dataType = param.get("dataType") != null ? Integer.valueOf(param.get("dataType").toString()) : null;
        HomePageDoctorInfoDTO homePageDoctorInfoDTO = new HomePageDoctorInfoDTO();
        String advertIdJsonS = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOME_PAGE_DEPARTMENT_AND_ADVERTID, "{}");
        JSONObject advertIdJson = JsonUtil.parseObject(advertIdJsonS);
        String defaultMoreDoctorButtonJumpUrl = StringUtil.isNotBlank(advertIdJson.getString("defaultMoreDoctorButtonJumpUrl")) ? advertIdJson.getString("defaultMoreDoctorButtonJumpUrl") : null;
        homePageDoctorInfoDTO.setMoreDoctorButtonJumpUrl(defaultMoreDoctorButtonJumpUrl);
        //homePageInfoDepartmentDetail方法返回的dataType关联
        if(dataType != null && dataType == 2){
            JSONObject advertIdInfoJson = advertIdJson.getJSONObject(departId.toString());
            homePageDoctorInfoDTO.setMoreDoctorButtonJumpUrl(advertIdInfoJson.getString("moreDoctorButtonJumpUrl"));
            AdvertGroupResult advertGroupResult = advertInfoServiceRpc.queryMaterialAdvertById(advertIdInfoJson.getString("advertId"));
            List<Long> doctorIdList = getDoctorIdList(advertGroupResult);
            if(CollectionUtil.isNotEmpty(doctorIdList)) {
                //List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctorIdList, "JD8888");
                List<DoctorInfoDetailClientDTO> doctorInfoClientDTOS = getDoctorInfoList(doctorIdList);
                String lon = map.get("lon") != null ? map.get("lon").toString() : null;
                String lat = map.get("lat") != null ? map.get("lat").toString() : null;
                homePageDoctorInfoDTO.setHomePageDoctorDetailDTOList(buildHomePageDoctorDetailDTOList(doctorInfoClientDTOS, lon, lat));
            }
        } else {
            param.put("pin", jsfGwRequest.getPin());
            param.put("ip", jsfGwRequest.getIp());
            // 首页改版二期-登录后置，提取请求头agent
            param.put("agent", DeviceNumUtil.getAgent(map));
            Object floorElement = pageIndexService.getPageFloorElement(param);
            List<HomePageDoctorDetailDTO> homePageDoctorDetailDTOS = JsonUtil.parseArray(JsonUtil.toJSONString(floorElement), HomePageDoctorDetailDTO.class);
            homePageDoctorInfoDTO.setHomePageDoctorDetailDTOList(homePageDoctorDetailDTOS);
        }

        // 批量查询医院信息，获取医院简称
        Set<Long> hospitalIdSet = homePageDoctorInfoDTO.getHomePageDoctorDetailDTOList().stream().map(HomePageDoctorDetailDTO::getHospitalId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);

        //医院名称
        try {
            List<HomePageDoctorDetailDTO> doctorDetailDTOS = homePageDoctorInfoDTO.getHomePageDoctorDetailDTOList();
            doctorDetailDTOS.stream().forEach(temp -> {
                // 设置第一个简称
                temp.setHospitalDescOne(hospitalDescOneMap.get(temp.getHospitalId()));
                hospitalBaseInfoService.replaceHospital(Arrays.asList(temp),Arrays.asList("hospitalName", "hospitalDescOne"),
                        String.valueOf(temp.getHospitalId()),temp.getClass());
            });
        } catch (Exception e) {
        }

        return homePageDoctorInfoDTO;
    }

    /**
     * 获取医生列表数据
     * @return
     */
    private List<DoctorInfoDetailClientDTO> getDoctorInfoList(List<Long> doctorIdList){
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);

        List<CompletableFuture<DoctorInfoDetailClientDTO>> futureList = new ArrayList<>();
        for (Long doctorId : doctorIdList) {
            CompletableFuture<DoctorInfoDetailClientDTO> completableFuture = CompletableFuture.supplyAsync(() -> {
                try{
                    LogSDKUtil.setTraceId(logId, traceId);
                    DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
                    queryParam.setDoctorId(doctorId);
                    queryParam.setTenantId("JD8888");
                    DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(queryParam);
                    return doctorInfoDetailClientDTO;
                } catch (Throwable e){
                    logger.error("PageSupportServiceImpl--> executeInitBeans error 执行异常,doctorId:{}",doctorId,e);
                }finally {
                    LogSDKUtil.setTraceIdNull();
                }

                return null;
            }, PfinderContext.executorServiceWrapper(doctorThreadPoolTaskExecutor));
            futureList.add(completableFuture);
        }
        List<DoctorInfoDetailClientDTO> doctorInfoDetailClientDTOS = new ArrayList<>();
        for (CompletableFuture<DoctorInfoDetailClientDTO> future : futureList) {
            try {
                doctorInfoDetailClientDTOS.add(future.get(300, TimeUnit.MILLISECONDS));
            } catch (Throwable e) {
                logger.error("IndexServiceImpl->getDoctorInfoList,error", e);
            }
        }
        return doctorInfoDetailClientDTOS;
    }
    /**
     * 从广告组
     * @return
     */
    private List<Long> getDoctorIdList(AdvertGroupResult advertGroupResult){
        if(advertGroupResult == null || CollectionUtil.isEmpty(advertGroupResult.getList())) {
            return null;
        }
        Set<Long> doctorIdSet = advertGroupResult.getList().stream().map(item -> StringUtil.isNotBlank(item.getName()) ? Long.valueOf(item.getName()) : null).collect(Collectors.toSet());
        List<Long> list = new ArrayList<>(doctorIdSet);
        if (list.size() > 4) {
            Random random = new Random();
            //要求配置中随机4个，防止前四个医生接诊压力大
            List<Long> list2 = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                int i1 = random.nextInt(list.size());
                list2.add(list.get(i1));
                list.remove(i1);
            }
            list = list2;
        }
        return list;
    }

    private List<HomePageDoctorDetailDTO> buildHomePageDoctorDetailDTOList(List<DoctorInfoDetailClientDTO> doctorInfoClientDTOS, String lon,String lat){
        List<HomePageDoctorDetailDTO> homePageDoctorDetailDTOList = new ArrayList<>();
        for (DoctorInfoDetailClientDTO doctorInfoClientDTO : doctorInfoClientDTOS) {
            HomePageDoctorDetailDTO homePageDoctorDetailDTO = new HomePageDoctorDetailDTO();
            homePageDoctorDetailDTO.setDoctorId(doctorInfoClientDTO.getDoctorId());
            homePageDoctorDetailDTO.setDoctorName(doctorInfoClientDTO.getDoctorName());
            homePageDoctorDetailDTO.setDoctorTitleName(doctorInfoClientDTO.getDoctorTitleName());
            homePageDoctorDetailDTO.setDoctorHeadPic(doctorInfoClientDTO.getDoctorHeadPic());
            homePageDoctorDetailDTO.setHospitalName(doctorInfoClientDTO.getHospitalName());
            homePageDoctorDetailDTO.setDoctorTagList(processingDocTag(doctorInfoClientDTO, lon, lat));
            homePageDoctorDetailDTO.setHospitalId(doctorInfoClientDTO.getHospitalId());
            homePageDoctorDetailDTO.setJobType(doctorInfoClientDTO.getJobType());
            homePageDoctorDetailDTOList.add(homePageDoctorDetailDTO);
        }
        return homePageDoctorDetailDTOList;
    }

    private List<DoctorTagDTO> processingDocTag(DoctorInfoDetailClientDTO doctorInfoClientDTO, String lon,String lat){
        List<DoctorTagDTO> result = new ArrayList<>();

        boolean flag = false;
        Map<Integer, List<DoctorTagClientDTO>> doctorTagDTOMap = doctorInfoClientDTO.getDoctorTagDTOMap();
        if (!CollectionUtils.isEmpty(doctorTagDTOMap) && doctorTagDTOMap.containsKey(6)) {
            List<DoctorTagClientDTO> doctorTagClientDTOS = doctorTagDTOMap.get(6);
            if (!CollectionUtils.isEmpty(doctorTagClientDTOS)) {
                for (DoctorTagClientDTO item : doctorTagClientDTOS) {
                    if (item.getDictionaryId().equals(10139L)) {
                        flag = true;
                        break;
                    }
                }
            }
        }
        if (flag) {
            DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
            doctorTagDTO.setTagContent("自营医生");
            doctorTagDTO.setTagSort(1);
            doctorTagDTO.setTagType(3);
            result.add(doctorTagDTO);
        } else {
            if (doctorInfoClientDTO.getHospitalGradeId() == 3) {
                DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                doctorTagDTO.setTagContent("三甲");
                doctorTagDTO.setTagSort(1);
                doctorTagDTO.setTagType(2);
                result.add(doctorTagDTO);
            }
            Division userDivison=getDivison(lon, lat);
            if(userDivison != null && userDivison.getProvinceId().equals(doctorInfoClientDTO.getProvinceId())){
                DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                doctorTagDTO.setTagContent("本地");
                doctorTagDTO.setTagSort(2);
                doctorTagDTO.setTagType(4);
                result.add(doctorTagDTO);
            }

        }
        return result;
    }


    public Division getDivison(String lon,String lat){
        if(lon == null || lat == null){
            return null;
        }
        Double lngConv=null;
        Double latConv=null;
        try{
            lngConv=Double.valueOf(lon);
            latConv=Double.valueOf(lat);
        }catch (Exception e){
            logger.info("IndexServiceImpl,经纬度 格式不对:{},{}",lon,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}
