package com.jd.newnethp.diag.front.center.service.commonlist.util;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.laf.config.Configuration;
import com.jd.laf.config.ConfiguratorManager;
import com.jd.laf.config.Property;
import com.jd.laf.config.listener.ConfigurationListener;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListDuccConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListUmpConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.DiagListButtonShieldConfig;
import com.jd.newnethp.sentinel.adapter.jsf.utils.UmpManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.util.*;

/**
 * Ducc配置管理工具，通过监听Ducc将配置转为该类持有的静态变量，减少频繁的序列化等操作，从而提高部分性能。
 *
 * @author chenweixu3
 * @date 2023/3/10 3:22 PM
 **/
@Slf4j
@Component
public class ListDuccConfigManager implements InitializingBean {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ConfiguratorManager configuratorManager;

    /**
     * 配置-发票开始时间
     */
    private volatile static Date staticInvoiceStartDate;
    /**
     * 配置-虚拟医生头像链接
     */
    private volatile static String staticVirtualDoctorHeadPortrait;
    /**
     * 配置-虚拟医生姓名文案
     */
    private volatile static String staticVirtualDoctorNameContent;
    /**
     * 配置-问诊单列表按钮屏蔽
     */
    private volatile static List<DiagListButtonShieldConfig> buttonShieldConfigs;
    /**
     * 配置-问诊单列表展示内容配置
     */
    private volatile static JSONObject diagListShowContentConf;
    /**
     * 配置-问诊单列表查询入参设置配置
     */
    private volatile static JSONObject diagListAcceptConfig;
    /**
     * 配置-通用列表查询核心配置
     */
    private volatile static Map<String, ModuleConfig> commonListCoreConfig;

