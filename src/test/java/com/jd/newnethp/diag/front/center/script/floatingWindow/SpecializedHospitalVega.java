package com.jd.newnethp.diag.front.center.script.floatingWindow;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Classname SpecializedHospitalVega
 * @Description 专科医院悬浮窗
 * @Date 2023/7/13 9:31 下午
 * @Created by xuheng
 */
public class SpecializedHospitalVega extends SingletonScript {

    private static final Map<Long, String> DepartId_FloatingWindow = new HashMap<>();

    static {
        DepartId_FloatingWindow.put(7300043L, "{\"floatingName\":\"皮肤医院\",\"windowType\":\"specializedHospital\",\"imageUrl\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/16718/1/25112/1289/64b104f0Fcc188a2c/363509faca25aa6f.png\",\"targetUrl\":\"https://pro.m.jd.com/mall/active/2prYC1mPgcxyehckXxz4RRSPpbX1/index.html?babelChannel=ttt142&showhead=no\"}\n");
        DepartId_FloatingWindow.put(7300035L, "{\"floatingName\":\"皮肤医院\",\"windowType\":\"specializedHospital\",\"imageUrl\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/16718/1/25112/1289/64b104f0Fcc188a2c/363509faca25aa6f.png\",\"targetUrl\":\"https://pro.m.jd.com/mall/active/2prYC1mPgcxyehckXxz4RRSPpbX1/index.html?babelChannel=ttt142&showhead=no\"}\n");
        DepartId_FloatingWindow.put(7300036L, "{\"floatingName\":\"皮肤医院\",\"windowType\":\"specializedHospital\",\"imageUrl\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/16718/1/25112/1289/64b104f0Fcc188a2c/363509faca25aa6f.png\",\"targetUrl\":\"https://pro.m.jd.com/mall/active/2prYC1mPgcxyehckXxz4RRSPpbX1/index.html?babelChannel=ttt142&showhead=no\"}\n");
        DepartId_FloatingWindow.put(73000239L, "{\"floatingName\":\"皮肤医院\",\"windowType\":\"specializedHospital\",\"imageUrl\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/16718/1/25112/1289/64b104f0Fcc188a2c/363509faca25aa6f.png\",\"targetUrl\":\"https://pro.m.jd.com/mall/active/2prYC1mPgcxyehckXxz4RRSPpbX1/index.html?babelChannel=ttt142&showhead=no\"}\n");
        DepartId_FloatingWindow.put(7300099L, "{\"floatingName\":\"皮肤医院\",\"windowType\":\"specializedHospital\",\"imageUrl\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/16718/1/25112/1289/64b104f0Fcc188a2c/363509faca25aa6f.png\",\"targetUrl\":\"https://pro.m.jd.com/mall/active/2prYC1mPgcxyehckXxz4RRSPpbX1/index.html?babelChannel=ttt142&showhead=no\"}\n");
    }

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("SpecializedHospitalVega-->inter binding={}", JsonUtil.toJSONString(binding));
        Boolean booleanConfig = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.SPECIALIZEDHOSPITALVEGA_SWITCH, false);
        if (BooleanUtils.isFalse(booleanConfig)) {
            logger.info("SpecializedHospitalVega run switch is false");
            return null;
        }
        if (!binding.hasVariable("param") || !binding.hasVariable("floatings")) {
            logger.error("SpecializedHospitalVega param or floatings is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            FloatingParam floatingParam = (FloatingParam) binding.getVariable("param");
            List<FloatingDTO> floatings = (List<FloatingDTO>) binding.getVariable("floatings");
            if (floatingParam == null || StringUtil.isBlank(floatingParam.getTenantId()) ){
                logger.error("SpecializedHospitalVega doctorPin or tenantId is null");
                return null;
            }
            Long secondDepartId = null;
            if (StringUtil.isNotBlank(floatingParam.getDoctorPin())){
                DoctorDetailClientParam param = new DoctorDetailClientParam();
                param.setDoctorPin(floatingParam.getDoctorPin());
                param.setTenantId(floatingParam.getTenantId());
                DoctorInfoDetailClientDTO doctorInfo = doctorSearchRpc.queryDoctorInfoByDocPin(param);
                if (doctorInfo != null){
                    secondDepartId = doctorInfo.getSecondDepartId();
                }
            }
            if (floatingParam.getDoctorId() != null){
                DoctorBatchClientParam param1 = new DoctorBatchClientParam();
                Set<Long> doctorIdSet = new HashSet<>();
                doctorIdSet.add(floatingParam.getDoctorId());
                // 设置DoctorBatchClientParam对象的doctorIdSet和tenantId属性
                param1.setDoctorIdSet(doctorIdSet);
                param1.setTenantId(FrontConstant.JD_TENANT_TYPE);
                // 从缓存中查询医生列表
                List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = doctorSearchRpc.queryDoctorListFromCache(param1);
                if (nethpDoctorCombinedDTOS!= null && !nethpDoctorCombinedDTOS.isEmpty()){
                    NethpDoctorCombinedDTO nethpDoctorCombinedDTO = nethpDoctorCombinedDTOS.get(0);
                    if (nethpDoctorCombinedDTO != null){
                        secondDepartId =nethpDoctorCombinedDTO.getSecondDepartId();
                    }
                }
            }


            if (secondDepartId != null) {
                String s = DepartId_FloatingWindow.get(secondDepartId);
                if (StringUtil.isNotBlank(s)) {
                    FloatingDTO floatingDTO = JsonUtil.parseObject(s, FloatingDTO.class);
                    floatings.add(floatingDTO);
                }
            }
        } catch (Exception e) {
            logger.error("SpecializedHospitalVega->run error,logId={}", MDC.get(SystemConstant.RX_LOGID), e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("SpecializedHospitalVega error, 执行预案=http://taishan.jd.com/emergency/detail?planId=3613, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));

        }
        return null;
    }

    public static void main(String[] args) {
        for (String value : DepartId_FloatingWindow.values()) {
            System.out.println(JsonUtil.parseObject(value, FloatingDTO.class));
        }
    }
}
