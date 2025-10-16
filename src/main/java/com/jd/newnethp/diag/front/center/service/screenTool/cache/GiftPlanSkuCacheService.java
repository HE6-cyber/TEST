package com.jd.newnethp.diag.front.center.service.screenTool.cache;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotGiftPlanSkuDTO;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GiftPlanSkuCacheService {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    /**
     * 存储query词相关配置
     */
    private static Map<String, List<RobotGiftPlanSkuDTO>> giftPlanSkuDTOs = new HashMap<>();


    private final String pathname = "/home/export/App/newnethp-front.soa.jd.com/WEB-INF/classes/robotGiftPlanSkuConfig";

    @PostConstruct
    private void reloadMap() {
        try {
            String encoding = "UTF-8";
            File file = new File(pathname);
            if (file.isFile() && file.exists()) {
                InputStreamReader read = new InputStreamReader(Files.newInputStream(file.toPath()), encoding);
                BufferedReader bufferedReader = new BufferedReader(read);
                //跳过表头
                bufferedReader.readLine();
                String lineTxt = null;
                int n = 1;
                List<RobotGiftPlanSkuDTO> skuDTOList = new ArrayList<>();
                while ((lineTxt = bufferedReader.readLine()) != null) {
                    n++;
                    try {
                        String[] line = lineTxt.split("\t");
                        RobotGiftPlanSkuDTO skuDTO = new RobotGiftPlanSkuDTO();
                        skuDTO.setCode(line[0].trim());
                        skuDTO.setTitle(line[1].trim());
                        skuDTO.setSkuId(line[2].trim());
                        skuDTO.setDesc(line[3].trim());
                        skuDTOList.add(skuDTO);
                    } catch (Throwable e) {
                        logger.error("GiftPlanSkuCacheService->reloadMap,行={},error", n, e);
                    }
                }
                logger.info("GiftPlanSkuCacheService->reloadMap,skuDTOList={}", JsonUtil.toJSONString(skuDTOList));
                read.close();
                if (CollectionUtil.isNotEmpty(skuDTOList)) {
                    giftPlanSkuDTOs = skuDTOList.stream().collect(Collectors.groupingBy(s -> s.getCode() + "_" + s.getTitle()));
                    logger.info("GiftPlanSkuCacheService->reloadMap,giftPlanSkuDTOs={}", JsonUtil.toJSONString(giftPlanSkuDTOs));
                }
            } else {
                logger.error("GiftPlanSkuCacheService->reloadMap,未找到配置文件");
            }
        } catch (Exception e) {
            logger.error("GiftPlanSkuCacheService->reloadMap,error");
        }
    }

    public List<RobotGiftPlanSkuDTO> getGiftPlanSkuDTOs(String planCode) {
        if(MapUtils.isEmpty(giftPlanSkuDTOs)){
            Profiler.businessAlarm("CUSTOM_UMP_KYE_GiftPlanSkuCacheService", String.format("GiftPlanSkuCacheService error, giftPlanSkuDTOs is empty，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return giftPlanSkuDTOs.get(planCode);
    }
}
