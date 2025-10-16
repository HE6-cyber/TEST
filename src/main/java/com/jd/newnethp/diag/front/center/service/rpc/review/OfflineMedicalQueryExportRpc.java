package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalRecordsDTO;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryDiseaseListParam;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryEsListParam;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryListParam;

import java.util.List;
import java.util.Map;

/**
 * 线下就诊查询
 *
 * @author zhaobaolin1
 * @date 2022-03-28 3:48 PM
 **/
public interface OfflineMedicalQueryExportRpc {

    /**
     * 查询线下记录
     * @param param
     * @return
     */
    Pagination<OfflineMedicalRecordsDTO> queryOfflineMedicalRecordsPageList(OfflineMedicalQueryEsListParam param);

    /**
     * 根据id查询数据
     * @param recordsId
     * @return
     */
    OfflineMedicalRecordsDTO queryById(Long recordsId);

    /**
     * 查询线下就诊记录疾病标签
     * @param param
     * @return
     */
    Map<Long, List<OfflineMedicalRecordsDTO>> queryDiseaseListByPatientIdList(OfflineMedicalQueryDiseaseListParam param);

    /**
     * 查询符合条件的数据
     * @param param
     * @return
     */
    List<OfflineMedicalRecordsDTO> queryOfflineMedicalRecordsList(OfflineMedicalQueryListParam param);
}
