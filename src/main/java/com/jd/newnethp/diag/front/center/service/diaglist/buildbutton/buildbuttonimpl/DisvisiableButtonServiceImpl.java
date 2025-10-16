package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表设置隐私按钮
 * author zhangshaodi
 *
 * @date 2023/7/21 17:08
 */
@Slf4j
@Service("disvisiableButtonService")
public class DisvisiableButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"disvisiable", true);
            if(!buttonSwitch){
                log.info("DisvisiableButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            DiagListButtonDTO disvisiableButton = new DiagListButtonDTO();
            disvisiableButton.setSort(buttonBaseConfig.getSort());
            disvisiableButton.setButtonName(buttonBaseConfig.getDesc());
            disvisiableButton.setType(DiagListButtonTypeEnum.FRONT_LOGIC.getType());
            disvisiableButton.setDesc(buttonBaseConfig.getDesc());
            disvisiableButton.setCode(buttonBaseConfig.getCode());
            buildButtonParam.getDiagOrderListItemResult().getDiagListButton().add(disvisiableButton);
        } catch (Exception e) {
            log.error("DisvisiableButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DIS_VISIABLE_BUTTON_SERVICE_BUTTON_ERROR, String.format("DisvisiableButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
