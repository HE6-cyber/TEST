package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.ump.profiler.util.StringUtil;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 是否 在 某个时间段内， time 维度，非dateTime
 * 例如 10:00-12:00
 *
 * @author liujiangshan1
 * zhangkai317 迁移 2022年11月17日
 * @date 2022-05-24 17:48
 */
@Service("checkRuleTimeRange")
public class CheckRuleTimeRangeImpl implements CheckCardShowRuleService {

    private static final Logger logger = LoggerFactory.getLogger(CheckRuleTimeRangeImpl.class);

    /**
     * 参数名称
     */
    public static   final String TIME_PARAM="timeRangeParam";

    /**
     * time 格式
     */
    public static final String TIME_FORMAT_STR="HH:mm:ss";
    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        if(MapUtils.isEmpty(cardConfigInfo.getParam())){
            return false;
        }
        logger.info("CheckRuleTimeRangeImpl,param:{}", JsonUtil.toJSONString(cardConfigInfo.getParam()));
        String timeParam=cardConfigInfo.getParam().get(TIME_PARAM);
        if(StringUtil.isEmpty(timeParam)){
            return false;
        }
        List<LocalTime> timeList=parseTimeArr(timeParam);
        if(CollectionUtil.isEmpty(timeList)){
            return false;
        }
        //判断是不是在时间格式内
        LocalTime current=LocalTime.now();
        for(int i=0;i<timeList.size();i=i+2){
            if(current.compareTo(timeList.get(i))>=0 && current.compareTo(timeList.get(i+1))<=0){
                logger.info("CheckRuleTimeRangeImpl#check,返回true,{},{}",timeList.get(i),timeList.get(i+1));
                return true;
            }
        }
        return false;
    }
    /**
     * 从参数中解析数 localTime
     * 10:00:00-23:59:59|00:00:00-07:00:00
     * @param timeParam
     * @return
     */
    private List<LocalTime> parseTimeArr(String timeParam) {
        List<LocalTime> returnList=new ArrayList<>();
        String[] arr=timeParam.split("\\|");
        for(String durtion:arr){
            String timeStr[]=durtion.split("-");
            if(timeStr.length<2){
                logger.info("CheckRuleTimeRangeImpl 时间格式不对,跳过:{}",durtion);
                continue;
            }
            LocalTime time1= TimeUtil.parseTime(timeStr[0],TIME_FORMAT_STR);
            LocalTime time2= TimeUtil.parseTime(timeStr[1],TIME_FORMAT_STR);
            if(time1 == null || time2 == null){
                logger.info("CheckRuleTimeRangeImpl 时间格式不对,跳过:{}",durtion);
                continue;
            }
            returnList.add(time1);
            returnList.add(time2);
        }
        //如果list数据不是偶数，返回null;
        if(returnList.size()%2 != 0){
            logger.info("CheckRuleTimeRangeImpl time个数不是偶数,跳过:{}",timeParam);
            return null;
        }
        return returnList;
    }
}
