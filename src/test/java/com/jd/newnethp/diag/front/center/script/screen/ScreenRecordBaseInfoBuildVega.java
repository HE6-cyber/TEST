package com.jd.newnethp.diag.front.center.script.screen;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.ScreenRecordInfoDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenRecordInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Classname ScreenRecordBaseInfoBuildVega
 * @Description 检测工具-检测记录列表-基础信息构建
 * @Date 2023/8/30 6:14 下午
 * @Created by xuheng
 */
public class ScreenRecordBaseInfoBuildVega extends SingletonScript {

    private static Map<String,String> matchedIconMap = new HashMap();
    static {
        matchedIconMap.put("高","https://img12.360buyimg.com/imagetools/jfs/t1/192944/10/39768/44489/65212b8fF0937a1f1/25db76735cdcb6e2.png");
        matchedIconMap.put("中","https://img10.360buyimg.com/imagetools/jfs/t1/72482/26/25895/95770/65212bcfFad2e8873/5653de9224446707.png");
        matchedIconMap.put("低","https://img14.360buyimg.com/imagetools/jfs/t1/104175/33/33746/50308/65212b96F26c43505/7973344caad5a269.png");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenRecordBaseInfoBuildVega-->inter");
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
                screenRecordInfoDTO.setStartTime(DateUtil.formatDate(screenRecordInfo.getStartTime(),"yyyy-MM-dd"));
                if (screenRecordInfo == null){
                    continue;
                }
                String screenResult = screenRecordInfo.getScreenResult();
                if (StringUtil.isBlank(screenResult)){
                    continue;
                }
                JSONObject jsonObject1 = JsonUtil.parseObject(screenResult);
                if (Objects.isNull(jsonObject1)){
                    continue;
                }
                String diags = jsonObject1.getString("diags");
                if (StringUtil.isBlank(diags)){
                    continue;
                }
                List<JSONObject> jsonObjects = JsonUtil.parseArray(diags, JSONObject.class);
                if (CollectionUtil.isEmpty(jsonObjects)){
                    continue;
                }
                JSONObject jsonObject = jsonObjects.stream().findFirst().orElse(new JSONObject());
                if (jsonObject.containsKey("level")){
                    screenRecordInfoDTO.setMatchedIcon(matchedIconMap.get(jsonObject.getString("level")));
                }
                screenRecordInfoDTO.setDiseaseName(jsonObject.getString("name"));
                screenRecordInfoDTO.setDiseaseImge(jsonObject.getString("oriUrl"));
            }

        } catch (Exception e) {
            logger.error("ScreenRecordBaseInfoBuildVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENRECORDBASEINFOBUILDVEGA_ERROR, String.format("ScreenRecordBaseInfoBuildVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


}
