package com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantItem;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: CBTCreateSessionStrategy
 * @date 2024/5/22 15:54
 */
@Slf4j
@Component("cBTCreateSessionStrategy")
public class CBTCreateSessionStrategy implements RobotCreateSessionStrategy {


    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;


    @Override
    public JSONObject create(ScreenItemInfo screenItemInfo) {
        return createSidStrategy4(screenItemInfo);
    }


    /**
     * 创建会话
     * 后期增加新的会话生成策略时，对该方法使用策略模式进行重构，
     *
     * @param screenItemInfo
     * @return sid
     */
    private JSONObject createSidStrategy4(ScreenItemInfo screenItemInfo) {
        JSONObject map = new JSONObject();
        String sid = null;
        Date sidCreateTime = null;
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        log.info("createSidStrategy4->print screenItemInfo:{}", screenItemInfo);
        //多次检测合并会话
        if (screenDetailsExt.containsKey("getSid_strategy")) {
            Map<String, Object> objectMap = screenDetailsExt.get("getSid_strategy");
            ScreenRecordPageParam param = new ScreenRecordPageParam();
            param.setUserPin(screenItemInfo.getPin());
            param.setPid(screenItemInfo.getPid());
            param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
            param.setIndex(1);
            param.setPageSize(1);

            Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                Object duration = objectMap.get("duration");
                int duration1 = (int) duration;

                ScreenRecordDTO dto = null;
                //todo 会话创建时间 需要反查会话中台，暂用服务创建时间
                //此处获取课程和章节ID
                Map extInfo = screenItemInfo.getExtInfo();
                String classId = extInfo.get("classId").toString();
                String chapterId = extInfo.get("chapterId").toString();
                //过滤得到该章节下的数据  判断是否需要新建SID
                List<ScreenRecordDTO> filteredData = pagination.getData().stream()
                        .filter(screenRecordDTO -> {
                            String extInfoq = screenRecordDTO.getExtInfo();
                            JSONObject jsonObject1 = JsonUtil.parseObject(extInfoq);
                            String url = jsonObject1.getString("url");

                            return classId.equals(CreateServiceUtil.extractParam(url, "classId")) &&
                                    chapterId.equals(CreateServiceUtil.extractParam(url, "chapterId"));
                        }).collect(Collectors.toList());
                log.info("createSidStrategy4->print filteredData:{}", filteredData);
                //存在会话
                if (!CollectionUtil.isEmpty(filteredData)) {//不存在需要新建
                    dto = filteredData.stream().findFirst().orElse(new ScreenRecordDTO());
                    log.info("createSidStrategy4->print dto1:{}", dto.getStartTime());
                    String extInfo143 = dto.getExtInfo();
                    if (StringUtil.isNotBlank(extInfo143)) {
                        JSONObject jsonObject143 = JsonUtil.parseObject(extInfo143);
                        sidCreateTime = jsonObject143.getDate("sidCreateTime");
                    }
                }
//                sid = pagination.getData().stream().filter(v -> DateUtil.compareDate(DateUtil.addMinutes(v.getStartTime(), duration1), new Date()) > 0).findFirst().orElse(new ScreenRecordDTO()).getSid();
            }
            if (StringUtil.isNotBlank(sid)) {
                map.put("sid", sid);
                map.put("sidCreateTime", sidCreateTime);
                return map;
            }
        }
        if (screenDetailsExt.containsKey("createGroupParam")
                && screenDetailsExt.containsKey("createGroupUserParam")
                && screenDetailsExt.containsKey("createGroupChatbotParam")) {
            List<SessionTenantItem> items = new ArrayList<>();
            //创建新会话
            Map<String, Object> createGroupUserParam = screenDetailsExt.get("createGroupUserParam");
            SessionTenantItem item1 = JsonUtil.parseObject(JsonUtil.toJSONString(createGroupUserParam), SessionTenantItem.class);
            item1.setRole("3");
            item1.setPin(screenItemInfo.getPin());
            item1.setType(2);

            Map<String, Object> createGroupChatbotParam = screenDetailsExt.get("createGroupChatbotParam");
            SessionTenantItem item2 = JsonUtil.parseObject(JsonUtil.toJSONString(createGroupChatbotParam), SessionTenantItem.class);
            item2.setRole("0");
            item2.setPin(screenItemInfo.getChatBotPin());
            item2.setType(0);
            items.add(item1);
            items.add(item2);

            Map<String, Object> objectMap = screenDetailsExt.get("createGroupParam");
            SessionTenantParam param = JsonUtil.parseObject(JsonUtil.toJSONString(objectMap), SessionTenantParam.class);
            param.setOperatePin(screenItemInfo.getPin());
            param.setTenantType(screenItemInfo.getTenantType());
            param.setSessionTenantItemList(items);
            param.setBusinessId(screenItemInfo.getScreenItemId() + "_" + screenItemInfo.getPin() + "_" + System.currentTimeMillis());
            param.setSessionName(screenItemInfo.getScreenItemName());
            sid = imQueryExportRpc.createGroup(param);
            log.info("createSidStrategy4->print 创建新SID:{} sidCreateTime：{}", sid, sidCreateTime);
            sidCreateTime = new Date();
            map.put("sid", sid);
            map.put("sidCreateTime", sidCreateTime);
        }
        if (StringUtil.isBlank(sid)) {
            log.error("ScreenToolServiceImpl.createSid is error,sid={}", sid);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return map;
    }


}
