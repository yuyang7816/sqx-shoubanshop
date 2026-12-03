package com.sqx.app.base.enums;

import com.sqx.common.core.enums.IErrorCode;

/**
 * @author chengming
 * @since 2025/5/14
 *
 * app 异常
 */
public enum AppError implements IErrorCode {
    PHONE_NOT_REGISTER(350001, "请先注册账号"),
    ACCOUNT_ABNORMAL(350002, "账户状态异常"),
    PHONE_OR_PASSWORD_ERROR(350003, "手机号或密码错误"),
    VERIFY_CODE_ERROR(350004, "验证码不正确"),
    PHONE_REGISTERED(350005, "手机号已注册"),
    USER_NOT_FOUND(350006, "用户信息不存在"),
    UNSUPPORTED_CODE(350007, "不支持的业务代码"),
    CONFIG_NOT_FOUND(350008, "系统配置不存在"),
    INFO_NOT_FOUND(350009, "信息不存在"),
    SMS_TEMPLATE_NOT_FOUND(350010, "短信模板不存在"),
    WX_NEED_BIND_PHONE(350011, "请先绑定手机号"),
    OA_OAUTH_DISABLED(350012, "公众号授权登录未开启"),

    // 商城 10001~10099
    GOODS_NOT_FOUND(10001, "商品不存在"),
    GOODS_OFF_SHELF(10002, "商品已下架"),
    STOCK_NOT_ENOUGH(10003, "库存不足"),
    MALL_ORDER_NOT_FOUND(10004, "订单不存在"),
    MALL_ORDER_STATUS_ERROR(10005, "订单状态异常"),
    MALL_REFUND_NOT_FOUND(10006, "售后申请不存在"),
    MALL_REFUND_STATUS_ERROR(10007, "售后申请状态异常"),
    MALL_REFUND_ALREADY_EXISTS(10008, "该订单已有进行中的售后申请"),
    MALL_REFUND_ORDER_NOT_ALLOWED(10009, "当前订单状态不可申请售后"),
    MALL_BRAND_NOT_FOUND(10010, "品牌不存在"),
    MALL_BRAND_NAME_DUPLICATE(10011, "品牌名称已存在"),
    MALL_DIMENSION_NOT_FOUND(10012, "尺寸不存在"),
    MALL_DIMENSION_NAME_DUPLICATE(10013, "尺寸描述已存在"),
    MALL_CATEGORY_NOT_FOUND(10018, "分类不存在"),
    MALL_CATEGORY_NAME_DUPLICATE(10019, "分类名称已存在"),
    MALL_CATEGORY_CODE_DUPLICATE(10020, "分类编码已存在"),
    MALL_CATEGORY_CODE_INVALID(10021, "分类编码不能为空"),
    MALL_CATEGORY_CODE_IMMUTABLE(10022, "分类编码创建后不可修改"),
    MALL_CATEGORY_IN_USE(10023, "该分类下仍有商品，无法删除"),
    MALL_ORDER_LOGISTICS_NOT_AVAILABLE(10014, "暂无物流信息"),
    MALL_REFUND_REJECTED_NO_REAPPLY(10015, "该订单售后已被拒绝，无法再次申请"),
    MALL_REFUND_COMPLETED_NOT_ALLOWED(10016, "已确认收货的订单不可申请售后"),
    MALL_REFUND_UNSHIPPED_USE_CANCEL(10017, "未发货订单请取消订单，系统将自动退款"),
    COUPON_NOT_AVAILABLE(10101, "优惠券不可用"),
    COUPON_THRESHOLD_NOT_MET(10102, "未达到优惠券使用门槛"),
    COUPON_TEMPLATE_NOT_FOUND(10103, "优惠券模板不存在"),
    COUPON_TEMPLATE_CANNOT_DELETE(10104, "券模板已有领取记录，不可删除"),
    COUPON_ALREADY_RECEIVED(10105, "您已领取过该优惠券"),

