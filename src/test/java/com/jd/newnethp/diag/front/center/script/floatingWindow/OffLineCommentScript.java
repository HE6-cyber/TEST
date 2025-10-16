package com.jd.newnethp.diag.front.center.script.floatingWindow;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorEvaluationDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.EvaluationDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.evaluate.client.dto.*;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Author liliting1
 * @Date 2024/11/20
 * @Description:
 * @Version 1.0
 */
@Deprecated
public class OffLineCommentScript extends SingletonScript {

    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private VegaService vegaService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("paramMap") ) {
            logger.error("OffLineCommentScript param is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String,Object> paramMap = (Map<String, Object>) binding.getVariable("paramMap");
        String genericParam = paramMap.get("genericParam").toString();
        if (StringUtil.hasBlank(genericParam)) {
            logger.error("OffLineCommentScript->run genericParam is blank");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        String userPin = null;
        if (paramMap.containsKey("pin")) {
            userPin = (String)paramMap.get("pin");
        }
        logger.info("new logic genericParam val={}", JsonUtil.toJSONString(genericParam));
        Map<String, Object> genericParamMap = JsonUtil.parseObject(genericParam, Map.class);
        List<Map<String, Object>> queryParamList = (List<Map<String, Object>>) genericParamMap.get("queryParam");
        if (CollectionUtils.isEmpty(queryParamList)) {
            logger.error("new logic queryParamList is null");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        logger.info("new logic queryParam val={}", JsonUtil.toJSONString(queryParamList.get(0)));
        if (MapUtils.isEmpty(queryParamList.get(0))) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Long doctorId = null;
        doctorId = Objects.nonNull(queryParamList.get(0).get("doctorId")) ? Long.valueOf(queryParamList.get(0).get("doctorId").toString()) : null;
        DoctorEvaluationClientParam param = new DoctorEvaluationClientParam();
        param.setDoctorId(doctorId);
        if (Objects.nonNull(queryParamList.get(0).get("diseases"))) {
            Set<String> diseaseSet = new HashSet<>((List<String>) queryParamList.get(0).get("diseases"));
            param.setDiseases(diseaseSet);
        }

        param.setPageNo(Objects.nonNull(queryParamList.get(0).get("pageNo")) ? (Integer) queryParamList.get(0).get("pageNo") : null);
        param.setTenantId(Objects.nonNull(queryParamList.get(0).get("tenantId")) ? (String) queryParamList.get(0).get("tenantId") : null);
        param.setPageSize(Objects.nonNull(queryParamList.get(0).get("pageSize")) ? (Integer) queryParamList.get(0).get("pageSize") : null);
        param.setSortType(Objects.nonNull(queryParamList.get(0).get("sortType")) ? (Integer) queryParamList.get(0).get("sortType") : null);
        param.setChannelId(Objects.nonNull(queryParamList.get(0).get("channelId")) ? (Integer) queryParamList.get(0).get("channelId") : 2);
        DoctorEvaluaionBOClientDTO evaluaionBOClientDTO = doctorEvaluationRemoteService.getEvaluation(param);
        logger.info("OffLineCommentScript->evaluaionBOClientDTOList val={}", JSON.toJSONString(evaluaionBOClientDTO));
        DoctorEvaluationDTO doctorEvaluationDTO = new DoctorEvaluationDTO();
        if (Objects.isNull(evaluaionBOClientDTO) || Objects.isNull(evaluaionBOClientDTO.getPagination())
                || Objects.isNull(evaluaionBOClientDTO.getPagination().getData())){
            logger.info("OffLineCommentScript->evaluationClientDTOS is null!");
        }else {
            // 通过fass补充返回数据
            Map queryParam = new HashMap();
            queryParam.put("pageNo",queryParamList.get(0).get("pageNo"));
            queryParam.put("pageSize",queryParamList.get(0).get("pageSize"));
            Map scriptParamMap = new HashMap();
            scriptParamMap.put("queryParam",queryParam);
            scriptParamMap.put("doctorId",doctorId);
            convert2DoctorEvaluation(evaluaionBOClientDTO,doctorEvaluationDTO);
            scriptParamMap.put("doctorEvaluationDTO",doctorEvaluationDTO);
            vegaService.executeScript("CommentFloorServiceFassImpl", scriptParamMap);
        }
        buildBottomButton(doctorEvaluationDTO,param,userPin);
        return doctorEvaluationDTO;
    }

    private void buildBottomButton(DoctorEvaluationDTO doctorEvaluationDTO,DoctorEvaluationClientParam clientParam,String pin) {
        //如有线上待评价问诊单，且用户未线下评价过该医生，则显示评价医生弹窗
        EvaluationPatientClientParam param = new EvaluationPatientClientParam();
        param.setDoctorId(clientParam.getDoctorId());
        param.setUserPin(pin);
        param.setTenantId(TenantTypeEnum.JD_JD.getCode());
        DoctorEvaluationClientDTO doctorEvaluationClientDTO = doctorEvaluationRemoteService.queryEvaluationByPatientInfo(param);
        Map<String, Object> extendData = doctorEvaluationDTO.getExtendData();
        if (Objects.nonNull(doctorEvaluationClientDTO) ){
            logger.info("OffLineCommentScript#buildBottomButton->已经线下评价过患者");
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(clientParam.getDoctorId());
            NhpClientInfo nhpClientInfo = new NhpClientInfo();
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);
            String professionTypeName = doctorBaseInfoClientDTO.getProfessionTypeName();
            extendData.put("bottomButtonText","向"+doctorBaseInfoClientDTO.getDocName()+professionTypeName+"咨询");
            //是否线下评价过患者  true评价过
            extendData.put("isOffLineEvaluation",true);
            return ;
        }
        extendData.put("isOffLineEvaluation",false);
        extendData.put("bottomButtonText","给医生写门诊评价");
        extendData.put("activityIcon","https://img14.360buyimg.com/imagetools/jfs/t1/179775/3/53597/10647/674eb9b3Fb02b6d74/e14774a45ad92d09.png");
        extendData.put("activityName","送京豆");
        extendData.put("isShowActivity",false);
    }

    /**
     * 转换成DoctorEvaluation，并返回订单id
     *
     * @param evaluationBOClientDTO
     * @param evaluationDTO
     * @return
     */
    private List<Long> convert2DoctorEvaluation(DoctorEvaluaionBOClientDTO evaluationBOClientDTO, DoctorEvaluationDTO evaluationDTO) {
        List<Long> orderIdList = new ArrayList<>();
        BeanUtils.copyProperties(evaluationBOClientDTO, evaluationDTO);
        List<DoctorEvaluationClientDTO> evaluationClientDTOS = evaluationBOClientDTO.getPagination().getData();
        logger.info("OffLineCommentScript-evaluationClientDTOS val={}",JSON.toJSONString(evaluationClientDTOS));
        List<EvaluationDTO> evaluationDTOList =new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (DoctorEvaluationClientDTO item : evaluationClientDTOS) {
            EvaluationDTO target=new EvaluationDTO();
            BeanUtils.copyProperties(item, target);
            if (item.getCreated() != null) {
                target.setCreatedStr(sdf.format(item.getCreated()));
            }

            Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "remove_field_switch", true);
            if (flag) {
                // 修复信息安全漏洞，去除敏感数据返回
                target.setDisease(null);
                target.setDiseaseDescription(null);
                target.setUserPin(null);
            }

            logger.info("OffLineCommentScript->convert2DoctorEvaluation,target val={}",JSON.toJSONString(target));
            evaluationDTOList.add(target);
        }
        evaluationDTO.setEvaluationDTOList(evaluationDTOList);

        Pagination<DoctorEvaluationClientDTO> pagination = evaluationBOClientDTO.getPagination();
        if (pagination == null || CollectionUtils.isEmpty(pagination.getData())) {
            return orderIdList;
        }
        //List<DoctorEvaluationClientDTO> doctorEvaluationClientDTOList = pagination.getData();
        //List<EvaluationDTO> DoctorEvaluationClientDTOList = new ArrayList<>();
        //BeanUtils.copyProperties(doctorEvaluationClientDTOList, DoctorEvaluationClientDTOList);
        //evaluationDTO.setEvaluationDTOList(DoctorEvaluationClientDTOList);
        List<DiseaseLabelClientDTO> diseaseLabels = evaluationBOClientDTO.getDiseaseLabels();
        boolean complianceSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.COMPLIANCE_SWITCH , false);
        if (complianceSwitch) {
            for (DiseaseLabelClientDTO diseaseLabel : diseaseLabels) {
                diseaseLabel.setCount(null);
                evaluationDTO.setDefaultPositiveCount(null);
            }
        }
        evaluationDTO.setDiseaseLabels(diseaseLabels);
        for (EvaluationDTO ett : evaluationDTO.getEvaluationDTOList()) {
            if (ett.getDiagOrderId() == null) {
                continue;
            }
            orderIdList.add(ett.getDiagOrderId());
        }
        logger.info("evaluationDTO val={}",JSON.toJSONString(evaluationDTO));

        return orderIdList;
    }





}
