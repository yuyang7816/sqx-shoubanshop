package com.sqx.app.mall.order.support;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsTrackVo;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;
import com.sqx.common.core.utils.http.OkHttpUtil;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.mapper.SysConfigDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 按快递公司与单号查询物流轨迹，供商城订单与赏袋发货复用。
 */
@Slf4j
@Component
public class ExpressLogisticsQuerySupport {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String DEFAULT_ALIYUN_EXPRESS_API_URL = "https://wuliu.market.alicloudapi.com/kdi";
    private static final String QUERY_TIP_NOT_CONFIGURED = "暂未配置物流查询服务，当前展示订单基础物流信息";
    private static final String QUERY_TIP_QUERY_FAILED = "暂无法同步实时物流轨迹，请复制运单号到快递公司官网或客服查询";

    private static final Map<String, String> ALIYUN_COMPANY_CODE_MAP = new LinkedHashMap<>();

    static {
        ALIYUN_COMPANY_CODE_MAP.put("顺丰速运", "sf");
        ALIYUN_COMPANY_CODE_MAP.put("顺丰", "sf");
        ALIYUN_COMPANY_CODE_MAP.put("中通快递", "zto");
        ALIYUN_COMPANY_CODE_MAP.put("中通", "zto");
        ALIYUN_COMPANY_CODE_MAP.put("圆通速递", "yto");
        ALIYUN_COMPANY_CODE_MAP.put("圆通", "yto");
        ALIYUN_COMPANY_CODE_MAP.put("韵达快递", "yd");
        ALIYUN_COMPANY_CODE_MAP.put("韵达", "yd");
        ALIYUN_COMPANY_CODE_MAP.put("申通快递", "sto");
        ALIYUN_COMPANY_CODE_MAP.put("申通", "sto");
        ALIYUN_COMPANY_CODE_MAP.put("EMS", "ems");
        ALIYUN_COMPANY_CODE_MAP.put("邮政快递包裹", "yzpy");
        ALIYUN_COMPANY_CODE_MAP.put("邮政", "yzpy");
        ALIYUN_COMPANY_CODE_MAP.put("京东物流", "jd");
        ALIYUN_COMPANY_CODE_MAP.put("京东", "jd");
        ALIYUN_COMPANY_CODE_MAP.put("极兔速递", "jt");
        ALIYUN_COMPANY_CODE_MAP.put("极兔", "jt");
        ALIYUN_COMPANY_CODE_MAP.put("德邦快递", "db");
        ALIYUN_COMPANY_CODE_MAP.put("德邦", "db");
    }

    @Resource
    private SysConfigDao sysConfigDao;

    public MallOrderLogisticsVo buildLogistics(String referenceNo,
                                               String expressCompany,
                                               String expressNo,
                                               boolean signed,
                                               String statusText,
                                               LocalDateTime shipTime,
                                               LocalDateTime finishTime) {
        return buildLogistics(referenceNo, expressCompany, expressNo, null, signed, statusText, shipTime, finishTime);
    }

    public MallOrderLogisticsVo buildLogistics(String referenceNo,
                                               String expressCompany,
                                               String expressNo,
                                               String receiverPhone,
                                               boolean signed,
                                               String statusText,
                                               LocalDateTime shipTime,
                                               LocalDateTime finishTime) {
        LocalDateTime effectiveShipTime = shipTime == null ? LocalDateTime.now() : shipTime;
        String appCode = resolveAliyunExpressAppCode();
        List<MallOrderLogisticsTrackVo> tracks = queryAliyunTracks(expressCompany, expressNo, receiverPhone, signed);
        boolean thirdPartyQuery = !tracks.isEmpty();
        String queryTip = null;
        if (!thirdPartyQuery) {
            if (StringUtils.isBlank(appCode)) {
                queryTip = QUERY_TIP_NOT_CONFIGURED;
            } else {
                queryTip = QUERY_TIP_QUERY_FAILED;
            }
            tracks = buildBasicTracks(expressCompany, expressNo, effectiveShipTime, finishTime, signed);
        }

        MallOrderLogisticsVo vo = new MallOrderLogisticsVo();
        vo.setOrderNo(referenceNo);
        vo.setExpressCompany(expressCompany);
        vo.setExpressNo(expressNo);
        vo.setSigned(signed);
        vo.setThirdPartyQuery(thirdPartyQuery);
        vo.setQueryTip(queryTip);
        vo.setStatusText(StringUtils.defaultIfBlank(statusText, signed ? "已签收" : "运输中"));
        vo.setTracks(tracks);
        return vo;
    }

