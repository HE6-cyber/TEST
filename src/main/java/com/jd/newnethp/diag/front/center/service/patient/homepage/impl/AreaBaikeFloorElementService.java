package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.DepartmentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.health.disease.dto.DepartmentsDto;
import com.jd.health.disease.dto.DiseaseSymptomKeywordDTO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.WordTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.BaikeContent;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 疾病百科楼层
 *
 * @author dupenglun
 * @date 2021-07-01 16:46
 */
@Service("areaBaike")
public class AreaBaikeFloorElementService implements FloorElementService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private FloorElementRpc floorElementRpc;

    @Resource
    private DuccUtil duccUtil;

    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.AreaBaikeFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {

        String pin = map.get("pin") == null ? null : map.get("pin").toString();
        // 默认false 如果不配置 不走灰度
        boolean newVersionFlag = grayscaleService.simpleGrayscale(GrayscaleConstants.AREA_BAIKE_FLOOR_SWITCH,pin,true);
        if(!newVersionFlag) {
            logger.info("KingKongAreaBaikeFloorService-->getElement 命中灰度逻辑");
            return getElementOldVersion(map);
        }

        if (map.get("contentName") == null) {
            logger.info("KingKongAreaBaikeFloorService-->getElement param is null");
            return null;
        }

        Integer wordType = null;
        if (map.get("wordType") != null) {
            wordType = Integer.parseInt(map.get("wordType").toString());
        }
        Integer wordSubType = null;
        if (map.get("wordSubType") != null) {
            wordSubType = Integer.parseInt(map.get("wordSubType").toString());
        }
        WordTypeEnum wordTypeEnum = WordTypeEnum.valueOfByWordTypeAndWordSubType(wordType, wordSubType);
        String contentName = map.get("contentName").toString();

        ContentParam contentParam = new ContentParam();
        contentParam.setTenantId(287L);
        contentParam.setSearchKeyword(contentName);


        //  获取关键词类型对应的百科类型
        if(wordTypeEnum != null && wordTypeEnum.getNewContentTypes() != null) {
            List<Integer> contentTypes = new ArrayList<>();
            contentTypes.addAll(Arrays.asList(wordTypeEnum.getNewContentTypes()));
            contentParam.setContentTypes(contentTypes);
        }
        //TODO:服务并行
        ContentDTO contentDTO = floorElementRpc.getBaikeByPreciseWord(contentParam);
        if(contentDTO == null) {
            String word = map.get("word")!=null?map.get("word").toString():contentName;
            DiseaseSymptomKeywordDTO diseaseSymptomInfoByKeyword = floorElementRpc.getDiseaseSymptomInfoByKeyword(word);
            //todo 修改为百科名称
            if(diseaseSymptomInfoByKeyword != null && StringUtil.isNotBlank(diseaseSymptomInfoByKeyword.getEncyclopedieName())) {
                contentParam.setSearchKeyword(diseaseSymptomInfoByKeyword.getEncyclopedieName());
                contentDTO = floorElementRpc.getBaikeByPreciseWord(contentParam);
            }
        }
        BaikeContent baikeContent = new BaikeContent();
        baikeContent.setContentName(contentName);
        if (contentDTO != null) {
            BeanUtil.copyProperties(contentDTO, baikeContent);
            String aliasName = baikeContent.getAliasName();
            if(StringUtil.isNotBlank(aliasName)) {
                baikeContent.setAliasName(aliasName.replaceAll("@@","、"));
            }
            //设置详情跳转URL
            // 营养词保健词 取营养保健百科地址
            String areaBaikeFloorConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AREA_BAIKE_FLOOR_CONFIG, "");
            JSONObject areaBaikeConfigItem = null;
            if(StringUtils.isNotBlank(areaBaikeFloorConfig)) {
                JSONObject areaBaikeFloorConfigJSONObject = JSON.parseObject(areaBaikeFloorConfig);
                areaBaikeConfigItem = areaBaikeFloorConfigJSONObject.getJSONObject(wordTypeEnum.toString());
            }
            if(areaBaikeConfigItem != null) {
                String detailUrl = areaBaikeConfigItem.getString("detailUrl");
                if(StringUtil.isNotBlank(detailUrl)) {
                    baikeContent.setContentDetailUrl(detailUrl.replaceAll("\\{contentId}", baikeContent.getContentId().toString()));
                }
                JSONArray displayFields = areaBaikeConfigItem.getJSONArray("displayFields");
                if( displayFields!= null) {
                    baikeContent.setDisplayFields(displayFields.toJavaList(String.class));
                }
            }
        }
         // 除疾病外不显示科室
        if(wordSubType !=null && wordSubType.intValue()>1) {
            return baikeContent;
        }
        //查询疾病词对应科室信息
        DepartmentsDto departmentsDto = floorElementRpc.getDepartmentsByKeyword(contentName);
        //封装主数据科室集合，并赋值返回
        List<DepartmentDTO> departmentDTOS = covertDepartment(departmentsDto.getWesternDepartmentIds(), departmentsDto.getWesternDepartmentNames());
        departmentDTOS.addAll(covertDepartment(departmentsDto.getChineseDepartmentIds(), departmentsDto.getChineseDepartmentNames()));
        baikeContent.setDepartments(departmentDTOS);
        return baikeContent;
    }

    private Object getElementOldVersion(Map map) {
        if (map.get("contentName") == null) {
            logger.info("KingKongAreaBaikeFloorService-->getElement param is null");
            return null;
        }
        Integer wordType = null;
        if (map.get("wordType") != null) {
            wordType = Integer.parseInt(map.get("wordType").toString());
        }
        Integer wordSubType = null;
        if (map.get("wordSubType") != null) {
            wordSubType = Integer.parseInt(map.get("wordSubType").toString());
        }
        WordTypeEnum wordTypeEnum = WordTypeEnum.valueOfByWordTypeAndWordSubType(wordType, wordSubType);
        String contentName = map.get("contentName").toString();
        //获取详情跳转URL
        String jumpUrl = null;
        // 营养词保健词 取营养保健百科地址
        if(wordTypeEnum == WordTypeEnum.HEALTHCARE || wordTypeEnum == WordTypeEnum.NUTRITION) {
            jumpUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NUTRITION_BAIKE_CONTENT_DETAIL_URL, "");
        }else {
            jumpUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BAIKE_CONTENT_DETAIL_URL, "");
        }
        ContentParam contentParam = new ContentParam();
        contentParam.setTenantId(287L);
        contentParam.setSearchKeyword(contentName);


        //  获取关键词类型对应的百科类型
        if(wordTypeEnum != null && wordTypeEnum.getContentTypes() != null) {
            List<Integer> contentTypes = new ArrayList<>();
            contentTypes.addAll(Arrays.asList(wordTypeEnum.getContentTypes()));
            contentParam.setContentTypes(contentTypes);
        }
        ContentDTO contentDTO = floorElementRpc.getBaikeByPreciseWord(contentParam);
        if(contentDTO == null) {
            String word = map.get("word")!=null?map.get("word").toString():contentName;
            DiseaseSymptomKeywordDTO diseaseSymptomInfoByKeyword = floorElementRpc.getDiseaseSymptomInfoByKeyword(word);
            if(diseaseSymptomInfoByKeyword != null && StringUtil.isNotBlank(diseaseSymptomInfoByKeyword.getEncyclopedieName())) {
                contentParam.setSearchKeyword(diseaseSymptomInfoByKeyword.getEncyclopedieName());
                contentDTO = floorElementRpc.getBaikeByPreciseWord(contentParam);
            }
        }
        BaikeContent baikeContent = new BaikeContent();
        baikeContent.setContentName(contentName);
        if (contentDTO != null) {
            BeanUtil.copyProperties(contentDTO, baikeContent);
            //设置详情跳转URL
            baikeContent.setContentDetailUrl(jumpUrl.replaceAll("\\{contentId}", baikeContent.getContentId().toString()));
        }
        // 除疾病外不显示科室
        if(wordSubType !=null && wordSubType.intValue() > 1) {
            return baikeContent;
        }
        //查询疾病词对应科室信息
        DepartmentsDto departmentsDto = floorElementRpc.getDepartmentsByKeyword(contentName);
        //封装主数据科室集合，并赋值返回
        List<DepartmentDTO> departmentDTOS = covertDepartment(departmentsDto.getWesternDepartmentIds(), departmentsDto.getWesternDepartmentNames());
        departmentDTOS.addAll(covertDepartment(departmentsDto.getChineseDepartmentIds(), departmentsDto.getChineseDepartmentNames()));
        baikeContent.setDepartments(departmentDTOS);
        return baikeContent;
    }



    /**
     * 将科室id与name集合封装为对象集合
     * @param departmentIds 科室ID集合
     * @param departmentNames 部门名称集合
     * @return 部门对象集合
     */
    private List<DepartmentDTO> covertDepartment(List<Long> departmentIds, List<String> departmentNames) {
        List<DepartmentDTO> departmentDTOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(departmentIds) || CollectionUtils.isEmpty(departmentNames)) {
            return departmentDTOS;
        }

        if (departmentIds.size() != departmentNames.size()) {
            logger.info("JGWRecommendDoctorFloorElement-->covertDepartment depart size false");
            return departmentDTOS;
        }
        for (int i = 0; i < departmentIds.size(); i++) {
            DepartmentDTO allDepartmentDTO = new DepartmentDTO();
            allDepartmentDTO.setId(departmentIds.get(i));
            allDepartmentDTO.setDepartName(departmentNames.get(i));
            departmentDTOS.add(allDepartmentDTO);
        }
        return departmentDTOS;
    }
}
