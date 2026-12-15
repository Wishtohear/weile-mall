import sheep from '@/sheep';

/**
 * 邀请海报（分销推广 / 邀请二维码）
 *
 * 不依赖缺失的静态背景图：使用纯色背景 + 文字/头像 + 内置二维码绘制。
 * 二维码内容为带 spm（分享者 id）的分享链接，扫码/长按识别即可绑定上下级关系。
 */
const invite = (poster) => {
  const width = poster.width;
  const info = sheep.$store('user').userInfo || {};
  const shareInfo = poster.shareInfo || {};
  const qrValue = shareInfo.link || shareInfo.path || '';
  const nickname = info.nickname || '威勒好友';

  const list = [
    {
      name: 'brand',
      type: 'text',
      val: '威勒商城',
      x: width / 2,
      y: width * 0.12,
      paintbrushProps: {
        textAlign: 'center',
        fillStyle: '#1A1A1A',
        font: {
          fontSize: 24,
          fontWeight: 'bold',
          fontFamily: 'sans-serif',
        },
      },
    },
    {
      name: 'slogan',
      type: 'text',
      val: '全空间·饰面系统',
      x: width / 2,
      y: width * 0.22,
      paintbrushProps: {
        textAlign: 'center',
        fillStyle: '#999999',
        font: {
          fontSize: 13,
          fontFamily: 'sans-serif',
        },
      },
    },
    {
      name: 'inviteTitle',
      type: 'text',
      val: '邀请您一起体验',
      x: width / 2,
      y: width * 0.34,
      paintbrushProps: {
        textAlign: 'center',
        fillStyle: '#333333',
        font: {
          fontSize: 18,
          fontWeight: 'bold',
          fontFamily: 'sans-serif',
        },
      },
    },
  ];

  // 头像（有才画，避免空地址导致绘制失败）
  if (info.avatar) {
    list.push({
      name: 'avatar',
      type: 'image',
      val: sheep.$url.cdn(info.avatar),
      x: width * 0.4,
      y: width * 0.43,
      width: width * 0.2,
      height: width * 0.2,
      d: width * 0.2,
    });
  }

  list.push({
    name: 'nickname',
    type: 'text',
    val: nickname,
    x: width / 2,
    y: width * (info.avatar ? 0.68 : 0.46),
    paintbrushProps: {
      textAlign: 'center',
      fillStyle: '#1A1A1A',
      font: {
        fontSize: 16,
        fontWeight: 'bold',
        fontFamily: 'sans-serif',
      },
    },
  });

  list.push({
    name: 'tip',
    type: 'text',
    val: '长按识别二维码，开启空间饰面之旅',
    x: width / 2,
    y: width * (info.avatar ? 0.76 : 0.54),
    paintbrushProps: {
      textAlign: 'center',
      fillStyle: '#999999',
      font: {
        fontSize: 12,
        fontFamily: 'sans-serif',
      },
    },
  });

  // 邀请二维码（内置 JS 生成，不依赖微信接口凭证）
  list.push({
    name: 'qrcode',
    type: 'qrcode',
    val: qrValue || 'https://mall.ichengle.top',
    x: width * 0.32,
    y: width * (info.avatar ? 0.84 : 0.62),
    size: width * 0.36,
  });

  // 背景：优先使用管理端配置的海报背景图（sys_config.mall.poster.bg）；未配置时降级纯色
  const bg = poster.bgImage ? sheep.$url.cdn(poster.bgImage) : '';

  return {
    // 无背景图 -> useCanvas 使用 backgroundColor 纯色背景；有背景图但加载失败也会降级纯色
    background: bg,
    backgroundColor: '#FDFAF3',
    width,
    height: Math.round(width * (info.avatar ? 1.55 : 1.3)),
    list,
  };
};

export default invite;
