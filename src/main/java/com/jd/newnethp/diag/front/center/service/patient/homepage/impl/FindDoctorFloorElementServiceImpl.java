package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.HomePageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.front.center.service.patient.homepage.AsyncRecommendDoctorService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorDataWrapperUnit;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.utils.DeviceNumUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

/**
 * 首页改版二期-找医生楼层数据获取
 * @author chenweixu3
 * @date 2022/5/30 3:17 PM
 **/
@Component("FindDoctor")
public class FindDoctorFloorElementServiceImpl implements FloorElementService {

    private final static Logger logger = LogUtil.getLogger(FindDoctorFloorElementServiceImpl.class);
    private final static String OUT_PATIENT_HALL = "outPatientHall";
    private final static String JD_DOCTOR = "jdDoctor";
    private final static String LOCAL_DOCTOR = "localRecommendService";
    private final static String USE_SCENE = "homePage";
    private final static Integer OUT_PATIENT_HALL_NUM = 1;
    private final static Integer JD_DOCTOR_NUM = 1;
    private final static Integer LOCAL_DOCTOR_NUM = 4;

    @Autowired
    private AsyncRecommendDoctorService asyncRecommendDoctorService;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DuccUtil duccUtil;


    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    List<FloorDataWrapperUnit> wrapperDoctorTagUnits;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FindDoctorFloorElementServiceImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        //构建上下文参数
        ParamContext paramContext=new ParamContext();
        // 1. 参数校验
        checkParam(map);
        // 2. 组装请求推荐医生参数
        List<RecommendDocParam> paramList = new ArrayList<>();
        //设置经纬度,这个地方有些问题，首页找医生 需要把经纬度传给 算法 返回本地推荐医生，但是前端 会判断，如果用户省市id不为空，就不传 经纬度，而且本地医生的口径改变了
        paramContext.putObject(DoctorCompConstants.PARAM_USER_LAT,map.get("lat"));
        paramContext.putObject(DoctorCompConstants.PARAM_USER_LNG,map.get("lon"));
        paramContext.putObject(FrontConstant.GW_PARAM_PIN,map.get(FrontConstant.GW_PARAM_PIN));
        // 门诊大厅
        getOutPatientHallDocParam(map, paramList);
        // 京东医生
        getJDDocParam(map, paramList);
        // 本地医生
        getLocalDocParam(map, paramList);
        // 3. 异步调用算法推荐医生
        ConcurrentHashMap<String, List<DoctorRecommendRankDTO>> doctorRecommendRankDTOMap = new ConcurrentHashMap<>();
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        if (!CollectionUtils.isEmpty(paramList)) {
            for (RecommendDocParam item : paramList) {
                futuresAmount.add(asyncRecommendDoctorService.recommendDoctor(MDC.get(SystemConstant.RX_LOGID), item.getSceneCode(), item.getParamJson(), doctorRecommendRankDTOMap));
            }
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get();
            } catch (Exception e) {
                logger.error("FindDoctorFloorElementServiceImpl#getElement -> recommendDoctor --> future.get error", e);
            }
        }
        // 4. 梳理推荐医生结果，获取4位推荐医生：门诊大厅1 -> 京东医生1 -> 本地医生2，并组装医生信息
        List<HomePageDoctorDetailDTO> finalDocList = new ArrayList<>();
        if (doctorRecommendRankDTOMap.containsKey(OUT_PATIENT_HALL)) {
            buildReturnDocInfo(OUT_PATIENT_HALL, doctorRecommendRankDTOMap.get(OUT_PATIENT_HALL), finalDocList,paramContext);
        }
        if (doctorRecommendRankDTOMap.containsKey(JD_DOCTOR)) {
            buildReturnDocInfo(JD_DOCTOR, doctorRecommendRankDTOMap.get(JD_DOCTOR), finalDocList,paramContext);
        }
        if (doctorRecommendRankDTOMap.containsKey(LOCAL_DOCTOR)) {
            buildReturnDocInfo(LOCAL_DOCTOR, doctorRecommendRankDTOMap.get(LOCAL_DOCTOR), finalDocList,paramContext);
        }
        //找医生模块改造，需要切量，新页面展示两个，旧页面展示4个
        JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
        String userPin = jsfGwRequest.getPin();
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setPageName("indexFindDoctor");
        //试金石判断走新老页面
        PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
        // 获取ducc配置的返回医生数量
        Integer doctorSize = 4;
        if(result.getGrayscaleResultBool()) {
            doctorSize = duccUtil.getIntegerConfig(DuccResource.FLOORELEMENT_SYSTEM, DuccConstant.FIND_DOCTOR_FLOOR_ELEMENT_RETURN_DOCTOR_SIZE, 4);
        }
        if (finalDocList.size() > doctorSize) {
            finalDocList = finalDocList.subList(0, doctorSize);
        }
        try{
            paramContext.putObject(DoctorCompConstants.HOME_RETURN_DATA_KEY,finalDocList);
            for(FloorDataWrapperUnit unit:wrapperDoctorTagUnits){
                unit.wrapperData(paramContext);
            }
        }catch (Exception e){
            logger.error("FindDoctorFloorElementServiceImpl,填充组件异常",e);
        }
        logger.info("FindDoctorFloorElementServiceImpl#getElement -> finalDocList={}", JsonUtil.toJSONString(finalDocList));
        return finalDocList;
    }

    /**
     * 参数校验
     * @param map
     */
    private void checkParam(Map map) {
        try {
            if (
                    CollectionUtils.isEmpty(map) ||
                    map.get("paramType") == null ||
                    (Integer.parseInt(map.get("paramType") + "") != 1 && Integer.parseInt(map.get("paramType") + "") != 2 && Integer.parseInt(map.get("paramType") + "") != 3)
            ) {
                logger.info("FindDoctorFloorElementServiceImpl#checkParam -> 参数错误, paramType error, map={}", JsonUtil.toJSONString(map));
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (
                    Integer.parseInt(map.get("paramType") + "") == 1 &&
                    (map.get("longitude") == null || map.get("latitude") == null)
            ) {
                logger.info("FindDoctorFloorElementServiceImpl#checkParam -> 参数错误, paramType=1 error, map={}", JsonUtil.toJSONString(map));
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (
                    Integer.parseInt(map.get("paramType") + "") == 2 &&
                    (map.get("provinceId") == null || map.get("cityId") == null)
            ) {
                logger.info("FindDoctorFloorElementServiceImpl#checkParam -> 参数错误, paramType=2 error, map={}", JsonUtil.toJSONString(map));
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (
                    map.get("departId") == null &&
                    map.get("firstDepartmentId") == null &&
                    map.get("secondDepartmentId") == null
            ) {
                logger.info("FindDoctorFloorElementServiceImpl#checkParam -> 参数错误, depart error, map={}", JsonUtil.toJSONString(map));
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (Integer.parseInt(map.get("paramType") + "") == 1) {
                Double.parseDouble(map.get("longitude") + "");
                Double.parseDouble(map.get("latitude") + "");
            }
            if (Integer.parseInt(map.get("paramType") + "") == 2) {
                Integer.parseInt(map.get("provinceId") + "");
                Integer.parseInt(map.get("cityId") + "");
            }
        } catch (Exception e) {
            logger.error("FindDoctorFloorElementServiceImpl#checkParam -> has error", e);
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }

    /**
     * 组装推荐门诊大厅医生入参
     * @param map
     * @param paramList
     */
    private void getOutPatientHallDocParam(Map map, List<RecommendDocParam> paramList) {
        RecommendDocParam param = new RecommendDocParam();
        param.setSceneCode(OUT_PATIENT_HALL);
        Map paramJson = new HashMap();
        paramJson.put("useScene", USE_SCENE);
        paramJson.put("pin", map.get("pin"));
        paramJson.put("deviceNo", DeviceNumUtil.getDeviceNumFromRequest(map.get("agent") != null ? map.get("agent").toString() : null));
        paramJson.put("recommendCount", OUT_PATIENT_HALL_NUM);
        paramJson.put("departId", map.get("departId"));
        paramJson.put("firstDepartmentId", map.get("firstDepartmentId"));
        paramJson.put("secondDepartmentId", map.get("secondDepartmentId"));
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(Calendar.HOUR_OF_DAY) >= 22) {
            calendar.add(Calendar.DATE, 1);
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        paramJson.put("appointTime", simpleDateFormat.format(calendar.getTime()));
        param.setParamJson(paramJson);
        paramList.add(param);
    }

    /**
     * 组装推荐京东医生入参
     * @param map
     * @param paramList
     */
    private void getJDDocParam(Map map, List<RecommendDocParam> paramList) {
        RecommendDocParam param = new RecommendDocParam();
        param.setSceneCode(JD_DOCTOR);
        Map paramJson = new HashMap();
        paramJson.put("useScene", USE_SCENE);
        paramJson.put("pin", map.get("pin"));
        paramJson.put("deviceNo", DeviceNumUtil.getDeviceNumFromRequest(map.get("agent") != null ? map.get("agent").toString() : null));
        paramJson.put("recommendCount", JD_DOCTOR_NUM);
        paramJson.put("departId", map.get("departId") + "");
        paramJson.put("firstDepartmentId", map.get("firstDepartmentId"));
        paramJson.put("secondDepartmentId", map.get("secondDepartmentId"));
        param.setParamJson(paramJson);
        paramList.add(param);
    }

    /**
     * 组装本地推荐医生入参
     * @param map
     * @param paramList
     */
    private void getLocalDocParam(Map map, List<RecommendDocParam> paramList) {
        RecommendDocParam param = new RecommendDocParam();
        param.setSceneCode(LOCAL_DOCTOR);
        Map paramJson = new HashMap();
        paramJson.put("useScene", USE_SCENE);
        paramJson.put("pin", map.get("pin"));
        paramJson.put("deviceNo", DeviceNumUtil.getDeviceNumFromRequest(map.get("agent") != null ? map.get("agent").toString() : null));
        paramJson.put("doctorNum", LOCAL_DOCTOR_NUM);
        paramJson.put("patientId", map.get("patientId"));
        paramJson.put("firstDepartmentId", map.get("departId"));
        paramJson.put("lat", map.get("latitude"));
        paramJson.put("lon", map.get("longitude"));
        paramJson.put("provinceId", map.get("provinceId"));
        paramJson.put("cityId", map.get("cityId"));
        param.setParamJson(paramJson);
        paramList.add(param);
    }

    /**
     * 组装医生信息
     * @param useScene
     * @param doctorRecommendRankDTOList
     * @param returnDocList
     */
    private void buildReturnDocInfo(String useScene, List<DoctorRecommendRankDTO> doctorRecommendRankDTOList, List<HomePageDoctorDetailDTO> returnDocList,ParamContext paramContext) {
        Map<Long,DoctorInfoDetailClientDTO> docotrDataMap=paramContext.getParamObj(DoctorCompConstants.PARAM_DOCTOR_BASE_INFO_MAP);
        if(docotrDataMap == null){
            docotrDataMap=paramContext.putObjectReturn(DoctorCompConstants.PARAM_DOCTOR_BASE_INFO_MAP,new HashMap<>());
        }
        if (doctorRecommendRankDTOList == null || returnDocList == null) {
            logger.info("FindDoctorFloorElementServiceImpl#buildReturnDocInfo -> 参数错误 useScene={}, doctorRecommendRankDTOList={}, returnDocList={}", useScene, JsonUtil.toJSONString(doctorRecommendRankDTOList), JsonUtil.toJSONString(returnDocList));
            return;
        }
        if (!CollectionUtils.isEmpty(doctorRecommendRankDTOList)) {
            for (DoctorRecommendRankDTO item : doctorRecommendRankDTOList) {
                DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
                queryParam.setDoctorId(Long.parseLong(item.getDoctorId()));
                queryParam.setTenantId("JD8888");
                DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(queryParam);
                if (doctorInfoDetailClientDTO != null) {
                    docotrDataMap.put(doctorInfoDetailClientDTO.getDoctorId(),doctorInfoDetailClientDTO);
                    HomePageDoctorDetailDTO homePageDoctorDetailDTO = new HomePageDoctorDetailDTO();
                    homePageDoctorDetailDTO.setDoctorId(doctorInfoDetailClientDTO.getDoctorId());
                    homePageDoctorDetailDTO.setDoctorName(doctorInfoDetailClientDTO.getDoctorName());
                    homePageDoctorDetailDTO.setDoctorTitleName(doctorInfoDetailClientDTO.getDoctorTitleName());
                    homePageDoctorDetailDTO.setDoctorHeadPic(doctorInfoDetailClientDTO.getDoctorHeadPic());
                    homePageDoctorDetailDTO.setHospitalName(doctorInfoDetailClientDTO.getHospitalName());
                    homePageDoctorDetailDTO.setDoctorTagList(processingDocTag(useScene, doctorInfoDetailClientDTO));
                    homePageDoctorDetailDTO.setHospitalId(doctorInfoDetailClientDTO.getHospitalId());
                    homePageDoctorDetailDTO.setJobType(doctorInfoDetailClientDTO.getJobType());
                    returnDocList.add(homePageDoctorDetailDTO);
                }
            }
        }
    }

    /**
     * 组装医生标签
     * tagType为本次需求自定义，不可用作他用。
     * 1 代表 绿底白字（在线）
     * 2 代表 白底绿字（三甲）
     * 3 代表 红底白字（自营医生）
     * 4 代表 白底黑字（本地）
     * @param useScene
     * @param doctorInfoDetailClientDTO
     * @return
     */
    private List<DoctorTagDTO> processingDocTag(String useScene, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO) {
        if (StringUtil.isBlank(useScene) || doctorInfoDetailClientDTO == null) {
            logger.info("FindDoctorFloorElementServiceImpl#processingDocTag -> 参数错误 useScene={}, doctorInfoDetailClientDTO={}", useScene, JsonUtil.toJSONString(doctorInfoDetailClientDTO));
            return null;
        }
        List<DoctorTagDTO> result = new ArrayList<>();
        // 门诊大厅医生：仅展示三甲和在线标签
        if (OUT_PATIENT_HALL.equals(useScene)) {
            if (doctorInfoDetailClientDTO.getHospitalGradeId() == 3) {
                DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                doctorTagDTO.setTagContent("三甲");
                doctorTagDTO.setTagSort(1);
                doctorTagDTO.setTagType(2);
                result.add(doctorTagDTO);
            }
        }
        // 自营医生：若该医生为自营医生，仅展示自营医生标签
        else if (JD_DOCTOR.equals(useScene)) {
            boolean flag = false;
            Map<Integer, List<DoctorTagClientDTO>> doctorTagDTOMap = doctorInfoDetailClientDTO.getDoctorTagDTOMap();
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
                doctorTagDTO.setTagContent("京东自营");
                doctorTagDTO.setTagSort(1);
                doctorTagDTO.setTagType(3);
                result.add(doctorTagDTO);
            }
        }
        // 本地医生：仅展示三甲和本地医生标签。若有则展示，没有则不展示
        else if (LOCAL_DOCTOR.equals(useScene)) {
            if (doctorInfoDetailClientDTO.getHospitalGradeId() == 3) {
                DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                doctorTagDTO.setTagContent("三甲");
                doctorTagDTO.setTagSort(1);
                doctorTagDTO.setTagType(2);
                result.add(doctorTagDTO);
            }
            DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
            doctorTagDTO.setTagContent("本地");
            doctorTagDTO.setTagSort(2);
            doctorTagDTO.setTagType(4);
            result.add(doctorTagDTO);
        } else {
            logger.info("FindDoctorFloorElementServiceImpl#processingDocTag -> 参数错误 useScene={}, doctorInfoDetailClientDTO={}", useScene, JsonUtil.toJSONString(doctorInfoDetailClientDTO));
            return null;
        }
        return result;
    }

    /**
     * 内部类-推荐医生入参实体
     */
    class RecommendDocParam {

        private String sceneCode;
        private Map paramJson;

        public RecommendDocParam() {
        }

        public String getSceneCode() {
            return sceneCode;
        }

        public void setSceneCode(String sceneCode) {
            this.sceneCode = sceneCode;
        }

        public Map getParamJson() {
            return paramJson;
        }

        public void setParamJson(Map paramJson) {
            this.paramJson = paramJson;
        }

    }

}