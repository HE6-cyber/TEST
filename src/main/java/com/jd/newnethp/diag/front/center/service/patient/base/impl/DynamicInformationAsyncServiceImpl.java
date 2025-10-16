package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DynamicInformationAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildServiceV2;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.PageComponentV3DTO;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

/**
 * 动态数据异步处理服务
 * author zhangshaodi
 *
 * @date 2023/1/18 20:30
 */
@Slf4j
@Service
public class DynamicInformationAsyncServiceImpl implements DynamicInformationAsyncService {
    @Autowired
    private Map<String, DynamicInformationBuildServiceV2> dynamicInformationBuildServiceV2;
    @Autowired
    private VegaService vegaService;
    @Override
    @Async("dynamicInformationPoolTaskExecutor")
    public Future<List<String>> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO, PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam, String logId, String traceId) {

        try{
            //设置logId traceId
            LogSDKUtil.setTraceId(logId, traceId);
            List<String> strings = new ArrayList<>();
            DynamicInformationBuildServiceV2 dynamicInformationBuildServiceV2 = this.dynamicInformationBuildServiceV2.get(pageComponentV3DTO.getComponentName());

            if(dynamicInformationBuildServiceV2 == null){
                strings = dynamicInformationFass(dynamicInformationDTO,pageComponentV3DTO, dynamicInformationConfigV3DTO,dynamicInformationParam);
            }else{
                strings = dynamicInformationBuildServiceV2.dynamicInformationBuild(dynamicInformationDTO,pageComponentV3DTO, dynamicInformationConfigV3DTO,dynamicInformationParam);
            }
            return new AsyncResult<>(strings);
        }catch (Exception e){
            log.error("动态数据组件{} 执行异常",pageComponentV3DTO.getComponentName(), e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("动态数据组件【%s】构建信息异常，logId:%s, 异常信息：%s", pageComponentV3DTO.getComponentName(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            return new AsyncResult<>(new ArrayList<String>());
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }


    /**
     * 动态数据接Fass
     * @param dynamicInformationDTO
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @param dynamicInformationParam
     */
    private List<String> dynamicInformationFass(DynamicInformationDTO dynamicInformationDTO, PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam) {
        log.info("OrderDetailAsyncServiceImpl dynamicInformationFass model={}",pageComponentV3DTO.getComponentName());
        Map param = new HashMap<String,Object>();
        param.put("dynamicInformationDTO",dynamicInformationDTO);
        param.put("pageComponentV3DTO",pageComponentV3DTO);
        param.put("dynamicInformationConfigV3DTO",dynamicInformationConfigV3DTO);
        param.put("dynamicInformationParam",dynamicInformationParam);
        List<String> strings = (List<String>)vegaService.getData(pageComponentV3DTO.getComponentName(), param);
        return strings;
    }

}
