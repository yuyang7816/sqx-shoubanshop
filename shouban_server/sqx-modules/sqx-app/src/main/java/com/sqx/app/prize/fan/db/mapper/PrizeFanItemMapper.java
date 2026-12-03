package com.sqx.app.prize.fan.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.prize.fan.domain.entity.PrizeFanItem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface PrizeFanItemMapper extends BaseMapper<PrizeFanItem> {

    /**
     * 乐观锁扣减库存：仅当 remain_qty >= deductQty 时更新。
     *
     * @return 影响行数，0 表示库存不足或并发冲突
     */
    @Update("UPDATE tb_prize_fan_item SET remain_qty = remain_qty - #{deductQty}, update_time = NOW() "
            + "WHERE id = #{itemId} AND remain_qty >= #{deductQty}")
    int deductRemainQty(@Param("itemId") Long itemId, @Param("deductQty") int deductQty);
}
