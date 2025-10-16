package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Lists
import com.jd.medicine.b2c.base.export.domain.Pagination
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired;
/**
 * 获取银发通首页
 * @author zhangyafeng1
 * @date 2023-10-17 16:29
 */
class FrontFassGetYinfatongIndexScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetYinfatongIndexScript.class);

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Override
    Object run(Binding binding) {
        logger.error("FrontFassGetYinfatongIndexScript->run,ducc缺配置,binding:{}", JsonUtil.toJSONString(binding));
        String tenantId = binding.getVariable("tenantId") as String;
        String userPin = binding.getVariable("pin") as String;
        String pageId = binding.getVariable("pageId") as String;

        String duccKey = new StringBuilder(pageId).append(FrontConstant.UNDER_LINE).append(tenantId).toString();
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "");
        logger.error("FrontFassGetYinfatongIndexScript->run,ducc缺配置,duccKey:{}, duccConfig:{}", duccKey, duccConfig);
        if (StringUtil.isBlank(duccConfig)) {
            logger.error("FrontFassGetYinfatongIndexScript->run,ducc缺配置,duccKey:{}", duccKey);
            String errMsg = new StringBuilder("严重问题-银发通首页配置没了，duccKey:").append(duccKey).toString();
            Profiler.businessAlarm("newnethpfront_index_error", errMsg);
            return new HashMap();
        }
        JSONObject configJson = JsonUtil.parseObject(duccConfig);

        Map result = new HashMap();
        List<JSONObject> floorList = new ArrayList<>();

        // 用于判断是否需要移除id==30的floor，floor20和floor30互斥，出floor20时不出floor30
        boolean needDelFloorId30 = false;

        Iterator<Map.Entry<String, Object>> iterator = configJson.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> next = iterator.next();
            String key = next.getKey();

            JSONObject itemJson = configJson.getJSONObject(key);
            // 启用状态才返回
            if (BooleanUtils.toBoolean(itemJson.getBoolean("available"))) {
                if (Objects.equals(itemJson.getInteger("id"), Integer.valueOf(20))) {
                    // floor20是我的医生和推荐楼层，需要查询我的医生，检查医生是否还在平台出诊，如果医生在出诊，则将floor20放入list中，并将needDelFloorId30置为true
                    // 登录以后(有pin)才出我的医生楼层
                    if (StringUtil.isNotBlank(userPin)) {
                        QueryDiagListDTO diag = queryUserAfterDiag(userPin, tenantId);
                        if (Objects.nonNull(diag)) {
                            // 放入floorList中
                            floorList.add(itemJson);
                            // 置为true，后面凭此把和floor20互斥的floor30移除
                            needDelFloorId30 = true;
                        }
                    }
                } else {
                    // floor20需要特殊处理，其他的都放入list中
                    floorList.add(itemJson);
                }
            }
        }

        // 移除floor30
        if (needDelFloorId30) {
            for (int i = 0; i < floorList.size(); i++) {
                JSONObject itemJson = floorList.get(i);
                if (Objects.equals(itemJson.getInteger("id"), Integer.valueOf(30))) {
                    // 需要移除30，且循环到30时跳过
                    floorList.remove(i);
                    break;
                }
            }
        }

        // 按sort排序
        Collections.sort(floorList, new Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject o1, JSONObject o2) {
                return Integer.compare(o1.getInteger("sort"), o2.getInteger("sort"));
            }
        });

        String floorListStr = JsonUtil.toJSONString(floorList);
        result.put("floorList", floorListStr);


        return result;
    }

    /**
     * 查询用户诊后单
     * @param userPin
     * @param tenantType
     * @return
     */
    private QueryDiagListDTO queryUserAfterDiag(String userPin, String tenantType) {
        QueryEsListParam param = new QueryEsListParam();
        param.setUserPin(userPin);
        // 当前只查一条
        param.setPageSize(1);
        param.setPageIndex(1);
        param.setTenantType(Lists.newArrayList(tenantType));
        // 查诊后问诊类型
        param.setDiagTypeList(Lists.newArrayList(10001));
        Pagination<QueryDiagListDTO> pagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(param);
        if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getData())) {
            return pagination.getData().get(0);
        }
        return null;
    }



}
