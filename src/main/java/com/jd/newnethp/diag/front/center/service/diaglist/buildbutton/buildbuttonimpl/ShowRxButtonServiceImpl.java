package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.pop.nethp.auditrx.export.dto.DiagListQueryDrugDTO;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表 查看用药（标准处方）
 * author zhangshaodi
 *
 * @date 2023/7/20 15:37
 */
@Slf4j
@Service("showRxButtonService")
public class ShowRxButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"showRx", true);
            if(!buttonSwitch){
                log.info("ShowRxButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
//            QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(paramJsonObj.get("queryDiagListDTO")+"", new TypeReference<QueryDiagListDTO>() {});
            DiagListQueryDrugDTO diagListQueryDrugDTO = rxCenterPatientExportServiceRpc.queryDrugDTOByTenantType(queryDiagListDTO.getUserPin(), queryDiagListDTO.getPlatformDiagId(), queryDiagListDTO.getTenantType());
            if(diagListQueryDrugDTO != null){
                DiagListButtonDTO showRxButton = new DiagListButtonDTO();
                showRxButton.setSort(buttonBaseConfig.getSort());
                showRxButton.setButtonName(buttonBaseConfig.getDesc());
                showRxButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                showRxButton.setDesc(DiagListJumpUrlEnum.VIEW_MEDICATION_URL.getDesc());
                showRxButton.setCode(DiagListJumpUrlEnum.VIEW_MEDICATION_URL.getCode());
                showRxButton.setJumpUrl(diagListQueryDrugDTO.getUrl());
                log.info("ShowRxButtonServiceImpl diagId={},showRxButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(showRxButton));
                diagOrderListItemResult.getDiagListButton().add(showRxButton);
            }
        } catch (Exception e) {
            log.error("ShowRxButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.SHOW_RX_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("ShowRxButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
