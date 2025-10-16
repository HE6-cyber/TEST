package com.jd.newnethp.diag.front.center.script.screen.fass;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.ScreenRecordDocument;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * FrontFassRobotUserPersonalSessionListVega
 * 个人中心会话列表
 * @author lihongdou3
 * @date 2025/6/9
 */
public class FrontFassRobotUserPersonalSessionListVega extends SingletonScript {

    @Resource
    private ScreenToolExportRpc  screenToolExportRpc;
    @Override
    public Object run(Binding binding) {
        try{
            logger.info("FrontFassRobotUserPersonalSessionListVega -> run:{}", JsonUtil.toJSONString(binding));
            JSONObject result = new JSONObject();
            //不传检测id的话按照默认顺序返回
            Object screenItemId = binding.getVariable("screenItemId");
            Object userPin = binding.getVariable("pin");
            if (Objects.isNull(screenItemId) || Objects.isNull(userPin)) {
                logger.error("FrontFassRobotUserPersonalSessionListVega screenItemId or userPin is null");
                return null;
            }

            Object pageNo = binding.getVariable("pageNo");
            Object pageSize = binding.getVariable("pageSize");
            Object searchAfter = binding.getVariable("searchAfter");

            //构建查询复诊map参数
            JSONObject params = new JSONObject();
            params.put("userPin",userPin);
            params.put("screenItemId",screenItemId);
            params.put("pageNo",Objects.isNull(pageNo) ? 1 : (Integer)pageNo);
            params.put("pageSize",Objects.isNull(pageSize) ? 10 : (Integer)pageSize);
            params.put("searchAfter",Objects.isNull(searchAfter) ? null : searchAfter.toString());
            //获取当前日期一年前的日期
            Date sessionStartTime = DateUtil.addYears(new Date(), -1);
            params.put("sessionStartTime",sessionStartTime);
            List<String> notNullExtInfoFields = new ArrayList<>();
            notNullExtInfoFields.add("summary");
            notNullExtInfoFields.add("mid");
            params.put("notNullExtInfoFields",notNullExtInfoFields);

            List<String> nullExtInfoFields = new ArrayList<>();
            nullExtInfoFields.add("noShowInPersonalCenter");
            params.put("nullExtInfoFields",nullExtInfoFields);

            Map paramMap = new HashMap();
            paramMap.put("body",JsonUtil.toJSONString(params));

            Pagination<ScreenRecordDocument> screenRecordDocumentPagination = screenToolExportRpc.pageListScreenRecordFromES(paramMap);
            //获取list
            if(Objects.isNull(screenRecordDocumentPagination) || CollectionUtil.isEmpty(screenRecordDocumentPagination.getData())){
                logger.info("FrontFassRobotUserPersonalSessionListVega -> run | 查询es为空");
                return null;
            }

            List<JSONObject> list = new ArrayList<>();
            for (ScreenRecordDocument screenRecordDocument : screenRecordDocumentPagination.getData()) {
                //extinfo过滤noShowInPersonalCenter:true的数据
                String extInfo = screenRecordDocument.getExtInfo();
                if(StringUtil.isBlank(extInfo)){
                    logger.info("FrontFassRobotUserPersonalSessionListVega -> run | extInfo is null");
                    continue;
                }
                JSONObject extObj = JsonUtil.parseObject(extInfo, JSONObject.class);
                if(extObj.containsKey("noShowInPersonalCenter") && extObj.getBoolean("noShowInPersonalCenter")){
                    continue;
                }

                String summary = extObj.getString("summary");
                if(StringUtil.isBlank(summary)){
                    logger.info("FrontFassRobotUserPersonalSessionListVega -> run | summary is null");
                    continue;
                }
                Long mid = extObj.getLong("mid");
                if(Objects.isNull(mid)){
                    logger.info("FrontFassRobotUserPersonalSessionListVega -> run | mid is null");
                    continue;
                }
                JSONObject recordObject = new JSONObject();
                //总结
                recordObject.put("summary", summary);
                //mid
                recordObject.put("mid", mid);

                Date sessionStartTimeFromES = screenRecordDocument.getSessionStartTime();
                //取日期如果是今天的话,设置今日标签
                if(isToday(sessionStartTimeFromES)){
                    recordObject.put("timeLabel","今日");
                }else if(isDateInCurrentWeek(sessionStartTimeFromES)){
                    recordObject.put("timeLabel","本周");
                }else {
                    String formatDate = DateUtil.formatDate(sessionStartTimeFromES, "yyyy.MM.dd");
                    recordObject.put("timeLabel",formatDate);
                }
                //检测id
                recordObject.put("examId",screenRecordDocument.getExamId());
                //sid
                recordObject.put("sid",screenRecordDocument.getSessionId());
                //sessionStartTime
                recordObject.put("sessionStartTime",sessionStartTimeFromES);
                recordObject.put("sreenItemId",screenRecordDocument.getScreenItemId());

                list.add(recordObject);
            }
            //游标用于解决深翻页问题
            result.put("list",list);
            result.put("hasNextPage",screenRecordDocumentPagination.hasNextPage());
            result.put("searchAfter",screenRecordDocumentPagination.getData().get(0).getSearchAfter());
            return result;
        } catch (Throwable throwable) {
            logger.error("FrontFassRobotUserPersonalSessionListVega -> run | throwable", throwable);
        }
        return null;
    }

    /**
     * 判断LocalDate是否在本周（周一为一周的第一天）
     * @param date 要判断的日期
     * @return true如果在当前周
     */
    public static boolean isDateInCurrentWeek(Date date) {
        if (date == null) {
            return false;
        }
        LocalDate localDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        return !localDate.isBefore(startOfWeek) && !localDate.isAfter(endOfWeek);
    }


    /**
     * 判断是否是今日
     * @param date
     * @return
     */
    public static boolean isToday(Date date) {
        if (date == null) {
            return false;
        }
        LocalDate inputDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate today = LocalDate.now();
        return inputDate.isEqual(today);
    }
}
