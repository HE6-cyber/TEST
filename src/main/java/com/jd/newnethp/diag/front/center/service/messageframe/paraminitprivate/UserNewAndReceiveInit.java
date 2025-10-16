package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityTypeDTO;
import com.jd.medicine.inventory.export.param.ActivityTypeQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.UserReceiveBO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @author chenweixu3
 * @date 2022/5/9 9:04 PM
 **/
@Service
public class UserNewAndReceiveInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(UserNewAndReceiveInit.class);

    /**
     * 权益服务
     */
    @Resource
    private RightsInfoExportRpc rightsInfoExportRpc;

    /**
     * 用户操作标记RPC
     */
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    /**
     * 活动服务
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;


    @Resource
    private JimRedisService jimRedisService;

    /**
     * 新用户领券记录 标记  查询领取记录，领取时使用
     */
    private static final Long NEW_USER_OPERATE_TYPE = 23L;

    /**
     * 老用户领券记录 标记  查询领取记录，领取时使用
     */
    private static final Long OLD_USER_OPERATE_TYPE = 24L;

    /**
     * 新用户的领券类型
     */
    private static final Integer NEW_ACTIVITY_TYPE = 5;

    /**
     * 老用户的领券类型
     */
    private static final Integer OLD_ACTIVITY_TYPE = 6;

    /**
     * 周期活动类型
     */
    private static final Integer PERIODIC_ACTIVITY_TYPE = 1;

    /**
     * 复诊续方是否领取过key
     */
    private static final String FOLLOW_UP_RECEIVE_CACHE_KEY = "follow_up_receive_cache_key-";

    @Value("${ducc-env}")
    private String env;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        UserReceiveBO userNewAndReceive = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.info("UserNewAndReceiveInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (StringUtils.isNotBlank(diagInfo.getUserPin())) {
                userNewAndReceive = queryUserReceiveBo(diagInfo.getUserPin());
            } else {
                logger.error("UserNewAndReceiveInit#initData -> 问诊单中缺少userPin");
            }
        } catch (DataInitException de) {
            logger.error("UserNewAndReceiveInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.warn("UserNewAndReceiveInit#initData -> has error", e);
        }
        logger.info("UserNewAndReceiveInit#initData -> userNewAndReceive={}", JsonUtil.toJSONString(userNewAndReceive));
        return userNewAndReceive;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.USER_NEW_AND_RECEIVE_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.USER_NEW_AND_RECEIVE_INIT.getKey();
    }

    /**因为RightsServiceImpl循环依赖问题，导致初始化类注入该初始化类失败，故粘贴代码过来*/

    private UserReceiveBO queryUserReceiveBo(String userPin) {
        //1、用户群体是新用户，老用户
        Boolean newUser = isNewUser(userPin);
        //2、是否有过领取记录
        Boolean hasReceiveHistory = queryIsReceive(newUser,userPin);
        //3、存储返回结果
        UserReceiveBO userReceiveBo = new UserReceiveBO();
        userReceiveBo.setNewUser(newUser);
        userReceiveBo.setHasReceiveHistory(hasReceiveHistory);
        logger.info("UserNewAndReceiveInit -> queryUserReceiveBo newUser={} hasReceiveHistory={}",newUser,hasReceiveHistory);
        return userReceiveBo;
    }

    private Boolean isNewUser(String userPin){
        return rightsInfoExportRpc.isNewUser(userPin);
    }

    private Boolean queryIsReceive(Boolean newUser,String userPin){
        //根据新老用户获取对应协议类型
        Long operateType = getOperateType(newUser);
        //根据新老用户获取对应过期时间
        Integer activeDay = getMarkTime(newUser);
        return queryUserOperateMarkHistory(userPin, operateType, activeDay);
    }

    private Long getOperateType(Boolean newUser){
        return newUser ? NEW_USER_OPERATE_TYPE : OLD_USER_OPERATE_TYPE ;
    }

    private Integer getMarkTime(Boolean newUser) {
        Integer activityType = queryActivityType(newUser);
        ActivityTypeQueryParam activityTypeQueryParam = new ActivityTypeQueryParam();
        activityTypeQueryParam.setActivityTypeId(activityType);
        ActivityTypeDTO activityTypeDTO = deductionInfoRpc.getActivityType(activityTypeQueryParam);
        //为周期活动类型的时候获取周期时间
        if (PERIODIC_ACTIVITY_TYPE.equals(activityTypeDTO.getCyclicType())){
            return activityTypeDTO.getCyclicDays();
        }
        throw new BusinessException(AppBusinessErrorCode.NO_PERIODIC_ACTIVITY_TYPE_ERROR);
    }

    private Integer queryActivityType(Boolean newUser) {
        return newUser ? NEW_ACTIVITY_TYPE : OLD_ACTIVITY_TYPE;
    }

    private boolean queryUserOperateMarkHistory(String userPin, Long operateType, Integer activeDays) {
        String cacheKey = FOLLOW_UP_RECEIVE_CACHE_KEY + userPin;
        //先从缓存中获取领取记录，缓存中只会保存 已领取 记录，若缓存中查到对应值，则返回领取过
        String result = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(result)) {
            //查询是否标记过，既领取过
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setPin(userPin);
            userOperateMarkDTO.setOperateType(operateType);
            UserOperateMarkDTO operateResult = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
            if (Objects.nonNull(operateResult) && StringUtils.isNotEmpty(operateResult.getPin()) && Objects.nonNull(operateResult.getModified())) {
                //Date modifiedTime = operateResult.getModified();
                Date invalidTime = DateUtil.addDays(operateResult.getModified(), activeDays);
                if(!FrontConstant.PRODUCTION_ENV.equals(env)) {
                    //因为预发环境RPC查询出来的单位为分钟，为了方便测试
                    invalidTime = DateUtil.addMinutes(operateResult.getModified(), activeDays);
                }
                return DateUtil.compareDate(invalidTime, new Date()) > 0 ? Boolean.TRUE : Boolean.FALSE;
            }
            return Boolean.FALSE;
        }
        logger.info("UserNewAndReceiveInit -> queryUserOperateMarkHistory hit cache key,key={} result={}", cacheKey, result);
        return Boolean.TRUE;
    }

}