    // 抽奖 10201~10299
    PACK_NOT_FOUND(10201, "套系不存在"),
    BOX_SOLD_OUT(10202, "该箱已抽完"),
    DRAW_DUPLICATE_PENDING(10203, "请先处理重复赏品"),
    DRAW_ORDER_NOT_FOUND(10204, "抽奖订单不存在"),
    DRAW_ORDER_STATUS_ERROR(10205, "抽奖订单状态异常"),
    DRAW_RESULT_NOT_FOUND(10206, "抽奖结果不存在"),
    DRAW_RESULT_ALREADY_CHOSEN(10207, "重复赏品已处理"),
    INVALID_DRAW_COUNT(10208, "不支持的抽数档位"),
    PLUS_PRIZE_ITEM_NOT_FOUND(10209, "奖品不存在"),
    PLUS_PROBABILITY_EXCEED(10210, "奖品概率总和不能超过100%"),
    PLUS_DRAW_TIER_NOT_FOUND(10215, "抽数档位不存在"),
    PLUS_DRAW_TIER_DUPLICATE(10216, "该抽数档位已存在"),
    PLUS_GRADE_INVALID(10214, "赏等必须为欧皇款、隐藏款或基础款"),
    FAN_PRIZE_ITEM_NOT_FOUND(10211, "箱内奖品不存在"),
    BOX_NOT_FOUND(10212, "箱不存在"),
    FAN_DRAW_TIER_NOT_FOUND(10217, "抽数档位不存在"),
    FAN_DRAW_TIER_DUPLICATE(10218, "该抽数档位已存在"),
    BOX_DISABLED(10219, "该箱已禁用"),
    FAN_ALL_NOT_UNLOCKED(10220, "ALL档尚未解锁"),
    DRAW_SYSTEM_BUSY(10213, "系统繁忙，请稍后重试"),

    // 赏袋 10301~10399
    CABINET_ITEM_NOT_FOUND(10301, "赏品不存在"),
    CABINET_ITEM_STATUS_ERROR(10302, "赏品状态异常"),
    DELIVERY_APPLY_NOT_FOUND(10303, "发货申请不存在"),
    DELIVERY_FREIGHT_NOT_REQUIRED(10304, "无需支付运费"),
    DELIVERY_FREIGHT_ALREADY_PAID(10305, "运费已支付"),
    DELIVERY_APPLY_STATUS_ERROR(10306, "发货申请状态异常"),
    DELIVERY_APPLY_NOT_READY(10307, "发货申请尚未就绪，请等待用户支付运费"),
    DELIVERY_APPLY_CANNOT_CANCEL(10308, "当前发货申请不可取消"),
    DELIVERY_APPLY_ITEM_DUPLICATE(10309, "所选赏品已在其他发货申请中"),

    // 收货地址 10401~10499
    ADDRESS_LIMIT_EXCEEDED(10401, "收货地址数量已达上限"),

    // 账号/内容 10501~10599
    CANCEL_ACCOUNT_NOT_FOUND(10501, "注销申请不存在"),
    CANCEL_ACCOUNT_STATUS_ERROR(10502, "注销申请状态异常"),
    HELP_CATEGORY_NOT_FOUND(10503, "帮助分类不存在"),
    HELP_CATEGORY_HAS_ARTICLES(10504, "分类下仍有文章，不可删除"),
    FEEDBACK_NOT_FOUND(10505, "反馈记录不存在"),

