package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.DiagInfoParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.MedicineInfoParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.PatientInfoParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.PredictReceptionTimeParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component("proDiagTimePredictInit")
public class ProDiagTimePredictInitImpl implements ProDiagInitParam {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Long waitTime = 30L;
        DiagInfoDTO diagInfoDTO = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO,DiagInfoDTO.class);
        InnerBusinessData innerBusinessData = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INNER_BUSINESS_DATA_INFO,InnerBusinessData.class);
        JSONObject businessDataJson = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_BUSINESS_DATA_INFO,JSONObject.class);
        Date created = diagInfoDTO.getCreated();
        Date now = new Date();
        long subTime = (now.getTime()-created.getTime())/1000;
        try{
            PredictReceptionTimeParam param = new PredictReceptionTimeParam();
            DiagInfoParam diagInfoParam = new DiagInfoParam();
            diagInfoParam.setDiagId(String.valueOf(diagInfoDTO.getPlatformDiagId()));
            diagInfoParam.setOrderId(String.valueOf(diagInfoDTO.getOrderId()));
            diagInfoParam.setDiagType(String.valueOf(diagInfoDTO.getDiagType()));
            diagInfoParam.setBusinessScene(String.valueOf(innerBusinessData.getBusinessScene()));
            diagInfoParam.setFirstDepartmentId(diagInfoDTO.getFirstDepartmentCode());
            diagInfoParam.setSecondDepartmentId(diagInfoDTO.getSecondDepartmentCode());
            param.setDiagInfoParam(diagInfoParam);
            List<MedicineInfoParam> medicineInfoParams = Lists.newArrayList();
            JSONArray drugSkuInfos = businessDataJson.getJSONArray("drugSkuInfos");
            for(int i = 0;i<drugSkuInfos.size();i++){
                Object sku = drugSkuInfos.getJSONObject(i).get("skuId");
                if(Objects.nonNull(sku)){
                    MedicineInfoParam medicineInfoParam = new MedicineInfoParam();
                    medicineInfoParam.setSku(String.valueOf(sku));
                    medicineInfoParams.add(medicineInfoParam);
                }
            }
            param.setMedicineInfoParams(medicineInfoParams);
            PatientInfoParam patientInfoParam = new PatientInfoParam();
            patientInfoParam.setUserPin(proDiagGuideContext.getUserPin());
            param.setPatientInfoParam(patientInfoParam);
            waitTime = algorithmServiceRpc.predictReceptionTime(param);
            if(waitTime == null){
                String time = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ALGORITHM_WAIT_REPLAY_TIME,"30");
                if(StringUtil.isNotBlank(time)){
                    waitTime = Long.valueOf(time);
                }else{
                    waitTime = 30L;
                }
            }
        }catch (Exception e){
            waitTime = 30L;
            logger.info("ProDiagTimePredictInitImpl-->initParam error",e);
        }
        long finalWaitTime = waitTime-subTime;
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_WAIT_REPLAY_TIME,finalWaitTime > 0 ? finalWaitTime : 0);
    }
}
