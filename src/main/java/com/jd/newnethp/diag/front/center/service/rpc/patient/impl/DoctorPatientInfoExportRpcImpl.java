package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.DoctorPatientInfoExportRpc;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jdh.nethp.doctor.diag.client.mq.dto.PdDiagNumberInfo;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdDiagRelationDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdRelationDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.param.PdDiagRelationEsParam;
import com.jdh.nethp.doctor.diag.client.patientinformation.param.PdRelationEsParam;
import com.jdh.nethp.doctor.diag.client.patientinformation.service.DoctorPatientInfoClient;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 医生患者接口
 *
 * @author ext.menghan
 * @date 2022-08-17 14:24
 */
@Service
public class DoctorPatientInfoExportRpcImpl implements DoctorPatientInfoExportRpc {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private DoctorPatientInfoClient doctorPatientInfoClient;

    /**
     * 根据患者pin模糊查询患者信息
     *
     * @param param
     * @return
     */
    @Override
    public Pagination<PdDiagRelationDTO> queryPdDiagRelationDtoList(PdDiagRelationEsParam param) {
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPdDiagRelationDtoList param:{}", JsonUtil.toJSONString(param));
        JsfResult<Pagination<PdDiagRelationDTO>> paginationJsfResult = doctorPatientInfoClient.queryPdDiagRelationDtoList(ClientUtil.buildNhpClientInfo(null), param);
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPdDiagRelationDtoList paginationJsfResult:{}", JsonUtil.toJSONString(paginationJsfResult));
        if (paginationJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(paginationJsfResult.getCode())) {
            logger.info("DoctorPatientInfoExportRpcImpl-->queryPdDiagRelationDtoList data={}", JsonUtil.toJSONString(paginationJsfResult.getData().getData()));
            return paginationJsfResult.getData();
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "DoctorPatientInfoExportRpcImpl.queryPdDiagRelationDtoList");
    }

    /**
     * 根据医生pin列表查医生问诊患者数
     *
     * @param doctorPins
     * @return
     */
    @Override
    public List<PdDiagNumberInfo> queryPdDiagRelationInfoToGroup(List<String> doctorPins) {
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPdDiagRelationInfoToGroup doctorPin:{}", doctorPins);
        PdDiagRelationEsParam pdDiagRelationEsParam = new PdDiagRelationEsParam();
        pdDiagRelationEsParam.setDoctorPins(doctorPins);
        pdDiagRelationEsParam.setTenantType("JD8888");
        JsfResult<List<PdDiagNumberInfo>> listJsfResult = doctorPatientInfoClient.queryPdDiagRelationInfoToGroup(pdDiagRelationEsParam);
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPdDiagRelationInfoToGroup listJsfResult:{}", JsonUtil.toJSONString(listJsfResult));
        if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
            logger.info("DoctorPatientInfoExportRpcImpl-->queryPdDiagRelationInfoToGroup data={}", JsonUtil.toJSONString(listJsfResult.getData()));
            return listJsfResult.getData();
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "DoctorPatientInfoExportRpcImpl.queryPdDiagRelationInfoToGroup");
    }

    /**
     * 查询全部报道成功的患者数据
     * DiagType = 10001
     *
     * @param doctorPin
     * @return
     */
    @AngelEyeInvoker(description = "查询全部报道成功的患者数据", paraDesc = "医生PIN")
    @Override
    public List<PdRelationDTO> queryPaginationPdRelationDtoAllList(String doctorPin) {
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPaginationPdRelationDtoAllList doctorPin:{}", doctorPin);
        List<PdRelationDTO> result = new ArrayList<>();
        int start = 1;
        Integer page = 100;
        while (true) {
            Pagination<PdRelationDTO> pdRelationDTOPagination = this.queryPaginationPdRelationDtoList(doctorPin, start, page);
            List<PdRelationDTO> data = pdRelationDTOPagination.getData();
            if (CollectionUtil.isEmpty(data)) {
                break;
            }
            start = start + 1;
            result.addAll(data);
        }
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPaginationPdRelationDtoAllList result:{}", result.size());
        return result;
    }

    /**
     * 查询报道成功的患者数据
     * 分页查询
     * ****
     * 查询起始位置 start = 1;
     * 页面大小  page = 100;
     * DiagType = 10001
     *
     * @param doctorPin
     * @return
     */
    @AngelEyeInvoker(description = "查询报道成功的患者数据", paraDesc = "医生PIN#开始#页面大小")
    public Pagination<PdRelationDTO> queryPaginationPdRelationDtoList(String doctorPin, Integer start, Integer page) {
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPaginationPdRelationDtoList doctorPin:{}  start:{}  page:{}", doctorPin, start, page);
        PdRelationEsParam pdRelationEsParam = new PdRelationEsParam();
        //医生pin
        List<String> doctorPins = new ArrayList<>();
        doctorPins.add(doctorPin);
        pdRelationEsParam.setDoctorPins(doctorPins);
        //租户
        pdRelationEsParam.setTenantType("JD8888");
        //问诊类型
        List<Integer> diagTypes = new ArrayList<>();
        diagTypes.add(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
        pdRelationEsParam.setDiagTypes(diagTypes);
        // 分页入参
        pdRelationEsParam.setStartIndex(start);
        pdRelationEsParam.setPageSize(page);

        JsfResult<Pagination<PdRelationDTO>> paginationJsfResult = doctorPatientInfoClient.queryPaginationPdRelationDtoList(ClientUtil.buildNhpClientInfo(null), pdRelationEsParam);
        logger.info("DoctorPatientInfoExportRpcImpl-->queryPaginationPdRelationDtoList pdRelationEsParam=:{} listJsfResult:{}", JsonUtil.toJSONStringWithDateFormat(pdRelationEsParam), JsonUtil.toJSONString(paginationJsfResult));
        if (paginationJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(paginationJsfResult.getCode())) {
            Pagination<PdRelationDTO> data = paginationJsfResult.getData();
            logger.info("DoctorPatientInfoExportRpcImpl-->queryPaginationPdRelationDtoList data={}", JsonUtil.toJSONStringWithDateFormat(data));
            return data;
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "DoctorPatientInfoExportRpcImpl.queryPaginationPdRelationDtoList");
    }

}
