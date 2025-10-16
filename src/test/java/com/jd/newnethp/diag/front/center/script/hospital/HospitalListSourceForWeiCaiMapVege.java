package com.jd.newnethp.diag.front.center.script.hospital;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.domain.SelectValueSub;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalFlagDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalFrontDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalListResultDTO;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Classname HospitalListSourceForWeiCaiMapVege
 * @Description 根据地图项目id与租户获取医院集合
 * @Date 2023/6/9 3:54 下午
 * @Created by xuheng
 */
public class HospitalListSourceForWeiCaiMapVege extends SingletonScript {
    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    FassExecuteService fassExecuteService;
    @Value('${ducc-env}')
    private String env;
    /**
     * 机构跳转链接（预发）
     */
    private final String INSTITUTE_URL_PREFIX = "https://laputa-yf.jd.com/yft-c/inquiry/map?isMechanism=true&institutionId={institutionId}&mapid={mapid}";
    /**
     * 机构跳转链接（线上）
     */
    private final String INSTITUTE_URL_PREFIX_ONLINE = "https://laputa.jd.com/yft-c/inquiry/map?isMechanism=true&institutionId={institutionId}&mapid={mapid}";
    /**
     * 生产环境 production
     */
    public static final String PRODUCTION_ENV = "production";
    /**
     * 服务类型code
     */
    private final String SERVICE_TYPE_CODE= "mapDataServiceType";

    private final String MAPDATA_FLAGCODE_PREFIX= "MapData_FlagCode_";
    /**
     * 问诊加号的value
     */
    private static final String WZJH_VALUE = "MapData_FlagCode_9";
    /**
     * 预约用药的value
     */
    private static final String YYYY_VALUE = "MapData_FlagCode_10";
    /**
     * 预约输注的value
     */
    private static final String YYSZ_VALUE = "MapData_FlagCode_2";
    /**
     * 门诊加号的value
     */
    private static final String MZJH_VALUE = "MapData_FlagCode_4";

