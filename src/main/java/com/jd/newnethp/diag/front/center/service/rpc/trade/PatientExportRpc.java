package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.trade.center.identify.export.param.DelInquiryHisParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryGlobalDiagParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.wmplogin.tools.util;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;

/**  从交易获取患者提单等信息
 * @Description:
 * @Author liliting1
 * @Date 2022/10/21 11:28 上午
 */
public interface PatientExportRpc {


   /**
    * 获得历史问诊信息
    * @param queryPatientDiagParam
    * @return
    */
   List<Map<String, Object>> queryDiagInfoList(QueryPatientDiagParam queryPatientDiagParam);

   /**
    * 删除历史问诊
    * @param delInquiryHisParam 删除历史问诊参数
    * @return
    */
   Boolean deleteInquiryHistory(DelInquiryHisParam delInquiryHisParam);


}
