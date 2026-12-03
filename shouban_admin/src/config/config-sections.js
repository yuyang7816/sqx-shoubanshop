export const CUSTOMER_MODE_OPTIONS = [
  { label: '企业微信', value: '1' },
  { label: '电话', value: '2' },
  { label: '微信二维码', value: '4' },
  { label: '在线IM', value: '5' },
]

/**
 * 配置分组定义。新增系统级配置页：
 * 1. 在此文件 CONFIG_SECTIONS 增加 section
 * 2. 在 SystemConfigView 增加对应 Tab，并在此引用 sectionId
 * 侧栏由 routes.js 驱动，无需写 sys_menu SQL。
 */
export const FILE_STORAGE_OPTIONS = [
  { label: '本地', value: 'local' },
  { label: '阿里云 OSS', value: 'ali' },
]

export const SMS_PROVIDER_OPTIONS = [
  { label: '本地模拟（联调）', value: 'mock' },
  { label: '腾讯云', value: '1' },
  { label: '阿里云', value: '2' },
  { label: '短信宝', value: '3' },
]

/** @typedef {{ key:string, label:string, type?:string, placeholder?:string, note?:string, options?:Array<{label:string,value:string}> }} ConfigField */

/** 功能开关列表：新增开关请同步追加到 feature-switches section */
/** @type {ConfigField[]} */
export const FEATURE_SWITCHES = [
  {
    key: 'sys_oa_oauth_enabled',
    label: '公众号授权登录',
    type: 'switch',
    note: '关闭时微信内置浏览器不展示公众号授权登录与微信/支付宝在线支付',
  },
  {
    key: 'sys_newbie_guide_enabled',
    label: '新手引导',
    type: 'switch',
    note: '是否开启首页新手引导',
  },
  {
    key: 'plus_coin_draw_enabled',
    label: '抽奖 PLUS 币抵扣',
    type: 'switch',
    note: '是否允许抽奖时使用 PLUS 币抵扣',
  },
]

/** 系统配置页独立 Tab 管理的 section（对应键不会出现在「系统参数」列表） */
export const SYSTEM_CONFIG_TAB_SECTIONS = ['feature-switches', 'file-storage', 'sms-settings']