    // 福利 3514xx
    WELFARE_TASK_NOT_FOUND(351401, "任务不存在"),
    WELFARE_TASK_NOT_CLAIMABLE(351402, "任务不可领取"),
    WELFARE_TASK_ALREADY_COMPLETED(351403, "任务已完成"),
    WELFARE_TASK_NOT_COMPLETED(351404, "任务未完成"),
    WELFARE_TASK_CODE_DUPLICATE(351405, "任务编码已存在"),
    WELFARE_TASK_LOCKED(351406, "任务未解锁，请先完成上一阶段任务"),
    WELFARE_TASK_CODE_UNSUPPORTED(351407, "任务编码无效，仅支持项目已实现的功能任务"),
    WELFARE_TASK_CATEGORY_NOT_FOUND(351408, "任务类型不存在"),
    WELFARE_TASK_CATEGORY_INVALID(351409, "任务类型无效"),
    WELFARE_TASK_CATEGORY_COUNT_INVALID(351410, "任务类型固定为3种，不可增删"),
    WELFARE_TURNTABLE_NO_CHANCE(351411, "转盘次数不足"),
    WELFARE_TURNTABLE_PRIZE_EMPTY(351412, "转盘奖品未配置"),
    WELFARE_TURNTABLE_PRIZE_NOT_FOUND(351413, "转盘奖品不存在"),
    WELFARE_TURNTABLE_TYPE_NOT_FOUND(351414, "转盘类型不存在"),
    WELFARE_TURNTABLE_TYPE_INVALID(351415, "转盘类型无效"),
    WELFARE_TURNTABLE_TYPE_COUNT_INVALID(351416, "转盘类型固定为3种，不可增删"),
    WELFARE_CDK_NOT_FOUND(351420, "兑换码不存在"),
    WELFARE_CDK_NOT_AVAILABLE(351421, "兑换码不可用"),
    WELFARE_CDK_ALREADY_REDEEMED(351422, "兑换码已兑换"),
    WELFARE_CDK_EXPIRED(351423, "兑换码已过期"),
    WELFARE_CDK_EXHAUSTED(351426, "兑换码已被领完"),
    WELFARE_CDK_DISABLED(351427, "兑换码已停用"),
    WELFARE_CDK_NOT_STARTED(351428, "兑换码尚未生效"),
    WELFARE_CDK_CODE_DUPLICATE(351424, "兑换码已存在"),
    WELFARE_CDK_CANNOT_DELETE(351425, "兑换码已有兑换记录，不可删除"),
    WELFARE_HOUSE_NOT_FOUND(351430, "赏屋不存在"),
    WELFARE_HOUSE_NOT_RUNNING(351431, "赏屋未在进行中"),
    WELFARE_HOUSE_ALREADY_JOINED(351432, "已参与该赏屋"),
    WELFARE_DEMON_ITEM_NOT_FOUND(351433, "魔王柜赏品不存在"),
    WELFARE_DEMON_ITEM_STATUS_ERROR(351434, "魔王柜赏品状态异常"),
    WELFARE_DEMON_ITEM_NOT_OWNER(351435, "魔王柜赏品不属于当前用户"),
    WELFARE_HOUSE_ALREADY_ENDED(351436, "赏屋已结束"),
    WELFARE_HOUSE_NO_PARTICIPANT(351437, "暂无参与者，无法开奖"),
    WELFARE_HOUSE_NO_PRIZE(351438, "赏屋未配置奖品"),
    WELFARE_HOUSE_NOT_CREATOR(351439, "仅创建者可操作该赏屋"),
    WELFARE_HOUSE_CANNOT_DELETE(351440, "仅草稿状态赏屋可删除"),
    WELFARE_HOUSE_DRAW_TIME_REQUIRED(351441, "请选择开奖时间"),
    WELFARE_HOUSE_DRAW_TIME_INVALID(351442, "开奖时间需晚于当前时间"),
    WELFARE_HOUSE_PASSWORD_REQUIRED(351443, "请输入房间密码"),
    WELFARE_HOUSE_PASSWORD_ERROR(351444, "房间密码错误"),
    WELFARE_HOUSE_CREATOR_CANNOT_JOIN(351445, "发布者不能参与自己的赏屋"),

    // PLUS币 35145x
    PLUS_COIN_BALANCE_NOT_ENOUGH(351450, "PLUS币余额不足"),
    PLUS_COIN_AMOUNT_INVALID(351451, "PLUS币数量无效"),
    PLUS_COIN_EXCHANGE_DAILY_LIMIT(351452, "今日兑换次数已达上限"),
    PLUS_COIN_EXCHANGE_NOT_AVAILABLE(351453, "兑换项不可用"),
    PLUS_COIN_FREIGHT_FULL_ONLY(351454, "PLUS币抵扣不可用"),

    ;

    private final Integer code;
    private final String message;

    AppError(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
