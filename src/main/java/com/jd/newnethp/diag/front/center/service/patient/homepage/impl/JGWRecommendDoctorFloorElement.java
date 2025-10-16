package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.health.disease.dto.DepartmentsDto;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiseaseLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorSearchItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorRecommendRpc;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInfoForSearchExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DiseaseRecommendDoctor;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.YellowPagesDoctorDTO;
import com.jd.pop.nethp.base.export.param.YellowPagesDoctorQueryParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelParam;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 金刚位-推荐医生楼层
 *
 * @author dupenglun
 * @date 2021-07-12 17:01
 */
@Service("recommendDoctor")
public class JGWRecommendDoctorFloorElement implements FloorElementService {

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private FloorElementRpc floorElementRpc;

    /**
     * 推荐系统服务
     */
    @Resource
    private DoctorRecommendRpc doctorRecommendRpc;

    /**
     * 医生查询服务
     */
    @Resource
    private DoctorInfoForSearchExportServiceRpcImpl doctorInfoForSearchExportServiceRpc;

    @Resource
    private GenericService genericService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Resource
    private DoctorBasicService doctorBasicService;

    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 推荐医生展示个数
     */
    private static final Integer PAGE_NO = 1;

    /**
     * 推荐医生展示个数(西医)
     */
    private static final Integer PAGE_SIZE = 6;

    /**
     * 推荐医生个数
     */
    private static final Integer DISEASE_PAGE_SIZE = 2;

    /**
     * 推荐医生展示个数(中医)
     */
    private static final Integer CHINESE_DOCTOR_PAGE_SIZE = 3;

    /**
     * 显示疾病标签数量
     */
    private static final int DEFAULT_DISEASE_LABELS_SIZE = 3;

    private static final String DEFAUTL_LOWEST_PRICE = "暂无";

    /**
     * 分隔符
     */
    private final static String SPLIT_STR = "-";

    /**
     * 最低价露出筛选问诊服务范围，{serviceTypeId-businessTypeId}
     */
    private static final Set<String> LOWEST_PRICE_SERVICE = new HashSet<>();

