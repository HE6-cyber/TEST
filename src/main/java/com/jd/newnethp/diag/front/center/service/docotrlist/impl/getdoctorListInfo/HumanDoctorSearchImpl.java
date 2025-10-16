package com.jd.newnethp.diag.front.center.service.docotrlist.impl.getdoctorListInfo;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto;
import com.jd.nethp.algorithm.engineering.search.export.param.NumberRangeParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.GetDoctorListInfoService;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 患者端页面医生列表
 *
 * @author pengdeman
 */
@Slf4j
@Component("searchDoctorList")
public class HumanDoctorSearchImpl implements GetDoctorListInfoService {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private LbsServiceRpc lbsServiceRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "newnethpfront_component_GetDoctorListInfoService_searchDoctorList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListInfoDTO getDoctorListInfo(CommonQueryDoctorListParam param) {
        log.info("GetDoctorListInfoService->HumanDoctorSearchImpl->param={}", JsonUtil.toJSONString(param));
        DoctorListInfoDTO doctorListInfo = new DoctorListInfoDTO();
        if (Objects.isNull(param.getExtendInfo()) || Objects.isNull(param.getExtendInfo().get("sceneCode"))
                || Objects.isNull(param.getExtendInfo().get("searchParamJson"))) {
            return doctorListInfo;
        }

