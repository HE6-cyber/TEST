package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 查询指定订单
 *
 * @author 张凯
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportDoctorPatientDiagInit")
public class PageSupportDoctorPatientDiagInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportDoctorPatientDiagInitServiceImpl.class);

    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private PageSupportHandle pageSupportHandle;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        JSONObject doctorPatientDiag = pageSupportHandle.getDoctorPatientDiagComponent("doctorPatientDiag");
        if(MapUtils.isEmpty(doctorPatientDiag)){
            return;
        }
        String pageId = pageSupportContext.getPageId();
        if(!doctorPatientDiag.containsKey(pageId)){
            return;
        }
        try{
            String jslt = doctorPatientDiag.getString(pageId);
            String result = JSLTUtil.jsonAdapt(jslt,jslt, JsonUtil.toJSONString(pageSupportContext.getContextParam()),true);
            List<Long> diagIds = doctorPatientExportRpc.queryDiagIdList(JsonUtil.parseObject(result, QueryDoctorPatientDiagParam.class));
            if(CollectionUtil.isNotEmpty(diagIds)){
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DOCTOR_PATIENT_DIAG_ID_LIST,diagIds);
            }
        }catch (Exception e){
            // TODO zhangkai
        }
    }
}