    public Date getStaticInvoiceStartDate() {
        if (Objects.isNull(staticInvoiceStartDate)) {
            String invoiceStartTime = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_INVOICE_START_TIME);
            checkAndUpdateInvoiceStartTime(invoiceStartTime);
        }
        return staticInvoiceStartDate;
    }

    public String getStaticVirtualDoctorHeadPortrait() {
        if (StringUtil.isBlank(staticVirtualDoctorHeadPortrait)) {
            String virtualDoctorHeadPortrait = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_VIRTUAL_DOCTOR_HEAD_PORTRAIT, ListConstants.DIAG_LIST_DEFAULT_VIRTUAL_DOCTOR_HEAD_PORTRAIT);
            checkAndUpdateVirtualDoctorHeadPortrait(virtualDoctorHeadPortrait);
        }
        return staticVirtualDoctorHeadPortrait;
    }

    public String getStaticVirtualDoctorNameContent() {
        if (StringUtil.isBlank(staticVirtualDoctorNameContent)) {
            String virtualDoctorNameContent = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_VIRTUAL_DOCTOR_ALLOCATION_CONTENT, ListConstants.DIAG_LIST_DEAULT_VIRTUAL_DOCTOR_ALLOCATION_CONTENT);
            checkAndUpdateVirtualDoctorAllocationContent(virtualDoctorNameContent);
        }
        return staticVirtualDoctorNameContent;
    }

    public List<DiagListButtonShieldConfig> getButtonShieldConfigs() {
        if (CollectionUtils.isEmpty(buttonShieldConfigs)) {
            String shieldConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_BUTTON_LIST_SHIELD_CONFIG, "");
            checkAndUpdateButtonShieldConfigs(shieldConfig);
        }
        return buttonShieldConfigs;
    }

    public JSONObject getDiagListShowContentConf() {
        if (Objects.isNull(diagListShowContentConf)) {
            String showContentConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_SHOW_CONTENT_CONFIG, "");
            checkAndUpdateDiagListShowContentConf(showContentConfig);
        }
        return diagListShowContentConf;
    }

    public List<JSONObject> getShowContentConfByBusinessScene(String pageSource, String identificationKey) {
        if (StringUtil.isBlank(pageSource) || StringUtil.isBlank(identificationKey)) {
            log.info("ListDuccConfigManager#getShowContentConfByBusinessScene -> pageSource or identificationKey is null");
            return null;
        }
        List<JSONObject> result = null;
        if (Objects.isNull(diagListShowContentConf)) {
            getDiagListShowContentConf();
        }
        if (Objects.isNull(diagListShowContentConf)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-diag_list_show_content_config 配置为空");
            return null;
        }
        JSONObject pageSourceConfig = diagListShowContentConf.getJSONObject(pageSource);
        if (Objects.isNull(pageSourceConfig)) {
            log.info("ListDuccConfigManager#getShowContentConfByBusinessScene -> pageSourceConfig is null");
            return null;
        }
        out:for (String confJsonKey : pageSourceConfig.keySet()) {
            List<String> sceneList = Arrays.asList(confJsonKey.split(","));
            if (CollectionUtil.isNotEmpty(sceneList)) {
                for (String scene : sceneList) {
                    if (Objects.equals(scene, identificationKey)) {
                        result = pageSourceConfig.getObject(confJsonKey, new TypeReference<List<JSONObject>>(){});
                        break out;
                    }
                }
            }
        }
        return result;
    }

    public JSONObject getDiagListAcceptConfig() {
        if (Objects.isNull(diagListAcceptConfig)) {
            String value = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_ACCEPT_CONFIG, "");
            checkAndUpdateDiagListAcceptConfig(value);
        }
        return diagListAcceptConfig;
    }

    public Map<String, ModuleConfig> getCommonListCoreConfig() {
        if (MapUtils.isEmpty(commonListCoreConfig)) {
            String value = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.COMMON_LIST_CORE_CONFIG, "");
            checkAndUpdateCommonListCoreConfig(value);
        }
        return commonListCoreConfig;
    }

    public ModuleConfig getCommonListCoreConfigByBusinessLine(String businessLine) {
        if (MapUtils.isEmpty(commonListCoreConfig)) {
            String value = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, ListDuccConstants.COMMON_LIST_CORE_CONFIG, "");
            checkAndUpdateCommonListCoreConfig(value);
        }
        if (MapUtils.isEmpty(commonListCoreConfig)) {
            return null;
        }
        return commonListCoreConfig.get(businessLine);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initializeDuccListener();
        updateLocalDataFromDuccConfig();
    }

    private void initializeDuccListener() {
        configuratorManager.addListener(new ConfigurationListener.CustomConfigurationListener(DuccResource.CORE_SYSTEM.resource) {
            @Override
            public void onUpdate(Configuration configuration) {
                try {
                    updateLocalDataFromDuccConfig();
                } catch (Exception e) {
                    log.error("ListDuccConfigManager#initializeDuccListener#onUpdate -> has error", e);
                    UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_UPDATE_SYNC_ERROR, "问诊单列表_ducc配置同步本地出错!");
                }
            }
        });
    }

    private void updateLocalDataFromDuccConfig() throws Exception {
        List<Property> properties = configuratorManager.getProperties(DuccResource.CORE_SYSTEM.resource);
        if (CollectionUtils.isEmpty(properties)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-配置为空");
            return;
        }
        for (Property property : properties) {
            if (ListDuccConstants.DIAG_LIST_INVOICE_START_TIME.equals(property.getKey())) {
                checkAndUpdateInvoiceStartTime(property.getString());
            }
            if (ListDuccConstants.DIAG_LIST_VIRTUAL_DOCTOR_HEAD_PORTRAIT.equals(property.getKey())) {
                checkAndUpdateVirtualDoctorHeadPortrait(property.getString());
            }
            if (ListDuccConstants.DIAG_LIST_VIRTUAL_DOCTOR_ALLOCATION_CONTENT.equals(property.getKey())) {
                checkAndUpdateVirtualDoctorAllocationContent(property.getString());
            }
            if (ListDuccConstants.DIAG_LIST_BUTTON_LIST_SHIELD_CONFIG.equals(property.getKey())) {
                checkAndUpdateButtonShieldConfigs(property.getString());
            }
            if (ListDuccConstants.DIAG_LIST_SHOW_CONTENT_CONFIG.equals(property.getKey())) {
                checkAndUpdateDiagListShowContentConf(property.getString());
            }
            if (ListDuccConstants.DIAG_LIST_ACCEPT_CONFIG.equals(property.getKey())) {
                checkAndUpdateDiagListAcceptConfig(property.getString());
            }
            if (ListDuccConstants.COMMON_LIST_CORE_CONFIG.equals(property.getKey())) {
                checkAndUpdateCommonListCoreConfig(property.getString());
            }
        }
    }

    /**
     * 更新本地配置-发票开始时间
     */
    private void checkAndUpdateInvoiceStartTime(String invoiceStartTime) {
        if (StringUtil.isBlank(invoiceStartTime)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-invoiceStartTime 配置为空");
            log.error("ListDuccConfigManager#checkAndUpdateInvoiceStartTime -> invoiceStartTime is blank");
            return;
        }
        Date invoiceStartDate;
        try {
            invoiceStartDate = DateUtil.parseDate(invoiceStartTime, "yyyy-MM-dd HH:mm");
        } catch (ParseException e) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-invoiceStartTime parse出错");
            log.error("ListDuccConfigManager#checkAndUpdateInvoiceStartTime -> has error", e);
            return;
        }
        setStaticInvoiceStartDate(invoiceStartDate);
    }

    /**
     * 更新本地配置-虚拟医生头像链接
     */
    private void checkAndUpdateVirtualDoctorHeadPortrait(String virtualDoctorHeadPortrait) {
        if (StringUtil.isBlank(virtualDoctorHeadPortrait)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-virtualDoctorHeadPortrait 配置为空");
            log.error("ListDuccConfigManager#checkAndUpdateVirtualDoctorHeadPortrait -> virtualDoctorHeadPortrait is blank");
            return;
        }
        setStaticVirtualDoctorHeadPortrait(virtualDoctorHeadPortrait);
    }

    /**
     * 更新本地配置-虚拟医生姓名文案
     */
    private void checkAndUpdateVirtualDoctorAllocationContent(String virtualDoctorAllocationContent) {
        if (StringUtil.isBlank(virtualDoctorAllocationContent)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-virtualDoctorAllocationContent 配置为空");
            log.error("ListDuccConfigManager#checkAndUpdateVirtualDoctorAllocationContent -> virtualDoctorAllocationContent is blank");
            return;
        }
        setStaticVirtualDoctorNameContent(virtualDoctorAllocationContent);
    }

    /**
     * 更新本地配置-问诊单列表按钮屏蔽
     */
    private void checkAndUpdateButtonShieldConfigs(String shieldConfig) {
        if (StringUtil.isBlank(shieldConfig)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-diag_list_button_list_shield_config 配置为空");
            log.error("ListDuccConfigManager#checkAndUpdateButtonShieldConfigs -> diag_list_button_list_shield_config is blank");
            return;
        }
        List<DiagListButtonShieldConfig> diagListButtonShieldConfigs;
        try {
            diagListButtonShieldConfigs = JsonUtil.parseArray(shieldConfig, DiagListButtonShieldConfig.class);
        } catch (Exception e) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-diag_list_button_list_shield_config parse出错");
            log.error("ListDuccConfigManager#checkAndUpdateButtonShieldConfigs -> has error", e);
            return;
        }
        setButtonShieldConfigs(diagListButtonShieldConfigs);
    }

    /**
     * 更新本地配置-问诊单列表展示内容配置
     */
    private void checkAndUpdateDiagListShowContentConf(String showContentConfig) {
        if (StringUtil.isBlank(showContentConfig)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-diag_list_show_content_config 配置为空");
            log.error("ListDuccConfigManager#checkAndUpdateDiagListShowContentConf -> diag_list_show_content_config is blank");
            return;
        }
        JSONObject jsonObject;
        try {
            jsonObject = JsonUtil.parseObject(showContentConfig);
        } catch (Exception e) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-diag_list_show_content_config parse出错");
            log.error("ListDuccConfigManager#checkAndUpdateDiagListShowContentConf -> has error", e);
            return;
        }
        setDiagListShowContentConf(jsonObject);
    }

    /**
     * 更新本地配置-问诊单列表查询入参设置配置
     */
    private void checkAndUpdateDiagListAcceptConfig(String diagListAcceptConfig) {
        if (StringUtil.isBlank(diagListAcceptConfig)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-diag_list_accept_config 配置为空");
            log.error("ListDuccConfigManager#checkAndUpdateDiagListAcceptConfig -> diag_list_accept_config is blank");
            return;
        }
        JSONObject jsonObject;
        try {
            jsonObject = JsonUtil.parseObject(diagListAcceptConfig);
        } catch (Exception e) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-diag_list_accept_config parse出错");
            log.error("ListDuccConfigManager#checkAndUpdateDiagListAcceptConfig -> has error", e);
            return;
        }
        setDiagListAcceptConfig(jsonObject);
    }

    /**
     * 更新本地配置-通用列表查询核心配置
     */
    private void checkAndUpdateCommonListCoreConfig(String commonListCoreConfig) {
        if (StringUtil.isBlank(commonListCoreConfig)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-common_list_core_config 配置为空");
            log.error("ListDuccConfigManager#checkAndUpdateCommonListCoreConfig -> common_list_core_config is blank");
            return;
        }
        JSONObject jsonObject;
        Map<String, ModuleConfig> map = new HashMap<>();
        try {
            jsonObject = JsonUtil.parseObject(commonListCoreConfig);
            if (Objects.nonNull(jsonObject)) {
                for (Map.Entry<String, Object> item : jsonObject.entrySet()) {
                    map.put(item.getKey(), JsonUtil.parseObject(JsonUtil.toJSONString(item.getValue()), ModuleConfig.class));
                }
            }
        } catch (Exception e) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-common_list_core_config parse出错");
            log.error("ListDuccConfigManager#checkAndUpdateCommonListCoreConfig -> has error", e);
            return;
        }
        if (MapUtils.isEmpty(map)) {
            UmpManager.businessAlarm(ListUmpConstants.DIAG_LIST_DUCC_CONF_ERROR, "问诊单列表_ducc配置出错!-common_list_core_config parse出错");
            log.error("ListDuccConfigManager#checkAndUpdateCommonListCoreConfig -> map is null");
            return;
        }
        setCommonListCoreConfig(map);
    }


    public static void setStaticInvoiceStartDate(Date staticInvoiceStartDate) {
        ListDuccConfigManager.staticInvoiceStartDate = staticInvoiceStartDate;
    }

    public static void setStaticVirtualDoctorHeadPortrait(String staticVirtualDoctorHeadPortrait) {
        ListDuccConfigManager.staticVirtualDoctorHeadPortrait = staticVirtualDoctorHeadPortrait;
    }

    public static void setStaticVirtualDoctorNameContent(String staticVirtualDoctorNameContent) {
        ListDuccConfigManager.staticVirtualDoctorNameContent = staticVirtualDoctorNameContent;
    }

    public static void setButtonShieldConfigs(List<DiagListButtonShieldConfig> buttonShieldConfigs) {
        ListDuccConfigManager.buttonShieldConfigs = buttonShieldConfigs;
    }

    public static void setDiagListShowContentConf(JSONObject diagListShowContentConf) {
        ListDuccConfigManager.diagListShowContentConf = diagListShowContentConf;
    }

    public static void setDiagListAcceptConfig(JSONObject diagListAcceptConfig) {
        ListDuccConfigManager.diagListAcceptConfig = diagListAcceptConfig;
    }

    public static void setCommonListCoreConfig(Map<String, ModuleConfig> commonListCoreConfig) {
        ListDuccConfigManager.commonListCoreConfig = commonListCoreConfig;
    }
}