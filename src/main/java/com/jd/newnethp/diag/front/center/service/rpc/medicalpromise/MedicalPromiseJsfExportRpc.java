package com.jd.newnethp.diag.front.center.service.rpc.medicalpromise;

import com.jdh.o2oservice.export.medicalpromise.dto.MedicalPromiseDTO;
import com.jdh.o2oservice.export.medicalpromise.query.MedicalPromiseRequest;
import com.jdh.o2oservice.export.report.dto.MedicalReportSummaryDTO;
import com.jdh.o2oservice.export.report.query.OuterOrderRequest;

/**
 * @author xuheng
 * @Classname MedicalPromiseJsfExportRpc
 * @Description 查询检测单信息
 * @Date 2024/12/2 下午9:14
 */
public interface MedicalPromiseJsfExportRpc {

    /**
     * 根据检测单ID查询检测单信息
     * @param medicalPromiseRequest
     * @return
     */
    MedicalPromiseDTO queryMedicalPromise(MedicalPromiseRequest medicalPromiseRequest);


    /**
     * 根据检测单 ID查询报告pin+pid下所有报告
     * @param outerOrderRequest
     * @return
     */
    MedicalReportSummaryDTO queryListByMedPromiseId(OuterOrderRequest outerOrderRequest);
}
