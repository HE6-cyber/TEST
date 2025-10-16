package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.b2c.base.export.domain.Pagination
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.apache.commons.lang.math.NumberUtils
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 获取历史咨询信息
 * @author zhangyafeng1
 * @date 2023-10-10 14:25
 */
class FrontFassGetHistoricalConsultationScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetHistoricalConsultationScript.class);

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    Object run(Binding binding) {
        Map resultMap = new HashMap();

        logger.info("FrontFassGetHistoricalConsultationScript->run,binding:{}", JsonUtil.toJSONString(binding));
//        // 从参数取得租户
//        String tenantId = binding.getVariable("tenantId") as String;

        String userPin = binding.getVariable("pin") as String;
        if (StringUtil.isBlank(userPin)) {
            resultMap.put("historicalConsultationFlag", "notHaveHistoricalConsultation");
            return resultMap;
        }

        // 历史咨询标志，默认为无历史咨询
        String historicalConsultationFlag = "notHaveHistoricalConsultation";
        // 先查483和504进行中的历史咨询问诊单
        QueryEsListParam param = buildParam(userPin);
        QueryDiagListDTO dto = queryDiag(param);
        if (Objects.nonNull(dto)) {
            // 历史咨询标志，置为有进行中历史咨询
            historicalConsultationFlag = "haveHistoricalConsultation";
        }

        resultMap.put("historicalConsultationFlag", historicalConsultationFlag);

        if (Objects.nonNull(dto)) {
            // 查到历史咨询问诊单，继续查询咨询师数据
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(dto.getTenantType());
            Long doctorId = Objects.nonNull(dto.getReceptionDoctorId()) ? dto.getReceptionDoctorId() : dto.getDoctorId();
            doctorDetailClientParam.setDoctorId(doctorId);
            DoctorInfoDetailClientDTO doctorDto = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            // status == 0代表医生已注销
            if (Objects.nonNull(doctorDto) && Objects.equals(doctorDto.getStatus(), NumberUtils.INTEGER_ONE)) {
                // 查到了咨询师，构造数据，返回给前端
                resultMap.put("doctorId", dto.getReceptionDoctorId());
                resultMap.put("doctorTenantId", dto.getTenantType());
            } else {
                // 如果查不到医生或医生已注销，将历史咨询标志置为无历史咨询
                resultMap.put("historicalConsultationFlag", "notHaveHistoricalConsultation");
            }
        }
        return resultMap;
    }

    private QueryDiagListDTO queryDiag(QueryEsListParam param) {
        // 查询问诊单
        Pagination<QueryDiagListDTO> pagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(param);
        if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getData())) {
            return pagination.getData().get(0);
        }
        return null;
    }

    /**
     * 构造参数
     * @param userPin
     * @param diagnoseStatus
     * @return
     */
    private QueryEsListParam buildParam(String userPin) {
        QueryEsListParam param = new QueryEsListParam();
        param.setUserPin(userPin);
        // 问诊单场景值
        List<Integer> businessSceneList = new ArrayList<>();
        businessSceneList.add(483);
        businessSceneList.add(504);
        param.setBusinessScene(businessSceneList);
        // 问诊单状态
        List<Integer> diagnoseStatus = new ArrayList<>();
        // 医生已接诊
        diagnoseStatus.add(2);
        // 医生已确认
        diagnoseStatus.add(15);
        // 问诊完成
        diagnoseStatus.add(11);
        param.setDiagnoseStatus(diagnoseStatus);
        // 问诊单取消状态
        List<Integer> cancelStatus = new ArrayList<>();
        cancelStatus.add(0);
        param.setCancelStatus(cancelStatus);
        // 问诊单支付状态
        List<Integer> payStatus = new ArrayList<>();
        payStatus.add(82);
        param.setPayStatus(payStatus);
        param.setPageIndex(1);
        param.setPageSize(1);

        return param;
    }

}
