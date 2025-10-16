package com.jd.newnethp.diag.front.center.service.screenTool.domain;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

/**
 * 搜索主站返回的商品信息
 */
public class MainSearchProduct {

    private String extname;
    private String warename;
    private String WareExtendList;
    private String color;
    private String brand_id;
    private String skuid;
    private String comment_num;
    private String comment_good_rate;
    private String shop_name;
    private int rank;
    private Double price;
    /**
     * 门店时效，0：半小时达；1：1小时达；2：2小时达；3：3小时达；4：4小时达
     */
    private Integer store_timeliness;
    /**
     * 配送时效例如: 1小时达
     */
    private String agingtext;
    /**
     * 门店id
     */
    private String  store_id;

    /**
     * 商家id
     */
    private String  vender_id;

    /**
     * 门店价格
     */
    private String  store_price;

    /**
     * 门店划线价格
     */
    private String  store_price_l;

    public MainSearchProduct(JSONObject jsonObject) {
        JSONObject content = jsonObject.getJSONObject("Content");
        if (content != null) {
            this.extname = content.getString("extname") != null ? content.getString("extname") : "";
            this.warename = content.getString("warename") != null ? content.getString("warename") : "";
            this.WareExtendList = content.getString("WareExtendList") != null ? content.getString("WareExtendList") : "";
            this.color = content.getString("color") != null ? content.getString("color") : "";
        } else {
            this.extname = "";
            this.warename = "";
            this.WareExtendList = "";
            this.color = "";
        }

        this.brand_id = jsonObject.getString("brand_id") != null ? jsonObject.getString("brand_id") : "";

        JSONObject searchInfo = jsonObject.getJSONObject("search_info");
        if (searchInfo != null) {
            this.skuid = searchInfo.getString("skuid");
            this.price = searchInfo.getDouble("dredisprice");
        } else {
            this.skuid = null;
            this.price = null;
        }

        this.comment_num = jsonObject.getString("commentcount_fuzzy") != null ? jsonObject.getString("commentcount_fuzzy") : "";
        this.comment_good_rate = jsonObject.getString("good") != null ? jsonObject.getString("good") : "";
        this.shop_name = jsonObject.getString("shop_name") != null ? jsonObject.getString("shop_name") : "";

        JSONObject bSearch = jsonObject.getJSONObject("b_search");
        if (bSearch != null) {
            this.rank = bSearch.getInteger("pos_after_rank") != null ? bSearch.getInteger("pos_after_rank") : 100;
        } else {
            this.rank = 100;
        }

        //附近店家信息
        JSONObject nearbyStoreInfo = jsonObject.getJSONObject("NearbyStoreInfo");
        if(nearbyStoreInfo != null){
            this.store_timeliness = nearbyStoreInfo.getInteger("store_timeliness");
            //配送时效
            if(nearbyStoreInfo.containsKey("store_agingres")){
                this.agingtext = nearbyStoreInfo.getJSONObject("store_agingres").getString("agingtext") ;
            }
            this.store_id = nearbyStoreInfo.getString("store_id");
            //设置商家id
            this.vender_id = nearbyStoreInfo.getString("vender_id");
            //设置店铺里商品的skuid,因为有多个sku,这里取第一个和外层skuid一致
            JSONArray venderSkuList = nearbyStoreInfo.getJSONArray("sku_info");
            if(!venderSkuList.isEmpty()){
                //实时门店价（字段不存在时，用dredisprice做兜底）-中台
                this.store_price = venderSkuList.getJSONObject(0).getString("store_price");
                //门店划线价-中台
                this.store_price_l = venderSkuList.getJSONObject(0).getString("store_price_l");
            }
        }
    }

    public String getStore_price() {
        return store_price;
    }

    public void setStore_price(String store_price) {
        this.store_price = store_price;
    }

    public String getStore_price_l() {
        return store_price_l;
    }

    public void setStore_price_l(String store_price_l) {
        this.store_price_l = store_price_l;
    }

    public String getVender_id() {
        return vender_id;
    }

    public void setVender_id(String vender_id) {
        this.vender_id = vender_id;
    }

    public String getStore_id() {
        return store_id;
    }

    public void setStore_id(String store_id) {
        this.store_id = store_id;
    }

    public String getAgingtext() {
        return agingtext;
    }

    public void setAgingtext(String agingtext) {
        this.agingtext = agingtext;
    }

    public Integer getStore_timeliness() {
        return store_timeliness;
    }

    public void setStore_timeliness(Integer store_timeliness) {
        this.store_timeliness = store_timeliness;
    }

    public String getExtname() {
        return extname;
    }

    public void setExtname(String extname) {
        this.extname = extname;
    }

    public String getWarename() {
        return warename;
    }

    public void setWarename(String warename) {
        this.warename = warename;
    }

    public String getWareExtendList() {
        return WareExtendList;
    }

    public void setWareExtendList(String wareExtendList) {
        WareExtendList = wareExtendList;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBrand_id() {
        return brand_id;
    }

    public void setBrand_id(String brand_id) {
        this.brand_id = brand_id;
    }

    public String getSkuid() {
        return skuid;
    }

    public void setSkuid(String skuid) {
        this.skuid = skuid;
    }

    public String getComment_num() {
        return comment_num;
    }

    public void setComment_num(String comment_num) {
        this.comment_num = comment_num;
    }

    public String getComment_good_rate() {
        return comment_good_rate;
    }

    public void setComment_good_rate(String comment_good_rate) {
        this.comment_good_rate = comment_good_rate;
    }

    public String getShop_name() {
        return shop_name;
    }

    public void setShop_name(String shop_name) {
        this.shop_name = shop_name;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

}
