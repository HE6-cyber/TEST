package com.jd.newnethp.diag.front.center.service.vega.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.export.patient.pennant.dto.PennantInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.evaluate.client.dto.PennantEvaluateQueryParam;
import com.jdh.nethp.evaluate.client.dto.PennantEvaluationDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Classname FrontFassGetPennantPageScript
 * @Description 获取送锦旗落地页数据
 * @Date 2024/7/24 上午11:04
 * @author  by xuheng
 */
public class FrontFassGetPennantPageScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetPennantPageScript.class);

    /**
     * ducc
     */
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private PennantService pennantService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetPennantPageScript->run->binding:{}", JsonUtil.toJSONString(binding));
        Map result = new HashMap();
        String userPin = null;
        if (binding.hasVariable("pin")){
            userPin = (String) binding.getVariable("pin");
        }
        Long diagId = null;
        FloatingParam floatingParam = JsonUtil.parseObject(JsonUtil.toJSONString(binding.getVariables()), FloatingParam.class);
        if (binding.hasVariable("diagId")){
            String diagIdstr = (String) binding.getVariable("diagId");
            diagId = Long.valueOf(diagIdstr);
        }
        NethpDoctorCombinedDTO doctorCombined = null;
        if (floatingParam.getDoctorId() != null){
            doctorCombined = getDoctorCombined(floatingParam.getDoctorId());
            if (doctorCombined != null && StringUtil.isNotBlank(doctorCombined.getTenantId())){
                floatingParam.setTenantId(doctorCombined.getTenantId());
            }
        }
        DiagInfoDTO diagInfoDTO = null;
        if (diagId != null && diagId >1 && StringUtil.isNotBlank(userPin)){
            diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
            if (diagInfoDTO != null){
                floatingParam.setSource(diagInfoDTO.getSubsystemDiagSource());
                floatingParam.setTenantId(diagInfoDTO.getTenantType());
            }
        }
        if (StringUtil.isNotBlank(floatingParam.getTenantId())){
            JSONObject pennantConfig = pennantService.getPennantConfig(floatingParam);
            if (pennantConfig != null && !pennantConfig.isEmpty()){
                floatingParam.setUserPin(userPin);
                List<PennantInfoDTO> pennantInfoDTOList = pennantService.queryPennantList(floatingParam);
                result.put("pageTitle", pennantConfig.getString("pageTitle"));
                result.put("appTopImg", pennantConfig.getString("appTopImg"));
                result.put("pageTopImg", pennantConfig.getString("pageTopImg"));
                result.put("subtitle", pennantConfig.getString("subtitle"));
                result.put("buttonText", pennantConfig.getString("buttonText"));
                result.put("buttonTextColor", pennantConfig.getString("buttonTextColor"));
                result.put("buttonImg", pennantConfig.getString("buttonImg"));
                result.put("buttonTipText", pennantConfig.getString("buttonTipText"));
                result.put("pennantDescTittle", pennantConfig.getString("pennantDescTittle"));
                result.put("pennantListTittle", pennantConfig.getString("pennantListTittle"));
                result.put("pennantList", pennantInfoDTOList);
                if (!checkEvaluationEnd(diagInfoDTO)){
                    Map evaluationInfo = new HashMap();
                    String str = "老师";
                    if (doctorCombined != null && Integer.valueOf(1).equals(doctorCombined.getProfessionType())){
                        str = "医生";
                    }
                    evaluationInfo.put("label","给"+str+"5星好评");
                    evaluationInfo.put("tip","以上文字内容将同时在"+str+"评价展示");
                    evaluationInfo.put("initEvaluateChecked",true);
                    result.put("evaluationInfo", evaluationInfo);
                }
            }
        }
        return result;
    }

    /**
     * 校验是是否已完成评价
     * @param diagInfoDTO
     * @return
     */
    private boolean checkEvaluationEnd(DiagInfoDTO diagInfoDTO) {
        if (diagInfoDTO == null){
            return true;
        }
        PennantEvaluateQueryParam param = new PennantEvaluateQueryParam();
        param.setDiagId(diagInfoDTO.getPlatformDiagId());
        param.setTenantType(diagInfoDTO.getTenantType());
        PennantEvaluationDTO pennantEvaluationDTO = doctorEvaluationRemoteService.queryShowPennantEvaluateData(param);
        if (pennantEvaluationDTO != null && Integer.valueOf(1).equals(pennantEvaluationDTO.getUserCanEval())){
            return false;
        }
        return true;
    }

    /**
     * 获取医生锦旗配置。
     * 首先从系统中获取医生锦旗的配置信息。
     * 检查是否包含有效时间段。
     * 如果包含有效时间段且当前时间在时间段内，则返回相关的JSON对象。
     * 如果没有匹配的时间段，则返回默认的配置的JSON对象。
     * @param doctorId
     * @return
     */


    private NethpDoctorCombinedDTO getDoctorCombined(Long doctorId) {
        DoctorBatchClientParam param1 = new DoctorBatchClientParam();
        Set<Long> doctorIdSet = new HashSet<>();
        doctorIdSet.add(doctorId);
        // 设置DoctorBatchClientParam对象的doctorIdSet和tenantId属性
        param1.setDoctorIdSet(doctorIdSet);
        param1.setTenantId(FrontConstant.JD_TENANT_TYPE);
        // 从缓存中查询医生列表
        List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = doctorSearchRpc.queryDoctorListFromCache(param1);
        if (nethpDoctorCombinedDTOS!= null && !nethpDoctorCombinedDTOS.isEmpty()){
            NethpDoctorCombinedDTO nethpDoctorCombinedDTO = nethpDoctorCombinedDTOS.get(0);
            if (nethpDoctorCombinedDTO != null){
                return nethpDoctorCombinedDTO;
            }
        }
        return null;
    }
}