    static {
        LOWEST_PRICE_SERVICE.add("1-0");//图文
        LOWEST_PRICE_SERVICE.add("2-0");//视频
        LOWEST_PRICE_SERVICE.add("3-0");//电话
        LOWEST_PRICE_SERVICE.add("1-8");//私人医生
        LOWEST_PRICE_SERVICE.add("1-13");//专家团队
    }


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorInfoForSearchExportServiceRpcImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {

        DiseaseRecommendDoctor diseaseRecommendDoctor = null;
        String pageName = map.get("page").toString();
        String pin = map.get("pin") == null ? null : map.get("pin").toString();
        switch (pageName) {
            case FrontConstant.DISEASE_PAGE:
                boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.NON_DOCTOR_RECOMMEND_DOCTOR_SWITCH,pin,true);
                if(flag){
                    if(map.get("departId") == null) {
                        diseaseRecommendDoctor = getDiseaseRecommendDoctor(map, DISEASE_PAGE_SIZE);
                    }else {
                        diseaseRecommendDoctor = getRecommendDoctorByDepartId(map, map.get("diseaseName") == null?null: map.get("diseaseName").toString(), DISEASE_PAGE_SIZE);
                    }
                }else {
                    if(map.get("departId") == null) {
                        diseaseRecommendDoctor = getDiseaseRecommendDoctor(map);
                    }else {
                        diseaseRecommendDoctor = getRecommendDoctorByDepartId(map);
                    }
                }
                break;
            case FrontConstant.DOCTOR_PAGE:
                diseaseRecommendDoctor = getRecommendDoctorByDoctorId(map);
                break;
            case FrontConstant.DEPARTMENT_PAGE:
                diseaseRecommendDoctor = getRecommendDoctorByDepartId(map);
                break;
            case FrontConstant.HOSPITAL_PAGE:
                diseaseRecommendDoctor = getRecommendDoctorByHospitalId(map);
                break;
            case FrontConstant.HEALTHCARE_PAGE:
            case FrontConstant.NUTRITION_PAGE:
            case FrontConstant.TONIC_PAGE:
            case FrontConstant.TCM_PAGE:
            case FrontConstant.CONSUMER_MEDICINE_PAGE:
            case FrontConstant.INSTRUMENTS_PAGE:
                flag = grayscaleService.simpleGrayscale(GrayscaleConstants.NON_DOCTOR_RECOMMEND_DOCTOR_SWITCH,pin,true);
                if(flag) {
                    if (map.get("departId") == null) {
                        diseaseRecommendDoctor = getRecommendDoctorByWord(map);
                    } else {
                        diseaseRecommendDoctor = getRecommendDoctorByDepartId(map,map.get("word") == null?null: map.get("word").toString(), DISEASE_PAGE_SIZE);
                    }
                } else {
                    diseaseRecommendDoctor = getRecommendDoctorByWord(map);
                }
                break;
            default:
                logger.error("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor page match fail");
                break;
        }
        if (diseaseRecommendDoctor == null) {
            return null;
        }
        //获取"查看更多"跳转配置信息，配置为{pageName：url}形式
        Map<String, String> viewMoreLinkMap = new HashMap<>();
        try {
            String viewMoreLinkConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JGW_RECOMMEND_DOCTOR_VIEW_MORE_LINK, "");
            viewMoreLinkMap = JsonUtil.parseObject(viewMoreLinkConfig, Map.class);
        } catch (Exception  e){
            logger.error("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor param is null");
        }
        //如果配置中不包含该页面信息，提前返回
        if (map.containsKey(pageName)) {
            return diseaseRecommendDoctor;
        }
        try {
            if (map.get("searchWord") != null) {
                map.put("searchWord", URLEncoder.encode(map.get("searchWord").toString(), "UTF-8" ));
            }
        } catch (Exception e) {
            logger.error("JGWRecommendDoctorFloorElement-->getElement searchWord encode fail");
        }

        //解析替换URL中参数
        String viewMoreLink = analysisUrlParam(map, viewMoreLinkMap.get(pageName));
        diseaseRecommendDoctor.setViewMoreLink(viewMoreLink);
        return diseaseRecommendDoctor;
    }

    /**
     * 根据word页面推荐医生信息
     * @param map
     * @return 推荐科室及医生信息
     */
    private DiseaseRecommendDoctor getRecommendDoctorByWord(Map map) {
        if (map.get("word") == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByWord word is null");
            return null;
        }
        String pin = map.get("pin") == null ? null : map.get("pin").toString();
        DiseaseRecommendDoctor diseaseRecommendDoctor = new DiseaseRecommendDoctor();
        //查询疾病词对应科室信息
        DepartmentsDto departmentsDto = floorElementRpc.getDepartmentsByKeyword(map.get("word").toString());
        //组装科室集合
        List<AllDepartmentDTO> departmentDTOS = covertDepartment(departmentsDto.getWesternDepartmentIds(), departmentsDto.getWesternDepartmentNames());
        diseaseRecommendDoctor.setDepartmentDTOList(departmentDTOS);
        boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.NON_DOCTOR_RECOMMEND_DOCTOR_SWITCH,pin,true);
        //获取西医科室推荐医生
        if (CollectionUtils.isNotEmpty(departmentsDto.getWesternDepartmentIds())) {
            if(flag) {
                diseaseRecommendDoctor.setWesternDoctorList(getRecommendDoctor(departmentsDto.getWesternDepartmentIds().get(0), String.valueOf(map.get("word")), PAGE_NO, DISEASE_PAGE_SIZE));
            }else {
                diseaseRecommendDoctor.setWesternDoctorList(getRecommendDoctor(departmentsDto.getWesternDepartmentIds().get(0),PAGE_NO, DISEASE_PAGE_SIZE));
            }
        }
        //获取中医科室推荐医生
        if (CollectionUtils.isNotEmpty(departmentsDto.getChineseDepartmentIds())) {
            List<DoctorSearchItemDTO> chineseDoctorList = null;
            if(flag) {
                chineseDoctorList = getRecommendDoctor(departmentsDto.getChineseDepartmentIds().get(0), String.valueOf(map.get("word")), PAGE_NO, DISEASE_PAGE_SIZE);
            } else {
                chineseDoctorList = getRecommendDoctor(departmentsDto.getChineseDepartmentIds().get(0), PAGE_NO, DISEASE_PAGE_SIZE);
            }
            diseaseRecommendDoctor.setChineseDoctorList(chineseDoctorList);
        }
        //疾病词参数转码替换
        try {
            map.put("word", URLEncoder.encode(map.get("word").toString(), "UTF-8" ));
        }catch (Exception e){
            logger.error("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor diseaseName encode fail");
        }
        return diseaseRecommendDoctor;
    }

    /**
     * 疾病词页面推荐医生信息
     * @param map
     * @return 推荐科室及医生信息
     */
    private DiseaseRecommendDoctor getDiseaseRecommendDoctor(Map map) {
        if (map.get("diseaseName") == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor param is null");
            return null;
        }
        DiseaseRecommendDoctor diseaseRecommendDoctor = new DiseaseRecommendDoctor();
        //查询疾病词对应科室信息
        DepartmentsDto departmentsDto = floorElementRpc.getDepartmentsByKeyword(map.get("diseaseName").toString());
        //组装科室集合
        List<AllDepartmentDTO> departmentDTOS = covertDepartment(departmentsDto.getWesternDepartmentIds(), departmentsDto.getWesternDepartmentNames());
        diseaseRecommendDoctor.setDepartmentDTOList(departmentDTOS);
        //获取西医科室推荐医生
        if (CollectionUtils.isNotEmpty(departmentsDto.getWesternDepartmentIds())) {
            diseaseRecommendDoctor.setWesternDoctorList(getRecommendDoctor(departmentsDto.getWesternDepartmentIds().get(0),PAGE_NO,PAGE_SIZE));
        }
        //获取中医科室推荐医生
        if (CollectionUtils.isNotEmpty(departmentsDto.getChineseDepartmentIds())) {
            List<DoctorSearchItemDTO> chineseDoctorList = getRecommendDoctor(departmentsDto.getChineseDepartmentIds().get(0),PAGE_NO,CHINESE_DOCTOR_PAGE_SIZE);
            if (CollectionUtil.isNotEmpty(chineseDoctorList) && chineseDoctorList.size() > CHINESE_DOCTOR_PAGE_SIZE) {
                diseaseRecommendDoctor.setChineseDoctorList(chineseDoctorList.subList(0, CHINESE_DOCTOR_PAGE_SIZE));
            } else {
                diseaseRecommendDoctor.setChineseDoctorList(chineseDoctorList);
            }
        }
        //疾病词参数转码替换
        try {
            map.put("diseaseName", URLEncoder.encode(map.get("diseaseName").toString(), "UTF-8" ));
        }catch (Exception e){
            logger.error("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor diseaseName encode fail");
        }
        return diseaseRecommendDoctor;
    }
    /**
     * 疾病词页面推荐医生信息
     * @param map
     * @return 推荐科室及医生信息
     */
    private DiseaseRecommendDoctor getDiseaseRecommendDoctor(Map map, Integer pageSize) {
        if (map.get("diseaseName") == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor param is null");
            return null;
        }
        String pin = map.get("pin") == null ? null : map.get("pin").toString();
        DiseaseRecommendDoctor diseaseRecommendDoctor = new DiseaseRecommendDoctor();
        //查询疾病词对应科室信息
        DepartmentsDto departmentsDto = floorElementRpc.getDepartmentsByKeyword(map.get("diseaseName").toString());
        //组装科室集合
        List<AllDepartmentDTO> departmentDTOS = covertDepartment(departmentsDto.getWesternDepartmentIds(), departmentsDto.getWesternDepartmentNames());
        diseaseRecommendDoctor.setDepartmentDTOList(departmentDTOS);
        //获取西医科室推荐医生
        if (CollectionUtils.isNotEmpty(departmentsDto.getWesternDepartmentIds())) {
            diseaseRecommendDoctor.setWesternDoctorList(getRecommendDoctor(departmentsDto.getWesternDepartmentIds().get(0),String.valueOf(map.get("diseaseName")),PAGE_NO,pageSize));
        }
        //获取中医科室推荐医生
        if (CollectionUtils.isNotEmpty(departmentsDto.getChineseDepartmentIds())) {
            List<DoctorSearchItemDTO> chineseDoctorList = getRecommendDoctor(departmentsDto.getChineseDepartmentIds().get(0),String.valueOf(map.get("diseaseName")),PAGE_NO,pageSize);
            diseaseRecommendDoctor.setChineseDoctorList(chineseDoctorList);
        }
        //疾病词参数转码替换
        try {
            map.put("diseaseName", URLEncoder.encode(map.get("diseaseName").toString(), "UTF-8" ));
        }catch (Exception e){
            logger.error("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor diseaseName encode fail");
        }
        return diseaseRecommendDoctor;
    }
    /**
     * 根据医生ID查询对应科室，查询推荐医生
     * @param map
     * @return
     */
    private DiseaseRecommendDoctor getRecommendDoctorByDoctorId(Map map) {
        if (map.get("doctorId") == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByDoctorId param is null");
            return null;
        }
        //根据医生ID查询黄页医生信息
        YellowPagesDoctorQueryParam queryParam = new YellowPagesDoctorQueryParam();
        queryParam.setYellowpagesDocId(Long.parseLong(map.get("doctorId").toString()));
        JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.YellowPageDoctorFloorElemantService.getElement");
        YellowPagesDoctorDTO yellowPagesDoctorDTO = doctorInfoForSearchExportServiceRpc.queryYellowPagesDoctorDetail(queryParam, jsfClientInfo);
        if (yellowPagesDoctorDTO == null || yellowPagesDoctorDTO.getSecondDepartId() == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByDoctorId doctor is null, doctorId:{}",map.get("doctorId").toString());
            return null;
        }
        map.put("departId", yellowPagesDoctorDTO.getSecondDepartId());
        DiseaseRecommendDoctor diseaseRecommendDoctor = new DiseaseRecommendDoctor();
        diseaseRecommendDoctor.setWesternDoctorList(getRecommendDoctor(yellowPagesDoctorDTO.getSecondDepartId(),PAGE_NO,PAGE_SIZE));
        return diseaseRecommendDoctor;
    }

    /**
     * 医生词、科室词页面推荐医生信息
     * @param map
     * @return 推荐医生集合
     */
    private DiseaseRecommendDoctor getRecommendDoctorByDepartId(Map map) {
        if (map.get("departId") == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByDepartId param is null");
            return null;
        }
        DiseaseRecommendDoctor diseaseRecommendDoctor = new DiseaseRecommendDoctor();
        diseaseRecommendDoctor.setWesternDoctorList(getRecommendDoctor(Long.parseLong(map.get("departId").toString()),PAGE_NO,PAGE_SIZE));
        return diseaseRecommendDoctor;
    }

    /**
     * 医生词、科室词页面推荐医生信息
     * @param map
     * @return 推荐医生集合
     */
    private DiseaseRecommendDoctor getRecommendDoctorByDepartId(Map map, String querySentence,int pageSize) {
        if (map.get("departId") == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByDepartId param is null");
            return null;
        }
        DiseaseRecommendDoctor diseaseRecommendDoctor = new DiseaseRecommendDoctor();
        diseaseRecommendDoctor.setWesternDoctorList(getRecommendDoctor(Long.parseLong(map.get("departId").toString()),querySentence,PAGE_NO,pageSize));
        return diseaseRecommendDoctor;
    }

    /**
     * 将科室id与name集合封装为对象集合
     * @param departmentIds 科室ID集合
     * @param departmentNames 部门名称集合
     * @return 部门对象集合
     */
    private List<AllDepartmentDTO> covertDepartment(List<Long> departmentIds, List<String> departmentNames) {
        List<AllDepartmentDTO> departmentDTOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(departmentIds) || CollectionUtils.isEmpty(departmentNames)) {
            return departmentDTOS;
        }
        if (departmentIds.size() != departmentNames.size()) {
            logger.info("JGWRecommendDoctorFloorElement-->covertDepartment depart size false");
            return departmentDTOS;
        }
        for (int i = 0; i < departmentIds.size(); i++) {
            AllDepartmentDTO allDepartmentDTO = new AllDepartmentDTO();
            allDepartmentDTO.setId(departmentIds.get(i));
            allDepartmentDTO.setDepartName(departmentNames.get(i));
            departmentDTOS.add(allDepartmentDTO);
        }
        return departmentDTOS;
    }

    /**
     * 根据科室ID查询推荐医生
     * @param departId 科室ID
     * @return 推荐医生
     */
    private List<DoctorSearchItemDTO> getRecommendDoctor(Long departId,int pageNo,int pageSize) {
        DoctorListParamDTO doctorListParam = new DoctorListParamDTO();
        doctorListParam.setSecondDepartmentId(departId.intValue());
        DoctorForPageDTO doctorForPageDTO = doctorSearchRpc.searchDoctorList(doctorListParam, pageNo, pageSize);
        if (doctorForPageDTO == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByHospitalId doctorForPageDTO is null");
            return null;
        }
        List<DoctorSearchItemDTO> doctorSearchItemDTOS = covertDoctorSearchItem(doctorForPageDTO.getDoctorInfoDTOList());
        return doctorSearchItemDTOS;
    }

    /**
     * 根据科室ID查询推荐医生
     * @param departId 科室ID
     * @return 推荐医生
     */
    private List<DoctorSearchItemDTO> getRecommendDoctor(Long departId, String querySentence, int pageNo,int pageSize) {
        DoctorListParamDTO doctorListParam = new DoctorListParamDTO();
        doctorListParam.setSecondDepartmentId(departId.intValue());
        doctorListParam.setQuerySentence(querySentence);
        DoctorForPageDTO doctorForPageDTO = doctorSearchRpc.searchDoctorList(doctorListParam, pageNo, pageSize);
        if (doctorForPageDTO == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByHospitalId doctorForPageDTO is null");
            return null;
        }
        List<DoctorSearchItemDTO> doctorSearchItemDTOS = covertDoctorSearchItem(doctorForPageDTO.getDoctorInfoDTOList());
        // 如果查询不到医生 那么只根据科室id进行一次查询
        if(CollectionUtils.isEmpty(doctorSearchItemDTOS) && querySentence != null) {
            return this.getRecommendDoctor(departId, pageNo,pageSize);
        }
        return doctorSearchItemDTOS;
    }

    /**
     * 根据医院ID查询下属医生
     * @param map
     * @return
     */
    private DiseaseRecommendDoctor getRecommendDoctorByHospitalId(Map map) {
        if (map.get("hospitalId") == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByHospitalId param is null");
            return null;
        }
        Object element = null;
        String hospitalName = null;
        GenericDTO genericDTO = new GenericDTO();
        //泛化标识
        genericDTO.setGenericId("11");
        JSONObject paramsJson = new JSONObject();
        List params = Arrays.asList(map.get("hospitalId").toString());
        paramsJson.put("hospitalId", params);
        //参数
        genericDTO.setGenericParam(paramsJson.toJSONString());
        Map<String,Object> resMap = genericService.getGenericResult(genericDTO);
        if (resMap != null && resMap.get("resKey") != null){
            com.jd.pop.nethp.base.export.dto.HospitalDTO hospitalDTO =
                    JsonUtil.parseObject(resMap.get("resKey").toString(), com.jd.pop.nethp.base.export.dto.HospitalDTO.class);
            if (hospitalDTO == null || StringUtil.isBlank(hospitalDTO.getHospitalName())) {
                logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByHospitalId hospitalName is null");
                return null;
            }
            hospitalName = hospitalDTO.getHospitalName();
        }
        //根据医院名称搜索医生
        DoctorListParamDTO doctorListParam = new DoctorListParamDTO();
        doctorListParam.setQuerySentence(hospitalName);
        DoctorForPageDTO doctorForPageDTO = doctorSearchRpc.searchDoctorList(doctorListParam, PAGE_NO, PAGE_SIZE);
        if (doctorForPageDTO == null) {
            logger.info("JGWRecommendDoctorFloorElement-->getRecommendDoctorByHospitalId doctorForPageDTO is null");
            return null;
        }
        DiseaseRecommendDoctor diseaseRecommendDoctor = new DiseaseRecommendDoctor();
        diseaseRecommendDoctor.setWesternDoctorList(covertDoctorSearchItem(doctorForPageDTO.getDoctorInfoDTOList()));
        return diseaseRecommendDoctor;
    }

    /**
     * url参数解析拼接
     * @param paramMap 参数集合
     * @param jumpUrl URL
     * @return
     */
    private String analysisUrlParam(Map<String, Object> paramMap, String jumpUrl) {
        if (StringUtil.hasBlank(jumpUrl)) {
            return "";
        }
        //如果url中不包含“?”,直接返回原值
        if (jumpUrl.indexOf("?") < 0) {
            return jumpUrl;
        }
        String[] urls = jumpUrl.split("\\?");
        //如果url中“?”符号后无字符,返回分割后第一段字符串
        if (urls.length == 1) {
            return urls[0];
        }
        String urlParam = urls[1];
        for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
            //如果参数中不包含当前字段，直接跳过
            if (urlParam.indexOf("{" + entry.getKey() + "}") < 0) {
                continue;
            }
            //如果参数中包含的字段为空，返回空
            if (entry.getValue() == null) {
                return "";
            }
            urlParam = urlParam.replaceAll("\\{" + entry.getKey() + "}", entry.getValue().toString());
        }
        logger.info("JGWRecommendDoctorFloorElement-->analysisUrlParam,urlParam:{} ", urlParam);
        return urls[0] + "?" + urlParam;
    }

    /**
     * 转换对象类型并设置疾病标签、最低价服务
     */
    private List<DoctorSearchItemDTO> covertDoctorSearchItem(List<DoctorInfoDTO> doctorInfoDTOList) {
        if(CollectionUtils.isEmpty(doctorInfoDTOList)) {
            return new ArrayList<>();
        }
        List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = new ArrayList<>();
        doctorInfoDTOList.forEach(doctorInfoDTO -> {
            DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
            doctorDiseaseLabelParam.setDoctorId(doctorInfoDTO.getDoctorId());
            doctorDiseaseLabelParam.setTenantId(doctorInfoDTO.getTenantId());
            doctorDiseaseLabelParams.add(doctorDiseaseLabelParam);
        });
        Map<Long,DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOMap = new HashMap<>();
        if (!CollectionUtil.isEmpty(doctorDiseaseLabelParams)) {
            //获取疾病标签
            List<DoctorDiseaseLabelClientDTO> doctorDiseaseLabelClientDTOS = doctorEvaluationRemoteService.queryDoctorDiseaseLabel(doctorDiseaseLabelParams);
            if (!CollectionUtil.isEmpty(doctorDiseaseLabelClientDTOS)) {
                diseaseLabelClientDTOMap = doctorDiseaseLabelClientDTOS.stream()
                        .collect(Collectors.toMap(DoctorDiseaseLabelClientDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
            }
        }

        List<DoctorSearchItemDTO> doctorSearchItemDTOList = new ArrayList<>(doctorInfoDTOList.size());
        for (DoctorInfoDTO doctorInfoDTO : doctorInfoDTOList) {
            DoctorSearchItemDTO doctorSearchItemDTO = new DoctorSearchItemDTO();
            BeanUtil.copyProperties(doctorInfoDTO, doctorSearchItemDTO, "doctorServiceInfoList");
            doctorSearchItemDTOList.add(doctorSearchItemDTO);
            BigDecimal lowestPrice = null;
            try {
                if(CollectionUtils.isNotEmpty(doctorInfoDTO.getDoctorServiceInfoList())){
                    lowestPrice = doctorInfoDTO.getDoctorServiceInfoList().stream().filter(service -> Objects.nonNull(service)
                            && DoctorDetailConstant.DOCTOR_SERVICE_SPECIAL_ON_SELL.equals(service.getOnSellStatus())
                            && LOWEST_PRICE_SERVICE.contains(service.getServiceTypeId() + SPLIT_STR + service.getBusinessType()))
                            .min(Comparator.comparing(com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO::getJdPrice))
                            .map(service -> service.getJdPrice()).orElse(null);
                }
                // 如果有私人医生服务 且私人医生服务价格不为null 看下价格是否更低
                if(doctorInfoDTO.getHaveFamilyService() && doctorInfoDTO.getFamilyServiceMinPrice() != null) {
                    if(lowestPrice == null) {
                        lowestPrice = doctorInfoDTO.getFamilyServiceMinPrice();
                    }  else {
                        // 如果 私人医生价格更低 那么最低价为私人医生价格
                        lowestPrice = doctorInfoDTO.getFamilyServiceMinPrice().compareTo(lowestPrice)<0?doctorInfoDTO.getFamilyServiceMinPrice():lowestPrice;
                    }
                }
                String lowestPriceStr = DEFAUTL_LOWEST_PRICE;
                if(lowestPrice != null) {
                    lowestPriceStr = lowestPrice.setScale(2, RoundingMode.DOWN).toPlainString();
                }

                doctorSearchItemDTO.setLowestPrice(lowestPriceStr);
            } catch (Exception e){
                logger.error("JGWRecommendDoctorFloorElement-->getLowestPrice error", e);
            }

            DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO = diseaseLabelClientDTOMap.get(doctorInfoDTO.getDoctorId());
            if (doctorDiseaseLabelClientDTO != null && CollectionUtil.isNotEmpty(doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS())) {
                List<DiseaseLabelClientDTO> diseaseLabels = doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS().stream().filter(d
                        -> d.getCount() != null && !"全部".equals(d.getDisease())).sorted(Comparator.comparingInt(DiseaseLabelClientDTO::getCount)
                        .reversed()).collect(Collectors.toList());
                diseaseLabels = diseaseLabels.size() > DEFAULT_DISEASE_LABELS_SIZE ? diseaseLabels.subList(0, DEFAULT_DISEASE_LABELS_SIZE) : diseaseLabels;
                List<DiseaseLabelDTO> diseaseLabelDtos = Lists.newArrayListWithCapacity(diseaseLabels.size());
                diseaseLabels.forEach(diseaseLabel -> {
                    DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
                    diseaseLabelDTO.setDisease(diseaseLabel.getDisease());
                    String countStr;
                    if (Objects.nonNull(diseaseLabel.getCount()) && diseaseLabel.getCount() > 10000) {
                        countStr = BigDecimal.valueOf((float)diseaseLabel.getCount()/10000).setScale(1, BigDecimal.ROUND_HALF_UP)+"万";
                    } else {
                        countStr = Objects.nonNull(diseaseLabel.getCount()) ? diseaseLabel.getCount().toString() : "0";
                    }
                    diseaseLabelDTO.setCount(countStr);
                    diseaseLabelDtos.add(diseaseLabelDTO);
                });
                doctorSearchItemDTO.setDiseaseLabelDtos(diseaseLabelDtos);
            }

            // 处理医生打标标签【金刚位】
            boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SELF_SUPPORT_DOCTOR_MARK_SWITCH,true);
            if (flag) {
                Map<Integer, List<DoctorTagClientDTO>> convertResult = doctorBasicService.doctorTagBeanConvert(doctorInfoDTO.getDoctorTagSearchDTOMap());
                if (MapUtils.isNotEmpty(convertResult)) {
                    List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(convertResult, DuccConstant.DOCTOR_TAG_SHOW_CONFIG);
                    if (CollectionUtils.isNotEmpty(doctorTag)) {
                        List<DoctorTagDTO> doctorTagList = CollectionUtil.isNotEmpty(doctorSearchItemDTO.getDoctorTagList()) ? doctorSearchItemDTO.getDoctorTagList() : new ArrayList<>();
                        doctorTagList.addAll(doctorTag);
                        doctorTagList = doctorTagList.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
                        doctorSearchItemDTO.setDoctorTagList(doctorTagList);
                    }
                }
            }
        }
        return doctorSearchItemDTOList;
    }

}
