package com.jd.newnethp.diag.front.center.script.screen;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.ButtonInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.ScreenRecordInfoDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenRecordInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Classname ScreenRecordButtonBuildVega
 * @Description 检测工具-检测记录列表-按钮构建
 * @Date 2023/8/20 6:14 下午
 * @Created by xuheng
 */
public class ScreenRecordButtonBuildVega extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenRecordButtonBuildVega-->inter");
        try {
            if (!binding.hasVariable("sourceCollect") || !binding.hasVariable("tagCollect")) {
                return null;
            }
            Object sourceCollectObj = binding.getVariable("sourceCollect");
            Object tagCollectObj = binding.getVariable("tagCollect");

            List<ScreenRecordInfo> sourceCollect = (List<ScreenRecordInfo>) sourceCollectObj;
            List<ScreenRecordInfoDTO> tagCollect = (List<ScreenRecordInfoDTO>) tagCollectObj;

            Map<Long, ScreenRecordInfo> sourceMap = sourceCollect.stream().collect(Collectors.toMap(ScreenRecordInfo::getScreenRecordId, Function.identity(), (key1, key2) -> key2));

            for (ScreenRecordInfoDTO screenRecordInfoDTO : tagCollect) {
                ScreenRecordInfo screenRecordInfo = sourceMap.get(screenRecordInfoDTO.getScreenRecordId());
                screenRecordInfoDTO.setButtonInfoDTOList(buildButton(screenRecordInfo));
            }

        } catch (Exception e) {
            logger.error("ScreenRecordButtonBuildVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENRECORDBUTTONBUILDVEGA_ERROR, String.format("ScreenRecordButtonBuildVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    private List<ButtonInfoDTO> buildButton(ScreenRecordInfo screenRecordInfo) {
        List<ButtonInfoDTO> list = new ArrayList<>();
        ButtonInfoDTO dto = buildLookReportButton(screenRecordInfo);
        if (dto != null){
            list.add(dto);
        }
        return list;
    }

    private ButtonInfoDTO buildLookReportButton(ScreenRecordInfo screenRecordInfo) {
        ButtonInfoDTO dto = new ButtonInfoDTO();
        dto.setName("查看报告");
        dto.setJumpUrl("https://im.healthjd.com/chat/robot?screenItemId="+screenRecordInfo.getScreenItemId()+"&screenRecordId="+screenRecordInfo.getScreenRecordId());
        dto.setType(3);
        dto.setStatus(1);
        dto.setJumpType(1);
        return dto;
    }


}