/** @type {Record<string, { title:string, description?:string, embeddedCompact?:boolean, settings: ConfigField[] }>} */
export const CONFIG_SECTIONS = {
  'feature-switches': {
    title: '开关配置',
    description: '小程序与业务功能开关，切换后立即刷新配置缓存',
    embeddedCompact: true,
    settings: FEATURE_SWITCHES,
  },
  'mall-freight': {
    title: '商城运费设置',
    description: '商城订单运费与赏袋发货运费规则',
    settings: [
      { key: 'mall_freight_base', label: '商城基础运费（元）', type: 'number' },
      { key: 'mall_freight_free_amount', label: '商城包邮门槛（元）', type: 'number' },
      { key: 'cabinet_freight_base', label: '赏袋发货基础运费（元）', type: 'number' },
      { key: 'cabinet_freight_free_count', label: '赏袋包邮件数', type: 'number' },
    ],
  },
  logistics: {
    title: '物流查询',
    description: '阿里云快递查询配置，查询失败时自动展示模拟轨迹',
    settings: [
      { key: 'aliyun_express_appcode', label: '阿里云快递 AppCode', type: 'text' },
      {
        key: 'aliyun_express_api_url',
        label: '阿里云快递接口地址',
        type: 'text',
        placeholder: 'https://wuliu.market.alicloudapi.com/kdi',
      },
    ],
  },
  invite: {
    title: '邀请配置',
    description: '用户端邀请页展示文案、分享素材、奖励规则与全局分佣比例',
    settings: [
      { key: 'sys_invite_subtitle', label: '活动副标题', type: 'text', placeholder: '如：PLUS 推广官计划' },
      { key: 'sys_invite_title', label: '活动主标题', type: 'text', placeholder: '如：邀请好友，共享福利' },
      { key: 'sys_invite_intro', label: '活动说明', type: 'textarea', placeholder: '邀请页与福利页推广说明' },
      { key: 'sys_invite_invitee_reward', label: '被邀请人福利说明', type: 'text' },
      { key: 'sys_invite_text', label: '邀请分享文案', type: 'text', note: '用户复制分享、生成海报时使用的邀请语文案前缀' },
      {
        key: 'sys_invite_share_domain',
        label: 'H5 分享域名',
        type: 'text',
        placeholder: 'https://你的域名',
        note: '文案推广/海报二维码/链接邀请使用的 H5 访问域名（不含 # 路径）',
      },
      { key: 'sys_invite_poster', label: '邀请分享海报背景', type: 'image', note: '用户端「分享海报」生成的背景图，建议 750×1334' },
      { key: 'sys_invite_banner', label: '邀请页顶部 Banner', type: 'image', note: '邀请好友页顶部展示图，可与海报分别配置' },
      {
        key: 'invite_register_reward',
        label: '注册奖励 PLUS 币',
        type: 'number',
        note: '邀请人与被邀请人注册成功后各获得',
      },
      {
        key: 'invite_first_mall_order_reward',
        label: '首单奖励 PLUS 币',
        type: 'number',
        note: '被邀请人首笔商城订单支付后，邀请人获得',
      },
      {
        key: 'invite_plus_draw_reward',
        label: '抽奖奖励 PLUS 币',
        type: 'number',
        note: '被邀请人 PLUS 赏抽奖支付后，邀请人获得',
      },
      {
        key: 'biz_referral_commission_rate',
        label: '一级分佣比例',
        type: 'number',
        note: '例如 0.05 表示 5%，用户未单独设置时使用此比例',
      },
      {
        key: 'biz_referral_commission_rate_level2',
        label: '二级分佣比例',
        type: 'number',
        note: '例如 0.02 表示 2%，下下级好友订单分佣时使用',
      },
    ],
  },
  'customer-service': {
    title: '客服配置',
    description: '小程序端客服展示方式与联系方式',
    settings: [
      { key: 'sys_customer_mode', label: '客服模式', type: 'select', options: CUSTOMER_MODE_OPTIONS },
      {
        key: 'sys_customer_phone',
        label: '客服电话',
        type: 'text',
        placeholder: '用户拨打的客服电话',
        showWhenModes: ['2'],
      },
      {
        key: 'sys_customer_wx_number',
        label: '客服微信号',
        type: 'text',
        placeholder: '展示给用户复制的微信号',
        showWhenModes: ['4'],
      },
      {
        key: 'sys_customer_qrcode',
        label: '客服二维码',
        type: 'image',
        showWhenModes: ['4'],
      },
      {
        key: 'sys_customer_corp_id',
        label: '企业微信 CorpId',
        type: 'text',
        showWhenModes: ['1'],
      },
      {
        key: 'sys_customer_link',
        label: '企业微信客服链接',
        type: 'text',
        showWhenModes: ['1'],
      },
      {
        key: 'sys_customer_im_welcome',
        label: '在线IM欢迎语',
        type: 'textarea',
        placeholder: '用户进入内置聊天页时展示的欢迎语',
        showWhenModes: ['5'],
        note: '在线 IM 使用项目内置 WebSocket 聊天，无需配置外部地址；管理员在「运营配置 → 在线客服」与用户实时沟通',
      },
    ],
  },
  'newbie-guide': {
    title: '新人攻略',
    description: '首页「新人攻略」页面正文内容',
    settings: [
      {
        key: 'sys_newbie_guide_content',
        label: '攻略正文',
        type: 'richtext',
        note: '支持富文本，建议按「步骤说明 + 常见问题」组织内容',
      },
    ],
  },
  'official-group': {
    title: '扫码进群',
    description: '首页左侧推广图点击后弹出的官方交流群二维码与文案',
    settings: [
      {
        key: 'sys_official_group_qrcode',
        label: '官方交流群二维码',
        type: 'image',
        note: '首页点击「扫码进群」后弹窗中展示的群二维码',
      },
      {
        key: 'sys_official_group_title',
        label: '进群弹窗主标题',
        type: 'text',
        placeholder: '如：加入官方交流群',
      },
      {
        key: 'sys_official_group_subtitle',
        label: '进群弹窗副标题',
        type: 'text',
        placeholder: '如：超多惊喜等着你',
      },
      {
        key: 'sys_official_group_tips',
        label: '进群弹窗说明',
        type: 'textarea',
        placeholder: '每行一条说明，如：1.套系上新资讯抢先知',
      },
    ],
  },
  'file-storage': {
    title: '文件存储',
    description: '上传文件存储方式与访问域名（系统级配置）',
    embeddedCompact: true,
    settings: [
      { key: 'file_storage_type', label: '文件存储平台', type: 'select', options: FILE_STORAGE_OPTIONS },
      { key: 'file_local_upload_path', label: '本地上传目录', type: 'text', placeholder: '/upload' },
      { key: 'file_endpoint', label: 'OSS Endpoint', type: 'text', placeholder: 'https://oss-cn-beijing.aliyuncs.com' },
      { key: 'file_bucket', label: 'OSS Bucket', type: 'text' },
      { key: 'file_ali_oss_accessKeyId', label: 'OSS AccessKeyId', type: 'text' },
      { key: 'file_ali_oss_secretAccessKey', label: 'OSS SecretAccessKey', type: 'password' },
      { key: 'file_cdn_domain', label: 'OSS CDN 域名', type: 'text', placeholder: 'https://tu.mianyazuju.com' },
      { key: 'file_public_base_url', label: '本地上传公网前缀', type: 'text', placeholder: '仅 local 模式' },
      { key: 'sys_h5_domain', label: 'H5 资源域名', type: 'text', placeholder: 'https://tu.mianyazuju.com' },
    ],
  },
  'sms-settings': {
    title: '短信平台',
    description: '验证码短信发送平台与账号配置（系统级配置）',
    embeddedCompact: true,
    settings: [
      { key: 'sms_provider', label: '短信平台', type: 'select', options: SMS_PROVIDER_OPTIONS },
      { key: 'sys_server_name', label: '短信签名名称', type: 'text', placeholder: '如：手办商城' },
      { key: 'sms_smsbao_username', label: '短信宝用户名', type: 'text' },
      { key: 'sms_smsbao_password', label: '短信宝密码', type: 'password' },
      { key: 'sms_ali_access_key', label: '阿里云 AccessKeyId', type: 'text' },
      { key: 'sms_ali_access_secret', label: '阿里云 AccessSecret', type: 'password' },
    ],
  },
  'prot-user': {
    title: '用户服务协议',
    description: '小程序「用户协议」页面展示内容',
    settings: [{ key: 'prot_user', label: '用户服务协议', type: 'richtext' }],
  },
  'prot-privacy': {
    title: '隐私政策',
    description: '小程序「隐私政策」页面展示内容',
    settings: [{ key: 'prot_privacy', label: '隐私政策', type: 'richtext' }],
  },
  'prot-delivery': {
    title: '发货须知',
    description: '赏袋发货相关说明文案',
    settings: [{ key: 'prot_delivery', label: '发货须知', type: 'richtext' }],
  },
  'prot-plus-draw': {
    title: 'PLUS赏说明',
    description: 'PLUS赏玩法说明',
    settings: [{ key: 'prot_plus_draw', label: 'PLUS赏说明', type: 'richtext' }],
  },
  'prot-fan-draw': {
    title: '一番赏说明',
    description: '一番赏玩法说明',
    settings: [{ key: 'prot_fan_draw', label: '一番赏说明', type: 'richtext' }],
  },
  about: {
    title: '关于我们',
    description: '「关于我们」页面展示内容',
    settings: [{ key: 'sys_about_me', label: '关于我们', type: 'richtext' }],
  },
}

export function getConfigSection(sectionId) {
  return CONFIG_SECTIONS[sectionId] || null
}

/** 系统配置页各 Tab 已接管的 paramKey 集合，用于从「系统参数」列表中隐藏 */
export function getSystemConfigTabKeys() {
  const keys = SYSTEM_CONFIG_TAB_SECTIONS.flatMap((sectionId) => {
    const section = CONFIG_SECTIONS[sectionId]
    return (section?.settings || []).map((item) => item.key)
  })
  return new Set(keys)
}
