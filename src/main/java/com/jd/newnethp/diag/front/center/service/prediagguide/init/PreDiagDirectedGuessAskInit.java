package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.export.dto.DiagDiseaseDescDTO;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PatientDiagInfoService;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting2
 * @Date 2024/9/10 16:47
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.init
 * @ClassName: PreDiagDirectedGuessAskInit
 * @Description: 查询定向问诊猜你想问
 * @Version 1.0
 */
@Component
public class PreDiagDirectedGuessAskInit extends AbstractPreDiagGuideCodeInitComponent {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagDirectedGuessAskInit.class);

    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Resource
    private PatientDiagInfoService patientDiagInfoService;


    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        Object doctorIdObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_ID, Object.class);
        if (Objects.isNull(doctorIdObj)){
            return null;
        }
        Object querySentence = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.QUERY_SENTENCE, Object.class);
        Object diagId = preDiagGuideBaseParam.findParamVal("diagId",Object.class);
        DoctorBaseInfoClientDTO doctorBaseDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO, DoctorBaseInfoClientDTO.class);
        if (doctorBaseDTO == null){
            return null;
        }
        String sceneCode = "jdhGuessAsk";
        String userPin = preDiagGuideBaseParam.getUserPin();

        Map<String, Object> paramMap  = new HashMap<>();
        int pageNo = 1;
        int pageSize = 15;
        paramMap.put("pageNo",pageNo);
        paramMap.put("pageSize",pageSize);
        paramMap.put("pin",userPin);
        //"disease": "腹泻",
        if (Objects.nonNull(diagId)){
            DiagInfoDTO diagInfoDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO, DiagInfoDTO.class);
            if(Objects.isNull(diagInfoDTO)){
                paramMap.put("disease",diagInfoDTO.getDiseaseDesc());
            }
        }
        paramMap.put("scene",preDiagGuideBaseParam.getScene());
        if (querySentence != null){
            paramMap.put("querySentence",querySentence.toString());
        }
        paramMap.put("docId",doctorIdObj.toString());
        paramMap.put("docName",doctorBaseDTO.getDocName());
        paramMap.put("docGoodAt",doctorBaseDTO.getDocGoodAt());
        paramMap.put("departId",doctorBaseDTO.getDepartId().toString());
        paramMap.put("departName",doctorBaseDTO.getDepartName());
        paramMap.put("secondDepartId",doctorBaseDTO.getSecondDepartId().toString());
        paramMap.put("secondDepartName",doctorBaseDTO.getSecondDepartName());
        paramMap.put("hospitalId",doctorBaseDTO.getHospitalId().toString());
        paramMap.put("hospitalName",doctorBaseDTO.getHospitalName());
        Map<String, Object> search = unifiedSearchPortalExportRpc.search(sceneCode, paramMap);
        if (search != null && !search.isEmpty() ){
            if (search.get("searchList") != null){
                List searchList = (List)search.get("searchList");
                if (CollectionUtils.isNotEmpty(searchList)){
                    context.put(PreDiagGuideConstant.DIRECTED_DIAG_AI_GUESSASK,true);
                    return context;
                }
            }
        }

        QueryPatientDiagParam queryPatientDiagParam = new QueryPatientDiagParam();
        queryPatientDiagParam.setUserPin(userPin);
        queryPatientDiagParam.setPatientId(preDiagGuideBaseParam.findParamVal("patientId",Long.class));
        queryPatientDiagParam.setType(preDiagGuideBaseParam.findParamVal("type",Integer.class) == null ? 1 : preDiagGuideBaseParam.findParamVal("type",Integer.class));
        //"extraParams":{"tenantType":"JD8888","doctorId":413515712271},"type":1},
        if (Objects.nonNull(doctorIdObj)){
            Map map = new HashMap();
            map.put("doctorId",Long.valueOf(doctorIdObj.toString()));
            //map.put("tenantType","JD8888");
            queryPatientDiagParam.setExtraParams(map);
        }
        List<DiagDiseaseDescDTO> diagDiseaseDescDTOS = patientDiagInfoService.queryDiagDiseaseDescList(queryPatientDiagParam);
        if (CollectionUtils.isNotEmpty(diagDiseaseDescDTOS)){
            context.put(PreDiagGuideConstant.DIRECTED_DIAG_AI_GUESSASK,true);
            return context;
        }
        return context;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DIRECTED_DIAG_GUESSASK_QUERY;
    }


}
