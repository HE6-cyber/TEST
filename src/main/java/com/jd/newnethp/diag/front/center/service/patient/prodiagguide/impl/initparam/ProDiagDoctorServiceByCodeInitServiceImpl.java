package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;


import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ComponentExtendOrderService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 查询医生是否开通服务对应服务
 * @author zhangkai317
 * 2022年07月26日18:24:23
 */
@Service("proDiagDoctorServiceByCodeInit")
public class ProDiagDoctorServiceByCodeInitServiceImpl implements ProDiagInitParam {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private DuccUtil duccUtil;
    private static Logger logger = LogUtil.getLogger(ProDiagDoctorServiceByCodeInitServiceImpl.class);

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM,String.class);
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,ProDiagGuideConstant.COMPONENT_PREFIX+"doctor_service","");

        if(StringUtil.isBlank(config)){
            return;
        }
        JSONObject doctorServiceParamConfig = JsonUtil.parseObject(config);
        String specialConfig = doctorServiceParamConfig.getString(specialParam);
        if(StringUtil.isBlank(specialConfig)){
            return;
        }
        String queryEsListParamStr = JSLTUtil.jsonAdapt(specialConfig,specialConfig,JsonUtil.toJSONString(proDiagGuideContext.getContextParam()));
        if(StringUtil.isBlank(specialConfig)){
            return;
        }
        DoctorServiceQueryClientParam queryClientParam = JsonUtil.parseObject(queryEsListParamStr,DoctorServiceQueryClientParam.class);
        if(Objects.isNull(queryClientParam) || Objects.isNull(queryClientParam.getDocId())){
            return;
        }
        List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(queryClientParam);
        if(CollectionUtil.isEmpty(doctorOpenServiceClientDTOS)){
            return;
        }
        Map<String,DoctorOpenServiceClientDTO> doctorServiceMap = Maps.newHashMap();
        for(DoctorOpenServiceClientDTO doc : doctorOpenServiceClientDTOS){
            if (!Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL,doc.getOnSellStatus())) {
                continue;
            }
            doctorServiceMap.put(String.valueOf(doc.getServiceGroupType()),doc);
        }
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DOCTOR_SERVICE_CODE_MAP,doctorServiceMap);
    }
}
