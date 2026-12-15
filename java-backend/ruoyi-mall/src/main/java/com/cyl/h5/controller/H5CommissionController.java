package com.cyl.h5.controller;

import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.mkt.domain.entity.CommissionLog;
import com.cyl.manager.mkt.domain.entity.Distributor;
import com.cyl.manager.mkt.domain.entity.Withdraw;
import com.cyl.manager.mkt.domain.vo.AgentInfoVO;
import com.cyl.manager.mkt.service.DistributionService;
import com.cyl.manager.mkt.service.WithdrawService;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.mapper.MemberMapper;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.github.pagehelper.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 分销Controller（小程序 / H5）
 *
 * <p>路径与小程序 `src/sheep/api/commission.js`、`pay.js` 的 url **逐一对应**，
 * 保证 6 个分销页面 + 2 个提现页面**零改动**（见 docs/08 §6.1）。
 *
 * <p>响应形态两套并存（与全站一致）：
 * <ul>
 *   <li>分页/列表类 → ResponseEntity 裸对象（Spring Data Page）</li>
 *   <li>操作类 → AjaxResult（{@code code/msg/data}）</li>
 * </ul>
 * 前端已用 `helper.unwrap` / `helper.normalizePage` 统一兼容。
 *
 * @author weile
 */
@RestController
@RequestMapping("/h5")
public class H5CommissionController {

    @Autowired
    private DistributionService distributionService;
    @Autowired
    private WithdrawService withdrawService;
    @Autowired
    private MemberMapper memberMapper;

    // ==================================================================
    // 分销商信息
    // ==================================================================

    /**
     * 分销商信息（commission/index）。
     */
    @GetMapping("/commission/agent")
    public ResponseEntity<AgentInfoVO> agent() {
        Member member = requiredMember();
        return ResponseEntity.ok(distributionService.buildAgentInfo(
                member.getId(), member.getNickname(), member.getAvatar()));
    }

    /**
     * 申请表单配置（commission/apply）。
     *
     * <p>返回结构与前端期望一致：{@code status / background / form / applyInfo / protocol}。
     * form 项为 {@code {type, name, value}}，前端按 type 渲染 input 或 uploader。
     */
    @GetMapping("/commission/agent/form")
    public AjaxResult agentForm() {
        Member member = requiredMember();
        Distributor distributor = distributionService.findByMemberId(member.getId());

        String status;
        if (distributor == null) {
            status = "needinfo";
        } else if (distributor.getStatus() != null
                && distributor.getStatus() == Distributor.STATUS_NORMAL) {
            status = "normal";
        } else if (distributor.getStatus() != null
                && distributor.getStatus() == Distributor.STATUS_REJECT) {
            status = "reject";
        } else {
            status = "needinfo";
        }

        // 表单字段：真实姓名 + 手机号 + 营业执照/身份证明
        List<Map<String, Object>> form = new ArrayList<>();
        form.add(formItem("text", "真实姓名", distributor == null ? "" : nvl(distributor.getRealName())));
        form.add(formItem("text", "手机号", distributor == null ? "" : nvl(distributor.getPhone())));
        form.add(formItem("image", "身份证明", ""));

        // 已填值回填（供「修改信息 / 重新提交」场景）
        List<Map<String, Object>> applyInfo = new ArrayList<>();
        if (distributor != null) {
            applyInfo.add(applyInfoItem("text", "真实姓名", nvl(distributor.getRealName())));
            applyInfo.add(applyInfoItem("text", "手机号", nvl(distributor.getPhone())));
        }

        Map<String, Object> protocol = new HashMap<>();
        // status=0 表示未开启协议勾选（前端会自动置为已同意）
        protocol.put("status", 0);
        protocol.put("id", 0);
        protocol.put("title", "分销商申请协议");

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", status);
        data.put("background", "");
        data.put("form", form);
        data.put("applyInfo", applyInfo);
        data.put("protocol", protocol);
        return AjaxResult.successData(data);
    }

