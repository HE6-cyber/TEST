package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlKeyEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表 查看用药（包含用药建议）
 * author zhangshaodi
 *
 * @date 2023/7/20 15:13
 */
@Slf4j
@Service("showSuggestedButtonService")
public class ShowSuggestedButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try{
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"showSuggested", true);
            if(!buttonSwitch){
                log.info("ShowSuggestedButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO)paramJsonObj.get("queryDiagListDTO");
            Long venderId = queryDiagListDTO.getVenderId();
            if(VenderIdEnum.JINGDONG.getId().equals(venderId)){
                //查看用药
                String viewMedicationNewUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.VIEW_MEDICATION_NEW_URL.getKey()),
                        paramJsonObj.toJSONString());

                DiagListButtonDTO showSuggestedButton = new DiagListButtonDTO();
                showSuggestedButton.setSort(buttonBaseConfig.getSort());
                showSuggestedButton.setButtonName(buttonBaseConfig.getDesc());
                showSuggestedButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                showSuggestedButton.setDesc(DiagListJumpUrlEnum.VIEW_MEDICATION_URL.getDesc());
                showSuggestedButton.setCode(DiagListJumpUrlEnum.VIEW_MEDICATION_URL.getCode());
                showSuggestedButton.setJumpUrl(viewMedicationNewUrl);
                buildButtonParam.getDiagOrderListItemResult().getDiagListButton().add(showSuggestedButton);
            }
        }catch (Exception e){
            log.error("ShowSuggestedButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.SHOW_SUGGESTED_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("ShowSuggestedButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
