package com.jd.newnethp.diag.front.center.service.script.schedule;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.SendBotMsgUtil;
import com.jd.newnethp.diag.front.center.service.rpc.ai.JDHDoctorAiAvatarClientRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.diag.client.aiavatar.dto.JDHDoctorAiAvatarInfoDTO;
import com.jdh.nethp.doctor.diag.client.aiavatar.param.DoctorAiAvatarInQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;

/**
 * 周期拉取ai医生科室信息
 *
 * @author pengdeman
 */
public class RegularlyPullAllAiDoctorDepartmentInfoScript extends SingletonScript {

    @Autowired
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private JDHDoctorAiAvatarClientRpc jdhDoctorAiAvatarClientRpc;

    @Override
    public Object run(Binding binding) {
        String logId = MDC.get(SystemConstant.RX_LOGID);
        logger.info("RegularlyPullAllAiDoctorDepartmentInfoScript-》开始执行！[{}] ", logId);
        Long startTime = System.currentTimeMillis();
        Map result = new HashMap();
        threadPoolTaskExecutor.execute(() -> {

            Map<Long, Set<Long>> aiDoctorDepartmentInfoResult = new HashMap<>();
            int totalCount = 0;
            int pageSize = 50;
            int pageNum = 1;
            DoctorAiAvatarInQueryParam param = new DoctorAiAvatarInQueryParam();
            param.setPageSize(pageSize);
            while (true) {
                param.setPageNum(pageNum);
                List<JDHDoctorAiAvatarInfoDTO> rpcResult = jdhDoctorAiAvatarClientRpc.queryAiAvatarDataByPageInfo("RegularlyPullAllAiDoctorDepartmentInfoScript", param);
                if (CollectionUtil.isNotEmpty(rpcResult)) {
                    rpcResult.stream().filter(a -> (Objects.nonNull(a.getFirstDepartmentCode()) && Objects.nonNull(a.getSecondDepartmentCode())))
                            .forEach(item -> aiDoctorDepartmentInfoResult
                            .computeIfAbsent(item.getFirstDepartmentCode(), k -> new HashSet<>())
                            .add(item.getSecondDepartmentCode()));
                }
                totalCount = totalCount + rpcResult.size();
                if (CollectionUtil.isEmpty(rpcResult) || rpcResult.size() < pageSize) {
                    break;
                }
                pageNum++;
            }

            long elapsedTime = System.currentTimeMillis() - startTime;
            logger.info("RegularlyPullAllAiDoctorDepartmentInfoScript-》执行结束！总条数={}条， 耗时={}ms，logId=[{}]，aiDoctorDepartmentInfoResult={}", totalCount, elapsedTime, logId, JsonUtil.toJSONString(aiDoctorDepartmentInfoResult));
            SendBotMsgUtil.sendBotMsg("RegularlyPullAllAiDoctorDepartmentInfoScript定时拉取数字人医生主页信息任务结束！总条数="+totalCount+"条， 耗时="+elapsedTime+"ms，logId=["+logId+"]", null, "pengdeman", null);
            if (MapUtils.isNotEmpty(aiDoctorDepartmentInfoResult)) {
                jimRedisService.set("ai_doctor_department_cache", JsonUtil.toJSONString(aiDoctorDepartmentInfoResult));
            } else {
                SendBotMsgUtil.sendBotMsg("定时拉取数字人医生主页信息任务异常！数据为空！", null, "pengdeman", null);
            }

        });
        return result.put("result", "success");
    }
}