    /**
     * 提交申请（commission/apply）。
     *
     * <p>前端提交的是 `{ data: formList }`，formList 是 {@code [{type,name,value}]}。
     * 这里从数组里按 name 取值，避免前端为适配后端再改结构。
     */
    @PostMapping("/commission/agent/apply")
    public AjaxResult apply(@RequestBody Map<String, Object> body) {
        Member member = requiredMember();
        String realName = null;
        String phone = null;
        Object rawList = body.get("data");
        if (rawList instanceof List) {
            for (Object o : (List<?>) rawList) {
                if (!(o instanceof Map)) {
                    continue;
                }
                Map<?, ?> item = (Map<?, ?>) o;
                String name = String.valueOf(item.get("name"));
                Object value = item.get("value");
                String v = value == null ? "" : String.valueOf(value);
                if ("真实姓名".equals(name)) {
                    realName = v;
                } else if ("手机号".equals(name)) {
                    phone = v;
                }
            }
        }
        if (StringUtils.isBlank(realName)) {
            return AjaxResult.error("请填写真实姓名");
        }
        if (StringUtils.isBlank(phone)) {
            return AjaxResult.error("请填写手机号");
        }
        distributionService.apply(member.getId(), realName, phone);
        return AjaxResult.success("申请已提交，请等待审核");
    }

    // ==================================================================
    // 佣金明细 / 分销订单 / 推广商品 / 我的团队
    // ==================================================================

