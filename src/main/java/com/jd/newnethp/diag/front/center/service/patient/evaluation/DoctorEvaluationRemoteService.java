package com.jd.newnethp.diag.front.center.service.patient.evaluation;

import com.jd.med.service.data.center.c.export.disease.dto.DoctorDiseaseTagStatsDTO;
import com.jd.med.service.data.center.c.export.disease.param.DoctorDiseaseTagStatsParam;
import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluaionBODTO;
import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluationQueryDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorEvaluationDTO;
import com.jdh.nethp.evaluate.client.dto.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interface DoctorEvaluationRemoteService
 *
 * @author jinxin25
 * @date 2019-12-11
 */
public interface DoctorEvaluationRemoteService {

    /**
     * Method getEvaluation
     *
     * @param queryDTO of type DoctorEvaluationQueryDTO
     * @return DoctorEvaluaionBODTO
     */
    DoctorEvaluaionBODTO getEvaluation(DoctorEvaluationQueryDTO queryDTO);

    /**
     * Method getEvaluationLimit
     *
     * @param tenantIds of type List<String>
     * @param doctorId of type Long
     * @param limitCount of type int
     * @return DoctorEvaluaionBODTO
     */
    DoctorEvaluaionBODTO getEvaluationLimit(List<String> tenantIds, Long doctorId, int limitCount);

    /**
     * Method getEvaluationDoctorOwn
     *
     * @param tenantIds of type List<String>
     * @param doctorId of type Long
     * @param pageNo of type int
     * @param pageSize of type int
     * @return DoctorEvaluaionBODTO
     */
    DoctorEvaluaionBODTO getEvaluationDoctorOwn(List<String> tenantIds, Long doctorId, int pageNo, int pageSize);

    /**
     * 患者查看医生评价信息
     * 当前用于医生列表疾病评论标签展示使用
     *
     * @param doctorId 医生id
     * @param pageSize 查询条数
     * @return 评价信息
     */
    DoctorEvaluaionBODTO getEvaluationLimit(Long doctorId, int pageSize);
    /**
     * 根据医生ID批量查询好评率
     * @param doctorIdList
     * @return
     */
    HashMap<Long, Double> getPositiveByDoctorIds(List<Long> doctorIdList);

    /**
     * 注意！该方法已经废弃，如有相关需求请使用以下方法
     * queryDoctorDiseaseTagStats
     * 查询医生评价标签
     * @param doctorDiseaseLabelParams
     * @return
     */
    @Deprecated
    List<DoctorDiseaseLabelClientDTO> queryDoctorDiseaseLabel(List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams);

    /**
     * 根据订单id集合查询医生评价
     * @param param
     * @return
     */
    List<DoctorEvaluationDTO> getDoctorEvaluationByOrderIds(EvaluationDiagClientParam param);

    /**
     * 获取最新的30条好评（根据租户查）
     * @param userPin
     * @param tenantId 租户
     * @return
     */
    List<SimpleEvaluationDTO> getLast30GoodEvaluation(String userPin,String tenantId);


    /**
     * 注意！该方法已经废弃，如有相关需求请使用以下方法
     * queryDoctorDiseaseTagStatsMap
     * 查询医生评价标签
     * @param doctorDiseaseLabelParams
     * @return
     */
    @Deprecated
    Map<Long,DoctorDiseaseLabelClientDTO> queryDoctorDiseaseLabelMap(List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams);

    /**
     * 医生好评率列表
     * @param param
     * @return
     */
    List<GoodEvaluationDoctorDTO> getLast3MonthGoodEvaluation(GoodEvaluationParam param);

    /**
     * 获取医生评价
     * @param param
     * @return
     */
    DoctorEvaluaionBOClientDTO getEvaluation(DoctorEvaluationClientParam param);

    /**
     * 查询锦旗评价信息
     * @param param
     * @return
     */
    PennantEvaluationDTO queryShowPennantEvaluateData(PennantEvaluateQueryParam param);

    /**
     * 根据患者pid查询线下评价
     * @param evaluationPatientClientParam
     * @return
     */
    DoctorEvaluationClientDTO queryEvaluationByPatientInfo(EvaluationPatientClientParam evaluationPatientClientParam);

    /**
     * 获取医生切量结果
     * @param param
     * @return
     */
    EvaluationWhiteDTO checkEvaluateWhitelist(EvaluationWhiteParam param);

    /**
     * 查询疾病标签
     * @param param
     * @return
     */
    List<DoctorDiseaseTagStatsDTO> queryDoctorDiseaseTagStats(DoctorDiseaseTagStatsParam param);

    /**
     * 查询疾病标签
     * @param param
     * @return
     */
    Map<Long,DoctorDiseaseTagStatsDTO> queryDoctorDiseaseTagStatsMap(DoctorDiseaseTagStatsParam param);

}
