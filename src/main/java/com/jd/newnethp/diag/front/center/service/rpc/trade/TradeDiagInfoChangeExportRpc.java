package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.export.core.param.diagprocess.AddDiseaseDescParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagSupplyInfoParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.UpdatePatientParam;

/**
 * 交易问诊单信息变更接口
 *
 * @author chenweixu3
 */
public interface TradeDiagInfoChangeExportRpc {

    Boolean updatePatient(UpdatePatientParam updatePatientParam);

    /**
     * 提交补充资料接口
     *
     * @param addDiseaseDescParam
     * @return
     */
    Boolean addDiseaseDesc(AddDiseaseDescParam addDiseaseDescParam);


    /**
     * 更新资料
     * @param diagSupplyInfoParam
     * @return
     */
    Boolean updateDiagSupplyInfo(DiagSupplyInfoParam diagSupplyInfoParam);
}