package com.sqx.app.prize.plus.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.prize.plus.domain.entity.PrizePlusItem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface PrizePlusItemMapper extends BaseMapper<PrizePlusItem> {

    /**
     * 扣减有限库存：stock 为 null 时不应调用。
     *
     * @return 影响行数，0 表示库存不足或并发冲突
     */
    @Update("UPDATE tb_prize_plus_item SET stock = stock - #{deductQty}, update_time = NOW() "
            + "WHERE id = #{itemId} AND stock IS NOT NULL AND stock >= #{deductQty}")
    int deductStock(@Param("itemId") Long itemId, @Param("deductQty") int deductQty);
}