    /**
     * 佣金明细（commission-log 组件）。
     * <p>前端读 {@code remark / create_time / oper_type / oper.avatar}，这里补 oper_type。
     */
    @GetMapping("/commission/log")
    public ResponseEntity<PageImpl<Map<String, Object>>> log(Pageable page) {
        Member member = requiredMember();
        List<CommissionLog> list = distributionService.myCommissionLogs(member.getId(), page);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(toLogViews(list), page, total));
    }

    /**
     * 分销订单（commission/order）。
     *
     * <p>前端读 {@code item.order.order_sn}、{@code item.order_item.status_text}、
     * {@code item.buyer.nickname} 等嵌套字段，这里按该结构组装。
     */
    @GetMapping("/commission/order")
    public ResponseEntity<PageImpl<Map<String, Object>>> order(@RequestParam(required = false) String type,
                                                               Pageable page) {
        Member member = requiredMember();
        List<CommissionLog> list = distributionService.myCommissionOrders(member.getId(), page, type);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        List<Map<String, Object>> views = new ArrayList<>();
        for (CommissionLog log : list) {
            views.add(toOrderView(log));
        }
        return ResponseEntity.ok(new PageImpl<>(views, page, total));
    }

    /**
     * 推广商品（commission/goods）。
     *
     * <p>按当前佣金规则算出「预计佣金」并附加到商品上，供页面显示「分享赚」。
     */
    @GetMapping("/commission/goods")
    public ResponseEntity<PageImpl<Map<String, Object>>> goods(
            @RequestParam(required = false) Integer list_rows,
            @RequestParam(required = false) Integer page,
            Pageable pageable) {
        requiredMember();
        // 复用商品服务，只取上架商品
        List<com.cyl.manager.pms.domain.entity.Product> products =
                productService.selectList(buildProductQuery(), pageable);
        long total = products instanceof Page ? ((Page<?>) products).getTotal() : products.size();

        com.cyl.manager.mkt.domain.entity.CommissionRule rule =
                distributionService.matchRule(null);
        BigDecimal rate = rule == null || rule.getRate1() == null
                ? BigDecimal.ZERO : rule.getRate1();

        List<Map<String, Object>> views = new ArrayList<>();
        for (com.cyl.manager.pms.domain.entity.Product p : products) {
            BigDecimal price = p.getPrice() == null ? BigDecimal.ZERO : p.getPrice();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.getId());
            item.put("title", p.getName());
            item.put("subtitle", p.getSummary());
            item.put("image", p.getPic());
            item.put("price", new BigDecimal[]{price});
            item.put("original_price", p.getPriceOriginal() == null ? price : p.getPriceOriginal());
            item.put("commission", price.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP));
            views.add(item);
        }
        return ResponseEntity.ok(new PageImpl<>(views, pageable, total));
    }

    /**
     * 我的团队（commission/team）。
     *
     * <p>基于 {@code ums_member.spread_uid} 的下线列表：
     * {@code level=1}（默认）返回一级下线，{@code level=2} 返回二级下线（一级下线的下线），
     * 二级成员项额外带 {@code referrer_nickname}（一级下线/中间人昵称）。
     */
    @GetMapping("/commission/agent/team")
    public ResponseEntity<PageImpl<Map<String, Object>>> team(@RequestParam(required = false) Integer level,
                                                              Pageable page) {
        Member member = requiredMember();
        int lv = level != null && level == 2 ? 2 : 1;
        if (page != null) {
            com.github.pagehelper.PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Member> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        List<Member> members;
        // 二级成员的直接上级（一级下线）昵称：会员id -> 昵称
        Map<Long, String> referrerNickMap = new HashMap<>();
        if (lv == 1) {
            qw.eq("spread_uid", member.getId());
            qw.orderByDesc("spread_time");
            members = memberMapper.selectList(qw);
        } else {
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Member> firstQw =
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            firstQw.select("id").eq("spread_uid", member.getId());
            List<Object> firstObjs = memberMapper.selectObjs(firstQw);
            List<Long> firstIds = new ArrayList<>();
            if (firstObjs != null) {
                for (Object o : firstObjs) {
                    if (o != null) {
                        try {
                            firstIds.add(Long.parseLong(o.toString()));
                        } catch (NumberFormatException ignore) {
                            // 非数字 id 忽略
                        }
                    }
                }
            }
            if (firstIds.isEmpty()) {
                members = new ArrayList<>();
            } else {
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Member> secondQw =
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
                secondQw.in("spread_uid", firstIds);
                secondQw.ne("id", member.getId());
                secondQw.notIn("id", firstIds);
                secondQw.orderByDesc("spread_time");
                members = memberMapper.selectList(secondQw);
                if (!members.isEmpty()) {
                    com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Member> refQw =
                            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
                    refQw.select("id", "nickname").in("id", firstIds);
                    List<Member> refs = memberMapper.selectList(refQw);
                    if (refs != null) {
                        for (Member r : refs) {
                            referrerNickMap.put(r.getId(), r.getNickname());
                        }
                    }
                }
            }
        }
        long total = members instanceof Page ? ((Page<?>) members).getTotal() : members.size();

        List<Map<String, Object>> views = new ArrayList<>();
        for (Member m : members) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", m.getId());
            item.put("nickname", m.getNickname());
            item.put("avatar", m.getAvatar());
            item.put("create_time", m.getSpreadTime() == null ? null
                    : m.getSpreadTime().toString().replace('T', ' '));
            item.put("level", lv);
            if (lv == 2) {
                Long refId = m.getSpreadUid();
                item.put("referrer_id", refId);
                item.put("referrer_nickname", refId == null ? "" : referrerNickMap.getOrDefault(refId, ""));
            }
            // S7 回归：团队页展示下级是否为分销商及其下级人数（模板 item.agent?.level_info）
            Distributor childDist = distributionService.findByMemberId(m.getId());
            if (childDist != null) {
                Map<String, Object> agent = new LinkedHashMap<>();
                agent.put("id", childDist.getId());
                agent.put("status", childDist.getStatus());
                agent.put("level", childDist.getLevel());
                Map<String, Object> levelInfo = new LinkedHashMap<>();
                levelInfo.put("name", "分销商");
                levelInfo.put("image", null);
                agent.put("level_info", levelInfo);
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Member> childQw =
                        new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
                childQw.eq("spread_uid", m.getId());
                agent.put("child_user_count_1", memberMapper.selectCount(childQw).intValue());
                item.put("agent", agent);
            }
            views.add(item);
        }
        return ResponseEntity.ok(new PageImpl<>(views, page, total));
    }

    /**
     * 佣金转余额（account-info 组件）。
     */
    @PostMapping("/commission/agent/transfer")
    public AjaxResult transfer(@RequestBody(required = false) Map<String, Object> body) {
        Member member = requiredMember();
        BigDecimal amount = null;
        if (body != null && body.get("amount") != null) {
            try {
                amount = new BigDecimal(String.valueOf(body.get("amount")));
            } catch (NumberFormatException e) {
                return AjaxResult.error("金额格式不正确");
            }
        }
        distributionService.transferToBalance(member.getId(), amount);
        return AjaxResult.success("划转成功");
    }

    /**
     * 分享记录（commission/share-log）。
     *
     * <p>由 S6 任务 6.3/6.7 落地：真实数据来自 mkt_share_log。
     */
    @GetMapping("/commission/share/log")
    public ResponseEntity<PageImpl<Map<String, Object>>> shareLog(Pageable page) {
        Member member = requiredMember();
        return ResponseEntity.ok(shareLogService.myShareLogs(member.getId(), page));
    }

    // ==================================================================
    // 提现
    // ==================================================================

    /**
     * 提现记录（pay/withdraw-log）。
     */
    @GetMapping("/withdraw")
    public ResponseEntity<PageImpl<Withdraw>> withdrawList(Pageable page) {
        Member member = requiredMember();
        List<Withdraw> list = withdrawService.myList(member.getId(), page);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    /**
     * 提现规则（pay/withdraw）。
     */
    @GetMapping("/withdraw/rules")
    public AjaxResult withdrawRules() {
        Member member = requiredMember();
        return AjaxResult.successData(withdrawService.rules(member.getId()));
    }

    /**
     * 申请提现（pay/withdraw）。
     */
    @PostMapping("/withdraw/apply")
    public AjaxResult withdrawApply(@RequestBody Map<String, Object> body) {
        Member member = requiredMember();
        BigDecimal amount;
        try {
            amount = new BigDecimal(String.valueOf(body.get("amount")));
        } catch (Exception e) {
            return AjaxResult.error("提现金额格式不正确");
        }
        Integer channel = body.get("channel") == null ? 1
                : Integer.valueOf(String.valueOf(body.get("channel")));
        String accountInfo = body.get("accountInfo") == null ? null
                : String.valueOf(body.get("accountInfo"));
        withdrawService.apply(member.getId(), amount, channel, accountInfo);
        return AjaxResult.success("提现申请已提交");
    }

    // ==================================================================
    // 内部工具
    // ==================================================================

    @Autowired
    private com.cyl.manager.mkt.service.ShareLogService shareLogService;

    @Autowired
    private com.cyl.manager.pms.service.ProductService productService;

    @Autowired
    private com.cyl.manager.oms.mapper.OrderItemMapper orderItemMapper;

    private com.cyl.manager.oms.domain.entity.OrderItem findFirstOrderItem(Long orderId) {
        if (orderId == null) {
            return null;
        }
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.cyl.manager.oms.domain.entity.OrderItem> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        qw.eq("order_id", orderId);
        qw.last("LIMIT 1");
        return orderItemMapper.selectOne(qw);
    }

    private com.cyl.manager.pms.domain.query.ProductQuery buildProductQuery() {
        com.cyl.manager.pms.domain.query.ProductQuery query =
                new com.cyl.manager.pms.domain.query.ProductQuery();
        query.setPublishStatus(1);
        query.setProductType(1);
        query.setOrderField("sort");
        query.setOrderSort("desc");
        return query;
    }

    /** 佣金明细视图：补 oper_type 与 oper.avatar（模板要求）。 */
    private List<Map<String, Object>> toLogViews(List<CommissionLog> list) {
        List<Map<String, Object>> views = new ArrayList<>();
        for (CommissionLog log : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", log.getId());
            item.put("remark", StringUtils.isNotEmpty(log.getRemark())
                    ? log.getRemark()
                    : buildLogRemark(log));
            // 层级：1 一级佣金 / 2 二级佣金
            item.put("level", log.getLevel());
            item.put("level_text", commissionLevelText(log.getLevel()));
            // S7 回归：佣金明细页需要展示金额与状态（原模板只有动态列表，缺这两项）
            item.put("amount", log.getAmount());
            item.put("status", log.getStatus());
            item.put("status_text", commissionStatusText(log.getStatus()));
            item.put("create_time", log.getCreateTime() == null ? null
                    : log.getCreateTime().toString().replace('T', ' '));
            // 模板按 oper_type 选头像：user=会员下单，admin=平台，其它=通知
            item.put("oper_type", "user");
            Member buyer = log.getFromMemberId() == null ? null
                    : memberMapper.selectById(log.getFromMemberId());
            Map<String, Object> oper = new HashMap<>();
            if (buyer != null) {
                oper.put("avatar", buyer.getAvatar());
                oper.put("nickname", buyer.getNickname());
            }
            item.put("oper", oper);
            views.add(item);
        }
        return views;
    }

    private String buildLogRemark(CommissionLog log) {
        return "获得" + commissionLevelText(log.getLevel()) + " "
                + (log.getAmount() == null ? "0.00" : log.getAmount().toPlainString()) + " 元";
    }

    private String commissionLevelText(Integer level) {
        return level != null && level == 2 ? "二级佣金" : "一级佣金";
    }

    /** 分销订单视图：按模板的 order / order_item / buyer 三段结构组装。 */
    private Map<String, Object> toOrderView(CommissionLog log) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", log.getId());
        view.put("level", log.getLevel());
        view.put("level_text", commissionLevelText(log.getLevel()));

        Map<String, Object> order = new LinkedHashMap<>();
        order.put("order_sn", log.getOrderNo());
        order.put("pay_amount", log.getOrderAmount());
        view.put("order", order);

        Map<String, Object> orderItem = new LinkedHashMap<>();
        orderItem.put("status_text", commissionStatusText(log.getStatus()));
        orderItem.put("commission", log.getAmount());
        // S7 回归：分销订单页模板读取商品图/标题/规格/单价/数量（取订单首条商品）
        com.cyl.manager.oms.domain.entity.OrderItem oi = findFirstOrderItem(log.getOrderId());
        orderItem.put("goods_image", oi == null ? "" : StringUtils.defaultString(oi.getPic()));
        orderItem.put("goods_title", oi == null ? "" : StringUtils.defaultString(oi.getProductName()));
        orderItem.put("goods_sku_text", oi == null ? "" : StringUtils.defaultString(oi.getSpData()));
        orderItem.put("goods_price", oi == null || oi.getSalePrice() == null ? log.getOrderAmount() : oi.getSalePrice());
        orderItem.put("goods_num", oi == null || oi.getQuantity() == null ? 1 : oi.getQuantity());
        view.put("order_item", orderItem);

        // S7 回归：模板通过 rewards[0].commission 读取佣金
        List<Map<String, Object>> rewards = new ArrayList<>();
        Map<String, Object> reward = new LinkedHashMap<>();
        reward.put("commission", log.getAmount());
        rewards.add(reward);
        view.put("rewards", rewards);
        view.put("commission_order_status_text", commissionStatusText(log.getStatus()));

        Map<String, Object> buyer = new LinkedHashMap<>();
        Member m = log.getFromMemberId() == null ? null : memberMapper.selectById(log.getFromMemberId());
        buyer.put("nickname", m == null ? "" : m.getNickname());
        buyer.put("avatar", m == null ? "" : m.getAvatar());
        view.put("buyer", buyer);

        view.put("create_time", log.getCreateTime() == null ? null
                : log.getCreateTime().toString().replace('T', ' '));
        return view;
    }

    private String commissionStatusText(Integer status) {
        if (status == null) {
            return "待结算";
        }
        switch (status) {
            case CommissionLog.STATUS_PENDING:
                return "待结算";
            case CommissionLog.STATUS_SETTLEABLE:
                return "可结算";
            case CommissionLog.STATUS_SETTLED:
                return "已结算";
            case CommissionLog.STATUS_INVALID:
                return "已失效";
            default:
                return "待结算";
        }
    }

    private Map<String, Object> formItem(String type, String name, String value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("type", type);
        item.put("name", name);
        item.put("value", value);
        return item;
    }

    private Map<String, Object> applyInfoItem(String type, String name, String value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("type", type);
        item.put("name", name);
        item.put("value", value);
        return item;
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private Member requiredMember() {
        Member member = SecurityUtil.getLocalMember();
        if (member == null || member.getId() == null) {
            throw new ServiceException("请先登录", 401);
        }
        return member;
    }
}
