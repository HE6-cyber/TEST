package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.util.StringUtil
import com.google.common.collect.Lists
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.IpUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.BooleanUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

/**
 * 获取银发通首页
 * functionId: GetYinfatongIndex
 * @author zhangyafeng1
 * @date 2023-04-25 01:34
 */
class GetYinfatongIndexScript extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @JsfActuator(export = "com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport", isDynamicAlias = true, alias = '${com.jd.newnethp.trade.center.export.alias}', isDynamicToken = true, token = '${com.jd.newnethp.trade.center.export.token}')
    private JsfActuatorProxy jsfResourceActuatorForDiag;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    Object run(Binding binding) {
        logger.info("GetYinfatongIndexScript->run->开始走逻辑");
        def pin = binding.getVariable("pin") as String
        // 业务来源的租户
        def tenantTypeSource = binding.getVariable("tenantType") as String
        // 业务来源渠道，即：银发通小程序
        def channel = binding.getVariable("channel") as String
        Map result = new HashMap();
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "YinFaTongIndex", "{}");
        logger.info("GetYinfatongIndexScript->run->pin:{}, tenantTypeSource:{}, channel:{}, duccConfig:{}", pin, tenantTypeSource, channel, duccConfig);
        JSONObject config = JsonUtil.parseObject(duccConfig);
        JSONArray floorList = config.getJSONArray("floorList");
        List<JSONObject> floorListDealed = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(floorList)) {
            boolean needDelFloorId30 = false;
            for(int i=0; i<floorList.size(); i++) {
                JSONObject floor = floorList.getJSONObject(i);
                Integer floorId = floor.getInteger("id");
                Boolean available = floor.getBoolean("available");
                if (!BooleanUtils.toBoolean(available)) {
                    // 设置为禁用状态，则此楼层不返回
                    logger.info("GetYinfatongIndexScript->run->floorId:{}, floorName:{} 楼层已禁用不返回", floorId, floor.getString("name"));
                    continue;
                }
                // 获取配置中当前这个楼层可以展示在哪些渠道下
                JSONArray channelList = floor.getJSONArray("channel");
                if (!channelList.contains(channel)) {
                    // 入参的channel不在配置的channel范围内，则此楼层不返回
                    logger.info("GetYinfatongIndexScript->run->floorId:{}, floorName:{} 渠道部匹配不返回", floorId, floor.getString("name"));
                    continue;
                }
                if (Objects.equals(floorId, Integer.valueOf(20))) {
                    // 登录以后(有pin)才出我的医生楼层
                    if (StringUtil.isNotBlank(pin)) {
                        // floorId == 20 => 我的医生楼层，需要查医生用户是否有诊后报道单，有才展示这个楼层并且不展示 floorId == 30楼层，否则不展示本楼层且展示 floorId == 30楼层
                        JSONObject diag = callRpcQueryUserAfterDiag(pin, tenantTypeSource);
                        if (Objects.nonNull(diag)) {
                            needDelFloorId30 = true;
                            floorListDealed.add(floor);
                        }
                    }
                } else {
                    // 当floorId != 20时，都放入list中，floorId == 30也会放进去，后面根据表示删除floorId == 30(原因是不确定循环过程中floorId == 30一定在floorId == 20后面)
                    floorListDealed.add(floor);
                }
            }
            if (needDelFloorId30) {
                for(int i=0; i<floorListDealed.size(); i++) {
                    JSONObject floor = floorListDealed.get(i);
                    Integer floorId = floor.getInteger("id");
                    if (Objects.equals(floorId, Integer.valueOf(30))) {
                        floorListDealed.remove(i);
                        break;
                    }
                }
            }
            // 按sort排序
            Collections.sort(floorListDealed, new Comparator<JSONObject>() {
                @Override
                public int compare(JSONObject o1, JSONObject o2) {
                    return Integer.compare(o1.getInteger("sort"), o2.getInteger("sort"));
                }
            });
        }
        String floorListStr = JsonUtil.toJSONString(floorListDealed);
        result.put("floorList", floorListStr);
        logger.info("GetYinfatongIndexScript->run->result->floorListStr:{}", floorListStr);

        return result;
    }

    /**
     * rpc查询获取用户诊后单
     * @return
     */
    private JSONObject callRpcQueryUserAfterDiag(String pin, String tenantTypeSource) {
        // 参数类型
        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo","com.jd.newnethp.trade.center.export.core.param.QueryEsListParam"};
        // 参数对象
        Map param = new HashMap();
        param.put("userPin", pin);
        // 当前只查一条
        param.put("pageSize", 1);
        param.put("pageIndex", 1);
        param.put("tenantType", Lists.newArrayList(tenantTypeSource));
        param.put("diagTypeList", Lists.newArrayList(10001));

        Map nhpClientInfo = buildClientInfo()
        Object[] args = new Object[]{nhpClientInfo, param};
        //泛化调用
        Object jsfResultObj = jsfResourceActuatorForDiag.generalizationInvoke("queryNethpDiagInfoList", parameterTypes, args);
        logger.info("GetYinfatongIndexScript->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj))
        if (Objects.isNull(jsfResultObj)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        JSONObject pagination = jsonObject.getJSONObject("data");
        if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getJSONArray("data"))) {
            // 从pagination中取出data
            return pagination.getJSONArray("data").get(0);
        }
        return null;
    }

    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "GetYinfatongIndexScript");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }
}