    private List<MallOrderLogisticsTrackVo> queryAliyunTracks(String expressCompany,
                                                              String expressNo,
                                                              String receiverPhone,
                                                              boolean signed) {
        String appCode = resolveAliyunExpressAppCode();
        if (StringUtils.isBlank(appCode) || StringUtils.isBlank(expressNo)) {
            return Collections.emptyList();
        }

        String apiUrl = StringUtils.defaultIfBlank(
                getConfigValue(SysConfigConstant.Sys.ALIYUN_EXPRESS_API_URL),
                DEFAULT_ALIYUN_EXPRESS_API_URL
        );
        Map<String, String> headers = new java.util.HashMap<>();
        headers.put("Authorization", "APPCODE " + appCode);
        Map<String, String> params = new java.util.HashMap<>();
        String companyCode = resolveCompanyCode(expressCompany);
        params.put("no", buildTrackingNo(expressNo, companyCode, receiverPhone));
        if (StringUtils.isNotBlank(companyCode)) {
            params.put("type", companyCode);
        }

        try {
            String responseBody = OkHttpUtil.doGet(apiUrl, params, headers);
            if (StringUtils.isBlank(responseBody)) {
                return Collections.emptyList();
            }
            JSONObject responseJson = JSONObject.parseObject(responseBody);
            if (responseJson == null) {
                return Collections.emptyList();
            }
            String status = StringUtils.defaultString(responseJson.getString("status"));
            if (!"0".equals(status)) {
                log.warn("阿里云物流查询失败 expressNo={} status={} msg={}",
                        expressNo, status, responseJson.getString("msg"));
                return Collections.emptyList();
            }
            JSONObject result = responseJson.getJSONObject("result");
            JSONArray list = result != null ? result.getJSONArray("list") : null;
            if (list == null || list.isEmpty()) {
                return Collections.emptyList();
            }
            List<MallOrderLogisticsTrackVo> tracks = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                JSONObject item = list.getJSONObject(i);
                if (item == null) {
                    continue;
                }
                MallOrderLogisticsTrackVo track = new MallOrderLogisticsTrackVo();
                track.setTime(item.getString("time"));
                track.setContent(item.getString("status"));
                tracks.add(track);
            }
            return normalizeAliyunTracks(tracks, signed);
        } catch (Exception e) {
            log.warn("查询阿里云物流失败 expressNo={}", expressNo, e);
            return Collections.emptyList();
        }
    }

    private String buildTrackingNo(String expressNo, String companyCode, String receiverPhone) {
        if (!"sf".equals(companyCode) || StringUtils.isBlank(receiverPhone) || StringUtils.contains(expressNo, ":")) {
            return expressNo;
        }
        String digits = receiverPhone.replaceAll("\\D", "");
        if (digits.length() < 4) {
            return expressNo;
        }
        return expressNo + ":" + digits.substring(digits.length() - 4);
    }

    private List<MallOrderLogisticsTrackVo> normalizeAliyunTracks(List<MallOrderLogisticsTrackVo> tracks, boolean signed) {
        if (tracks.isEmpty()) {
            return tracks;
        }
        List<MallOrderLogisticsTrackVo> normalized = new ArrayList<>();
        for (MallOrderLogisticsTrackVo item : tracks) {
            if (item == null || StringUtils.isBlank(item.getContent())) {
                continue;
            }
            if (!signed && StringUtils.contains(item.getContent(), "签收")) {
                continue;
            }
            normalized.add(item);
        }
        return normalized;
    }

    private List<MallOrderLogisticsTrackVo> buildBasicTracks(String expressCompany,
                                                             String expressNo,
                                                             LocalDateTime shipTime,
                                                             LocalDateTime finishTime,
                                                             boolean signed) {
        List<MallOrderLogisticsTrackVo> tracks = new ArrayList<>();
        if (signed) {
            tracks.add(track("订单已完成签收", finishTime != null ? finishTime : shipTime));
        }
        tracks.add(track(
                "包裹已发出（" + StringUtils.defaultString(expressCompany, "快递公司")
                        + " " + StringUtils.defaultString(expressNo, "") + "）",
                shipTime
        ));
        tracks.add(track("商家已发货，等待快递公司揽收", shipTime.minusMinutes(30)));
        Collections.reverse(tracks);
        return tracks;
    }

    private MallOrderLogisticsTrackVo track(String content, LocalDateTime time) {
        MallOrderLogisticsTrackVo item = new MallOrderLogisticsTrackVo();
        item.setContent(content);
        item.setTime(time == null ? "" : FORMATTER.format(time));
        return item;
    }

    private String resolveAliyunExpressAppCode() {
        for (String key : Arrays.asList(
                SysConfigConstant.Sys.ALIYUN_EXPRESS_APP_CODE,
                "aliyun_express_appcode",
                "阿里云快递查询AppCode"
        )) {
            String value = getConfigValue(key);
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        SysConfigEntity config = sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
                .like(SysConfigEntity::getRemark, "阿里云快递")
                .eq(SysConfigEntity::getParamKey, SysConfigConstant.Sys.ALIYUN_EXPRESS_APP_CODE)
                .last("limit 1"));
        if (config != null && StringUtils.isNotBlank(config.getParamValue())) {
            return config.getParamValue().trim();
        }
        config = sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
                .like(SysConfigEntity::getRemark, "阿里云快递")
                .last("limit 1"));
        return config != null ? StringUtils.trimToEmpty(config.getParamValue()) : "";
    }

    private String resolveCompanyCode(String companyName) {
        if (StringUtils.isBlank(companyName)) {
            return null;
        }
        String trimmed = companyName.trim();
        if (ALIYUN_COMPANY_CODE_MAP.containsKey(trimmed)) {
            return ALIYUN_COMPANY_CODE_MAP.get(trimmed);
        }
        for (Map.Entry<String, String> entry : ALIYUN_COMPANY_CODE_MAP.entrySet()) {
            if (trimmed.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String getConfigValue(String key) {
        SysConfigEntity config = sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, key)
                .last("limit 1"));
        return config != null ? StringUtils.trimToEmpty(config.getParamValue()) : "";
    }
}