        Map<String, Object> paramMap = this.getParamMap(param);
        SearchResultDto searchResultDto = doctorSearchRpc.humanDoctorSearch(param.getExtendInfo().get("sceneCode").toString(), paramMap);
        if (Objects.isNull(searchResultDto) || Objects.isNull(searchResultDto.getData()) || CollectionUtil.isEmpty(searchResultDto.getData().getData())) {
            return doctorListInfo;
        }
        List<Map<String, Object>> searchResult = searchResultDto.getData().getData();
        List<Long> doctorIdList = searchResult.stream().map(search -> Long.parseLong(search.get("doctorId").toString())).collect(Collectors.toList());
        doctorListInfo.setDoctorIds(doctorIdList);
        log.info("GetDoctorListInfoService->HumanDoctorSearchImpl->doctorListInfo={}", JsonUtil.toJSONString(doctorListInfo));
        return doctorListInfo;
    }

    /**
     * 构建查询推荐医生接口入参
     *
     * @param param 接口入参
     * @return 查询推荐医生入参
     */
    private Map<String, Object> getParamMap(CommonQueryDoctorListParam param) {
        Map<String, Object> paramMap = new HashMap<>(64);
        Map<String, Object> searchParamJson = (Map<String, Object>) param.getExtendInfo().get("searchParamJson");
        //公私域打通，添加租户id，添加开关
        boolean enablePrivateDomain = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENABLE_PRIVATE_DOMAIN_SWITCH, false);
        if (enablePrivateDomain) {
            String tenantId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRIVATE_DOMAIN_TENANT_ID_KEY, "");
            if (StringUtil.isNotBlank(tenantId)){
                List<String> collect = Arrays.asList(tenantId.split(","));
                paramMap.put("tenantIds", collect);
            }
        }
        // 入参pin
        if (Objects.nonNull(param.getPin())) {
            paramMap.put("pin", param.getPin());
        }
        // 搜索页面id，翻页不变
        if (Objects.nonNull(searchParamJson.get("pvId"))) {
            paramMap.put("pvId", searchParamJson.get("pvId").toString());
        }
        // 访问搜索id，翻页变化
        if (Objects.nonNull(searchParamJson.get("logId"))){
            paramMap.put("logId", searchParamJson.get("logId").toString());
        }
        // 搜索词
        if (Objects.nonNull(searchParamJson.get("querySentence"))){
            paramMap.put("querySentence", searchParamJson.get("querySentence").toString());
        }
        // 疾病id列表
        if (Objects.nonNull(searchParamJson.get("diseases"))){
            paramMap.put("diseases", JsonUtil.parseArray(searchParamJson.get("diseases").toString(), String.class));
        }
        // 一级科室id
        if (Objects.nonNull(searchParamJson.get("departmentId"))){
            paramMap.put("departmentId", Integer.parseInt(searchParamJson.get("departmentId").toString()));
        }
        // 二级科室id
        if (Objects.nonNull(searchParamJson.get("secondDepartmentId"))){
            paramMap.put("secondDepartmentId", Integer.parseInt(searchParamJson.get("secondDepartmentId").toString()));
        }
        // 排序类型 [ 1-综合排序 2-咨询人次从多到少 3-好评率从高到低 4-价格从低到高 5-响应时间从短到长 ]
        if (Objects.nonNull(searchParamJson.get("sortItem"))){
            paramMap.put("sortItem", Integer.parseInt(searchParamJson.get("sortItem").toString()));
        }
        // 是否名医
        if (Objects.nonNull(searchParamJson.get("famous"))){
            paramMap.put("famous", Boolean.valueOf(searchParamJson.get("famous").toString()));
        }
        // 是否能开方
        if (Objects.nonNull(searchParamJson.get("openRx"))){
            paramMap.put("openRx", Boolean.valueOf(searchParamJson.get("openRx").toString()));
        }
        // 医院等级 [ 1-一级医院 2-二级医院 3-三级甲等 4-三级其他 5-其他 ]
        if (Objects.nonNull(searchParamJson.get("hospitalGradeIds"))){
            paramMap.put("hospitalGradeIds", JsonUtil.parseArray(searchParamJson.get("hospitalGradeIds").toString(), Integer.class));
        }
        // 医生服务类型 [ 1:图文 2:视频 3:电话 ]
        if (Objects.nonNull(searchParamJson.get("doctorServiceTypeIds"))){
            paramMap.put("doctorServiceTypeIds", JsonUtil.parseArray(searchParamJson.get("doctorServiceTypeIds").toString(), Integer.class));
        }
        // 医生职称等级
        if (Objects.nonNull(searchParamJson.get("doctorTitleIds"))){
            paramMap.put("doctorTitleIds", JsonUtil.parseArray(searchParamJson.get("doctorTitleIds").toString(), Integer.class));
        }
        // 省ID
        if (Objects.nonNull(searchParamJson.get("provinceId"))){
            paramMap.put("provinceId", Long.valueOf(searchParamJson.get("provinceId").toString()));
        }
        // 市ID
        if (Objects.nonNull(searchParamJson.get("cityId"))){
            paramMap.put("cityId", Long.valueOf(searchParamJson.get("cityId").toString()));
        }
        // 医院ID
        if (Objects.nonNull(searchParamJson.get("hospitalId"))){
            paramMap.put("hospitalId", Long.valueOf(searchParamJson.get("hospitalId").toString()));
        }
        // 是否至少开通一个服务
        if (Objects.nonNull(searchParamJson.get("leastHaveOneService"))){
            paramMap.put("leastHaveOneService", Boolean.valueOf(searchParamJson.get("leastHaveOneService").toString()));
        }
        // 所属机构集合
        if (Objects.nonNull(searchParamJson.get("affiliationList"))){
            paramMap.put("affiliationList", JsonUtil.parseArray(searchParamJson.get("affiliationList").toString(), Integer.class));
        }
        // 排除的一级科室集合
        if (Objects.nonNull(searchParamJson.get("excludeDepartmentId"))){
            paramMap.put("excludeDepartmentId", JsonUtil.parseArray(searchParamJson.get("excludeDepartmentId").toString(), Integer.class));
        }
        // 价格区间
        if (Objects.nonNull(searchParamJson.get("numberRangeParams"))){
            paramMap.put("numberRangeParams", JsonUtil.parseArray(searchParamJson.get("numberRangeParams").toString(), NumberRangeParam.class));
        }
        // 页码
        paramMap.put("pageNo", param.getPageIndex());
        // 每页查询条数
        paramMap.put("pageSize", param.getPageSize());
        // 自营医生筛选
        if (Objects.nonNull(searchParamJson.get("selfEmployedDoc"))) {
            paramMap.put("selfEmployedDoc", Boolean.valueOf(searchParamJson.get("selfEmployedDoc").toString()));
        }
        // 力荐
        if (Objects.nonNull(searchParamJson.get("strongRec"))) {
            paramMap.put("strongRec", Boolean.valueOf(searchParamJson.get("strongRec").toString()));
        }
        // 本地标签搜索，前端传入是否筛选标记，通过经纬度查询用户省份
        if (Objects.nonNull(searchParamJson.get("local")) && Boolean.parseBoolean(searchParamJson.get("local").toString())) {
            Division division = this.getDivison(searchParamJson.get("lng"), searchParamJson.get("lat"));
            if (Objects.nonNull(division) && Objects.nonNull(division.getProvince())) {
                paramMap.put("provinceId", division.getProvinceId());
            }
        }
        return paramMap;
    }

    public Division getDivison(Object lng, Object lat){
        if(Objects.isNull(lng) || Objects.isNull(lat)){
            return null;
        }
        double lngConv;
        double latConv;
        try{
            lngConv= Double.parseDouble(lng.toString());
            latConv= Double.parseDouble(lat.toString());
        }catch (Exception e){
            log.info("HumanDoctorSearchImpl, 经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}
