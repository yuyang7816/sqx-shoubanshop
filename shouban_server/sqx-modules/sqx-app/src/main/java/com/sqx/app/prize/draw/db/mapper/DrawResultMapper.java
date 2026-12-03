package com.sqx.app.prize.draw.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.prize.draw.domain.entity.DrawResult;
import com.sqx.app.prize.plus.domain.vo.PlusWinBroadcastRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DrawResultMapper extends BaseMapper<DrawResult> {

    @Select("SELECT u.user_name AS userName, dr.grade AS grade, dr.create_time AS createTime "
            + "FROM tb_draw_result dr "
            + "INNER JOIN tb_draw_order o ON dr.draw_order_id = o.id "
            + "INNER JOIN tb_user u ON dr.user_id = u.user_id "
            + "WHERE o.draw_type = 1 AND o.pack_id = #{packId} "
            + "AND dr.grade IN ('欧皇款', '隐藏款') "
            + "ORDER BY dr.create_time DESC LIMIT 20")
    List<PlusWinBroadcastRow> listRecentPlusBroadcast(@Param("packId") Long packId);
}
