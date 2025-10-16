package com.jd.newnethp.diag.front.center.script.hospital;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.domain.SelectValueSub;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigClientDTO;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchQueryClientParam;
import groovy.lang.Binding;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Classname FrontFassHospitalMapSearchTabVega
 * @Description 医院地图选项卡
 * @Date 2023/8/16 8:27 下午
 * @Created by xuheng
 */
public class FrontFassHospitalMapSearchTabVega extends SingletonScript {
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    private static Map typeMap = new HashMap();
    static {
        typeMap.put("1","99");
        typeMap.put("2","2");
        typeMap.put("3","10");
        typeMap.put("4","9");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("HospitalMapSearchTabVega-->inter");
        Map result = new HashMap();
        //脚本降级   不下发筛选项
        Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.VEGA_HOSPITALMAPSEARCHTABVEGA_SWITCH, false);
        if (BooleanUtils.isFalse(booleanConfig)) {
            logger.info("HospitalMapSearchTabVega run switch is false");
            return result;
        }
        if (!binding.hasVariable("url")){
            logger.error("HospitalMapSearchTabVega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            Object paramObj = binding.getVariable("url");
            List<SearchTab> list = new ArrayList<>();
            String url = (String) paramObj;
            logger.info("HospitalMapSearchTabVega url:{}", JsonUtil.toJSONString(url));
            //解析uri,提取链接参数
            Map<String, String> paramsForUrl = HttpUtil.getParamsForUrl(url);

            if (paramsForUrl.containsKey("mapid") && (TenantTypeEnum.JD_WEICAI.getCode().equals(paramsForUrl.get("tenantid")) || TenantTypeEnum.JD_JD.getCode().equals(paramsForUrl.get("tenantid")))){
                MapDataSearchQueryClientParam param = new MapDataSearchQueryClientParam();
                param.setTenantId(paramsForUrl.get("tenantid"));
                param.setMapProjectId(Long.valueOf(paramsForUrl.get("mapid")));
                //获取筛选项列表
                List<MapDataConfigClientDTO> mapDataConfigClientDTOS = hospitalBaseSearchGWExportRpc.queryMapDataConfigInfo(param);

                if (CollectionUtil.isNotEmpty(mapDataConfigClientDTOS)){
                    //筛选项排序
                    List<MapDataConfigClientDTO> mapDataConfigClientDTOList = mapDataConfigClientDTOS.stream().sorted(Comparator.comparing(MapDataConfigClientDTO::getSort)).collect(Collectors.toList());
                    String type = "4";
                    if(paramsForUrl.containsKey("type")){
                        type = paramsForUrl.get("type");
                    }
                    searchTabBuild(mapDataConfigClientDTOList,list,(String) typeMap.get(type));
                    result.put("searchTabList",list);
                    return result;
                }
            }

        } catch (Exception e) {
            logger.error("HospitalMapSearchTabVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_HOSPITALMAPSEARCHTABVEGAE_ERROR, String.format("HospitalMapSearchTabVega error,执行预案=http://taishan.jd.com/emergency/detail?planId=3563, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return result;
    }
    private void searchTabBuild(List<MapDataConfigClientDTO> mapDataConfigClientDTOList,List<SearchTab> list,String code){
        for (MapDataConfigClientDTO mapDataConfigClientDTO : mapDataConfigClientDTOList) {
            SearchTab searchTab = new SearchTab().buildNew(mapDataConfigClientDTO);
            if (CollectionUtil.isNotEmpty(searchTab.getSelectValues())){
                //设置待选项默认值
                if ("sortSearchInfo".equals(searchTab.getTabCode())){
                    for (SearchTab.SelectValue selectValue : searchTab.getSelectValues()) {
                        if ("complexSort".equals(selectValue.getValue())){
                            selectValue.setSelected(true);
                        }
                        if ("distanceSort".equals(selectValue.getValue())){
                            selectValue.setSelectRule("locationRule");
                        }
                    }
                }
                if("mapDataServiceType".equals(searchTab.getTabCode())){
                    for (SearchTab.SelectValue selectValue:searchTab.getSelectValues()){
                        if(code.equals(selectValue.getValue())){
                            selectValue.setSelected(true);
                        }
                    }

                }
                list.add(searchTab);
            }
        }
    }
}