    @Override
    public Object run(Binding binding) {
        logger.info("HospitalListSourceForWeiCaiMapVege-->inter");
        Map map = new HashMap();
        try {
            Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.VEGA_HOSPITALLISTSOURCEFORWEICAIMAPVEGE_SWITCH, false);
            if (BooleanUtils.isFalse(booleanConfig)){
                logger.info("HospitalListSourceForWeiCaiMapVege run switch is false");
                return map;
            }
            Object paramObj = binding.getVariable("param");
            if (Objects.isNull(paramObj)) {
                logger.error("HospitalListSourceForWeiCaiMapVege paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            HospitalListParam param = (HospitalListParam) paramObj;

            //检查检索条件
            checkSearch(param);

            logger.info("HospitalListSourceForWeiCaiMapVege param:{}", JsonUtil.toJSONString(param));
            HospitalListResultDTO list = hospitalBaseSearchGWExportRpc.queryMapDataRelationInfoList(param);
            if (list == null
                    || (list.getTotalCount() == null || list.getTotalCount() < 1)){
                //无搜索结果  走推荐
                HospitalListParam recommendParam = new HospitalListParam();
                BeanUtil.copyProperties(param,recommendParam);
                HospitalListResultDTO resultDTO = hospitalBaseSearchGWExportRpc.recommendMapDataInfoList(recommendParam);
                buildInstitutionInformation(resultDTO,param);
                if (resultDTO != null && CollectionUtil.isNotEmpty(resultDTO.getHospitalDTOList())){
                    list = resultDTO;
                    list.setRecommendHospitalDTOList(resultDTO.getHospitalDTOList());
                    list.setHospitalDTOList(null);
                }
            }else {
                buildInstitutionInformation(list,param);
            }
            map.put("result",list);
        } catch (Exception e) {
            logger.error("HospitalListSourceForWeiCaiMapVege#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_HOSPITALLISTSOURCEFORWEICAIMAPVEGE_ERROR, String.format("HospitalListSourceForWeiCaiMapVege error,执行预案=http://taishan.jd.com/emergency/detail?planId=3563, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }
    private void buildInstitutionInformation(HospitalListResultDTO list,HospitalListParam param ){
        for (HospitalFrontDTO hospitalFrontDTO : list.getHospitalDTOList()){
            String institutionUrl = INSTITUTE_URL_PREFIX;
            if(PRODUCTION_ENV.equals(env)){
                institutionUrl = INSTITUTE_URL_PREFIX_ONLINE;
            }
            String urlReplace = institutionUrl.replace("{institutionId}",hospitalFrontDTO.getHospitalId().toString());
            String urlReplace2 = urlReplace.replace("{mapid}",param.getMapId());
            hospitalFrontDTO.setTurnOutwardUrl(urlReplace2);
            String value = getSelectValue(param.getSearchTabList());
            logger.info("HospitalListSourceForWeiCaiMapVege value:{}", value);
            if (WZJH_VALUE.equals(value)) {
                hospitalFrontDTO.setHospitalFlagSearchDTOList(new ArrayList<>());
                logger.info("HospitalListSourceForWeiCaiMapVege hospitalFrontDTO:{}", JsonUtil.toJSONString(hospitalFrontDTO));
            } else if (YYSZ_VALUE.equals(value)) {
                hospitalFrontDTO.setMapDataTeamRelationClientDTOS(new ArrayList<>());
                List<HospitalFlagDTO> filteredList = hospitalFrontDTO.getHospitalFlagSearchDTOList().stream()
                        .filter(hospitalFlagDTO -> YYSZ_VALUE.equals(hospitalFlagDTO.getFlagCode()))
                        .collect(Collectors.toList());
                setIcon(filteredList);
                hospitalFrontDTO.setHospitalFlagSearchDTOList(filteredList);
            } else if (YYYY_VALUE.equals(value)) {
                hospitalFrontDTO.setMapDataTeamRelationClientDTOS(new ArrayList<>());
                List<HospitalFlagDTO> filteredList = hospitalFrontDTO.getHospitalFlagSearchDTOList().stream()
                        .filter(hospitalFlagDTO -> YYYY_VALUE.equals(hospitalFlagDTO.getFlagCode()))
                        .collect(Collectors.toList());
                setIcon(filteredList);
                hospitalFrontDTO.setHospitalFlagSearchDTOList(filteredList);
            } else {
                hospitalFrontDTO.setMapDataTeamRelationClientDTOS(new ArrayList<>());
                List<HospitalFlagDTO> filteredList = hospitalFrontDTO.getHospitalFlagSearchDTOList().stream()
                        .filter(hospitalFlagDTO -> !YYYY_VALUE.equals(hospitalFlagDTO.getFlagCode()) &&
                                !YYSZ_VALUE.equals(hospitalFlagDTO.getFlagCode()) &&
                                !WZJH_VALUE.equals(hospitalFlagDTO.getFlagCode()) &&
                                !MZJH_VALUE.equals(hospitalFlagDTO.getFlagCode()))
                        .collect(Collectors.toList());
                setIcon(filteredList);
                hospitalFrontDTO.setHospitalFlagSearchDTOList(filteredList);
            }
        }
    }
    private void setIcon(List<HospitalFlagDTO> flagDTOS){
        Map<String,String> mapping = new HashMap<>();
        mapping = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.MEMORY_MAP_ICON_MAPPING,Map.class,mapping);
        Iterator<HospitalFlagDTO> iterator = flagDTOS.iterator();
        while (iterator.hasNext()) {
            HospitalFlagDTO hospitalFlagDTO = iterator.next();
            if(org.apache.commons.collections4.MapUtils.isNotEmpty(mapping)){
                String code = hospitalFlagDTO.getFlagCode().replace(MAPDATA_FLAGCODE_PREFIX,"");
                if(mapping.get(code) != null){
                    hospitalFlagDTO.setIcon(mapping.get(code));
                }
            }
        }
    }

    private String getSelectValue(List<SearchTab> searchTabList){
        if( CollectionUtil.isEmpty(searchTabList)){
            return "";
        }
        String value = "";
        for (SearchTab searchInfo : searchTabList){
            if(SERVICE_TYPE_CODE.equals(searchInfo.getTabCode())){
                List<SearchTab.SelectValue>  selectValues = searchInfo.getSelectValues();
                for (SearchTab.SelectValue selectValue : selectValues){
                    logger.info("HospitalListSourceForWeiCaiMapVege#getSelectValue selectValue={},selected={}",JsonUtil.toJSONString(selectValue),selectValue.isSelected());
                    if(selectValue.isSelected() ){
                        if("9".equals(selectValue.getValue()) || "2".equals(selectValue.getValue()) || "10".equals(selectValue.getValue())){
                            return MAPDATA_FLAGCODE_PREFIX+selectValue.getValue();
                        }
                    }
                }
            }
        }
        return value;
    }

    /**
     * 检查检索条件
     * @param param
     * @return List<SearchTab>
     */
    private void checkSearch(HospitalListParam param) {
        //首次进入页面未加载检索项，服务端获取默认检索条件
        if (param != null && CollectionUtil.isEmpty(param.getSearchTabList())){
            Map<String,Object> faasParam = Maps.newHashMap();
            faasParam.put("url",param.getUrl());
            Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("FrontFassHospitalMapSearchTabVega"));
            if (MapUtils.isNotEmpty(map)){
                List<SearchTab> searchTabList = (List<SearchTab>) map.get("searchTabList");
                param.setSearchTabList(searchTabList);
            }
        }
    }
}
