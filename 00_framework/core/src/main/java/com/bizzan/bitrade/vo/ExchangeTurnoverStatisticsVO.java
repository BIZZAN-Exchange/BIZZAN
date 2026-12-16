package com.bizzan.bitrade.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 币币成交统计VO
 * 用于exchange_turnover_statistics集合的聚合查询结果映射
 */
@Data
@ToString
public class ExchangeTurnoverStatisticsVO {

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date date;

    /**
     * 交易区币种（基准币）
     */
    private String baseSymbol;

    /**
     * 平台币种（交易币）
     */
    private String coinSymbol;

    /**
     * 成交量
     */
    private BigDecimal amount = BigDecimal.ZERO;

    /**
     * 成交额
     */
    private BigDecimal money = BigDecimal.ZERO;
}
