package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.componentexpend;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ComponentExtendOrderService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

public abstract class AbstractComponentExtendOrderServiceImpl implements ComponentExtendOrderService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Override
    public void execute(ProDiagGuideContext proDiagGuideContext, QueryEsListParam queryEsListParam, JSONObject config) {
        getQueryEsListParam(proDiagGuideContext,queryEsListParam,config);
        Pagination<QueryDiagListDTO> queryDiagListDTOPagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
        if(queryDiagListDTOPagination != null && CollectionUtil.isNotEmpty(queryDiagListDTOPagination.getData())){
            doing(proDiagGuideContext,queryDiagListDTOPagination.getData(),config);
        }
    }

    protected void getQueryEsListParam(ProDiagGuideContext proDiagGuideContext, QueryEsListParam queryEsListParam, JSONObject config){
    }

    protected abstract void doing(ProDiagGuideContext proDiagGuideContext,List<QueryDiagListDTO> queryDiagListDTOS,JSONObject config);
}
