/* FallGuard 在线演示站 · 交互脚本（无外部依赖） */
(function () {
    'use strict';

    var BASE = 'assets/screens/';
    var HOST = '127.0.0.1:8081';

    var SCREENS = [
        {
            id: 'login', no: '01', name: '系统登录', group: '入口与总览',
            route: '/login', file: '01-login.webp', w: 1680, h: 1046,
            tags: ['图形验证码', 'Redis 缓存', 'Session', '角色分流'],
            desc: '账号、密码与图形验证码三重校验：验证码写入 Redis 缓存并在校验后立即失效，登录成功后由 Session 保存用户信息与角色；页面提供管理员、护理员、家属三类演示账号的快捷填入。',
            alt: '系统登录界面：左侧为品牌介绍，右侧为账号、密码与图形验证码表单及三类演示账号入口'
        },
        {
            id: 'dashboard', no: '02', name: '系统总览', group: '入口与总览',
            route: '/', file: '02-dashboard.webp', w: 1680, h: 2711,
            tags: ['指标聚合', 'ECharts 趋势', '处置状态条', '预警规则'],
            desc: '八项指标卡片汇总在册老人、雷达设备、在线设备、累计事件、今日事件、待处理事件、待确认预警与已升级预警，并联动预警处置状态条、近 7 日跌倒事件趋势、预警处置概况与待办列表；下方为常用入口、预警处置规则、最新跌倒事件与设备在线概况。',
            alt: '系统总览首页：顶部八项指标卡，中部趋势折线图与预警处置状态条，下方为常用入口、预警规则与最新事件'
        },
        {
            id: 'monitor', no: '03', name: '实时监测', group: '监测与处置',
            route: '/monitor', file: '03-monitor.webp', w: 1680, h: 1953,
            tags: ['近 7 日趋势', '设备状态卡', '模拟上报'],
            desc: '顶栏展示在线设备、今日跌倒、待确认预警与已处置数量；中部以柱状图呈现近 7 日跌倒事件趋势，右侧列出最新跌倒事件；下方为设备在线状态卡片，并提供模拟设备上报入口。',
            alt: '实时监测看板：四张指标卡、近 7 日事件柱状图、最新事件列表与设备在线状态卡片'
        },
        {
            id: 'events', no: '04', name: '跌倒事件', group: '监测与处置',
            route: '/event', file: '04-events.webp', w: 1680, h: 1554,
            tags: ['组合筛选', '置信度', '严重等级', '分页'],
            desc: '支持按事件编号、老人、事件状态与时间范围组合筛选；列表展示事件时间、老人、房间、置信度、来源、严重等级与处置状态，并可进入事件详情与处置时间线。',
            alt: '跌倒事件列表：顶部筛选表单与事件数据表格，含置信度、来源、严重等级与状态列'
        },
        {
            id: 'event-detail', no: '05', name: '事件详情与时间线', group: '监测与处置',
            route: '/event/1', file: '05-event-detail.webp', w: 1680, h: 1669,
            tags: ['协同处置', '预警记录', '处置时间线'],
            desc: '汇总事件编号、老人、房间、设备、发生时间、置信度、来源、数据集录音编号与状态，提供认领、登记处置、归档、确认与驳回入口；下方同时呈现预警记录与处置时间线，还原事件从生成到归档的轨迹。',
            alt: '事件详情页：事件基本信息卡片与协同处置按钮，下方为预警记录与处置时间线'
        },
        {
            id: 'alert', no: '06', name: '预警通知', group: '监测与处置',
            route: '/alert', file: '06-alert.webp', w: 1680, h: 2356,
            tags: ['待确认队列', '确认 / 驳回 / 升级', '1800 秒超时升级'],
            desc: '左侧列出待确认预警及剩余确认时间，右侧展示对应事件详情与处置时间线；护理员可执行确认、驳回或升级，超时未确认的预警由定时任务自动升级，下方预警列表支持按确认状态与处置备注检索。',
            alt: '预警确认工作台：左侧待确认预警卡片含剩余时间，右侧为事件详情与处置操作，下方为预警记录表'
        },
        {
            id: 'elder', no: '07', name: '老人档案', group: '基础数据',
            route: '/elder', file: '07-elder.webp', w: 1680, h: 1238,
            tags: ['档案登记', '家属联系', 'CSV 导出'],
            desc: '登记在册老人的姓名、性别、出生日期、房间与床位、家属及联系电话、病史备注与状态，支持关键字查询、新增、修改、删除与 CSV 导出。',
            alt: '老人档案页：关键字查询栏与老人档案数据表，含房间床位、家属联系电话与状态列'
        },
        {
            id: 'device', no: '08', name: '设备管理', group: '基础数据',
            route: '/device', file: '08-device.webp', w: 1680, h: 1238,
            tags: ['设备台账', '在线状态', '最后心跳'],
            desc: '维护毫米波雷达设备的设备编号、型号、安装位置、绑定老人、在线状态与最后心跳时间，支持关键字查询、新增、修改、删除与 CSV 导出。',
            alt: '设备管理页：查询栏与设备数据表，含设备编号、型号、安装位置、绑定老人与在线状态列'
        },
        {
            id: 'replay', no: '09', name: '仿真回放', group: '基础数据',
            route: '/replay', file: '09-replay.webp', w: 1680, h: 1783,
            tags: ['mm-ADL 数据集', '倍速回放', 'Redis 去重', '协议分级'],
            desc: '只读解析 mm-ADL 数据集 split.json 并导入数据集元数据（分组、协议、受试者、录音条数、来源 SHA-256）；回放会话支持手动开始与倍速推进，按协议生成 HIGH 跌倒事件或 LOW 非跌倒对照事件，同一录音经 Redis 去重仅入库一次。',
            alt: '仿真回放页：上方为数据集元数据导入表，下方为回放会话列表与回放控制'
        },
        {
            id: 'stats', no: '10', name: '统计报表', group: '统计分析',
            route: '/stat', file: '10-stats.webp', w: 1680, h: 1830,
            tags: ['ECharts 图表', '多维分布', '按日明细', 'CSV 导出'],
            desc: '汇总在册老人、设备总数、在线设备与事件数量，以 ECharts 展示按日趋势、时段分布、安装位置分布与严重等级占比，并在右侧给出按日统计明细（事件总数、已确认、已驳回、平均确认时长）与 CSV 导出。',
            alt: '统计报表页：顶部指标与四张 ECharts 图表（日趋势、时段分布、安装位置、严重等级），右侧为按日统计明细表'
        },
        {
            id: 'users', no: '11', name: '用户管理', group: '系统管理',
            route: '/user', file: '11-users.webp', w: 1680, h: 1046,
            tags: ['管理员专属', '角色管理', '权限拦截'],
            desc: '管理员专属页面，维护账号、姓名、角色、手机号、邮箱与状态，支持关键字查询、新增、修改与 CSV 导出；护理员与家属访问该路径会被权限拦截。',
            alt: '用户管理页：查询栏与用户账号数据表，含账号、姓名、角色、手机号、邮箱与状态列'
        },
        {
            id: 'logs', no: '12', name: '操作日志', group: '系统管理',
            route: '/log', file: '12-logs.webp', w: 1680, h: 1046,
            tags: ['Spring AOP', '参数脱敏', '耗时统计', '审计'],
            desc: '由 Spring AOP 环绕通知统一记录操作模块、动作、请求方法、脱敏后的请求参数、IP、耗时与时间并落库，支持按账号查询与 CSV 导出，用于审计追溯。',
            alt: '操作日志页：按账号查询栏与日志数据表，含操作、请求方法、请求参数、IP、耗时与记录时间列'
        }
    ];

    var VIEWER_IDS = ['overview', 'screens', 'modules', 'stack'];
    var current = 0;
    var lightboxOpen = false;
    var lastFocus = null;

    function $(sel, root) { return (root || document).querySelector(sel); }
    function $all(sel, root) { return Array.prototype.slice.call((root || document).querySelectorAll(sel)); }
    function pad(n) { return (n < 10 ? '0' : '') + n; }
    function imgSrc(item) { return BASE + item.file; }

    var els = {};
    var sideBtns = [];

    /* ---------- 侧栏目录 ---------- */
    function buildSidebar() {
        var groups = [];
        var map = {};
        SCREENS.forEach(function (item, idx) {
            if (!map[item.group]) {
                map[item.group] = [];
                groups.push(item.group);
            }
            map[item.group].push({ item: item, idx: idx });
        });

        groups.forEach(function (g) {
            var wrap = document.createElement('div');
            wrap.className = 'side-group';
            var title = document.createElement('div');
            title.className = 'side-group-title';
            title.textContent = g;
            wrap.appendChild(title);

            map[g].forEach(function (entry) {
                var btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'side-btn';
                btn.dataset.idx = String(entry.idx);
                btn.title = entry.item.name;
                var num = document.createElement('span');
                num.className = 'num';
                num.textContent = entry.item.no;
                var nm = document.createElement('span');
                nm.className = 'side-name';
                nm.textContent = entry.item.name;
                btn.appendChild(num);
                btn.appendChild(nm);
                wrap.appendChild(btn);
                sideBtns.push(btn);
            });

            els.sideGroups.appendChild(wrap);
        });
    }

    /* ---------- 切换页面 ---------- */
    var swapTimer = null;

    function select(idx, opts) {
        opts = opts || {};
        idx = Math.max(0, Math.min(SCREENS.length - 1, idx));
        current = idx;
        var item = SCREENS[idx];

        els.vTitle.textContent = item.name;
        els.vRoute.textContent = item.route;
        els.vUrl.textContent = HOST + item.route;
        els.vCounter.textContent = item.no + ' / ' + SCREENS.length;
        els.vDesc.textContent = item.desc;

        els.vTags.innerHTML = '';
        item.tags.forEach(function (t) {
            var span = document.createElement('span');
            span.className = 'tag';
            span.textContent = t;
            els.vTags.appendChild(span);
        });

        // 图片淡入切换
        var img = els.vImg;
        img.classList.add('swapping');
        clearTimeout(swapTimer);
        var src = imgSrc(item);
        img.onload = function () { img.classList.remove('swapping'); };
        img.onerror = function () { img.classList.remove('swapping'); };
        img.src = src;
        img.alt = item.alt;
        img.width = item.w;
        img.height = item.h;
        if (img.complete && img.naturalWidth) img.classList.remove('swapping');

        els.viewport.scrollTop = 0;

        sideBtns.forEach(function (btn, i) {
            var on = i === idx;
            btn.classList.toggle('active', on);
            if (on) { btn.setAttribute('aria-current', 'true'); } else { btn.removeAttribute('aria-current'); }
        });

        els.btnPrev.disabled = idx === 0;
        els.btnNext.disabled = idx === SCREENS.length - 1;

        // 预加载相邻页面
        [idx - 1, idx + 1].forEach(function (n) {
            if (SCREENS[n]) { var pre = new Image(); pre.src = imgSrc(SCREENS[n]); }
        });

        if (!opts.fromHash) {
            try { history.replaceState(null, '', '#p=' + item.id); } catch (e) { /* file:// 下忽略 */ }
        }
    }

    function step(delta) {
        if (lightboxOpen) return;
        select(current + delta);
    }

    /* ---------- 全屏查看 ---------- */
    function openLightbox() {
        var item = SCREENS[current];
        lastFocus = document.activeElement;
        els.lightboxImg.src = imgSrc(item);
        els.lightboxImg.alt = item.alt;
        els.lightbox.hidden = false;
        lightboxOpen = true;
        document.body.style.overflow = 'hidden';
        els.lightbox.scrollTop = 0;
        els.lightboxClose.focus();
    }

    function closeLightbox() {
        if (!lightboxOpen) return;
        els.lightbox.hidden = true;
        lightboxOpen = false;
        document.body.style.overflow = '';
        if (lastFocus && lastFocus.focus) lastFocus.focus();
    }

    /* ---------- 根据地址栏锚点定位 ---------- */
    function readHash() {
        var m = /#p=([\w-]+)/.exec(location.hash || '');
        if (!m) return -1;
        for (var i = 0; i < SCREENS.length; i++) {
            if (SCREENS[i].id === m[1]) return i;
        }
        return -1;
    }

    /* ---------- 导航高亮（随滚动） ---------- */
    function initSpy() {
        var links = $all('.nav-pills a');
        var sections = VIEWER_IDS.map(function (id) { return document.getElementById(id); }).filter(Boolean);
        var ticking = false;

        function update() {
            ticking = false;
            var pos = window.scrollY + 160;
            var activeId = sections[0].id;
            sections.forEach(function (sec) {
                if (sec.offsetTop <= pos) activeId = sec.id;
            });
            // 滚动到页面最底部时高亮最后一个分区
            if (window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 4) {
                activeId = sections[sections.length - 1].id;
            }
            links.forEach(function (a) {
                var on = a.getAttribute('href') === '#' + activeId;
                a.classList.toggle('active', on);
            });
        }

        window.addEventListener('scroll', function () {
            if (!ticking) { ticking = true; window.requestAnimationFrame(update); }
        }, { passive: true });
        window.addEventListener('resize', update);
        update();
    }

    /* ---------- 入场动效 ---------- */
    function initReveal() {
        var items = $all('.reveal');
        var reduce = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        if (reduce || !('IntersectionObserver' in window)) {
            items.forEach(function (el) { el.classList.add('in'); });
            return;
        }
        var io = new IntersectionObserver(function (entries) {
            entries.forEach(function (en) {
                if (en.isIntersecting) {
                    en.target.classList.add('in');
                    io.unobserve(en.target);
                }
            });
        }, { threshold: 0.12, rootMargin: '0px 0px -40px 0px' });
        items.forEach(function (el) { io.observe(el); });
    }

    /* ---------- 初始化 ---------- */
    function init() {
        els = {
            sideGroups: $('#sideGroups'),
            viewer: $('#viewer'),
            vTitle: $('#vTitle'),
            vRoute: $('#vRoute'),
            vUrl: $('#vUrl'),
            vCounter: $('#vCounter'),
            vTags: $('#vTags'),
            vDesc: $('#vDesc'),
            vImg: $('#vImg'),
            viewport: $('#viewport'),
            btnPrev: $('#btnPrev'),
            btnNext: $('#btnNext'),
            btnZoom: $('#btnZoom'),
            btnOpenImg: $('#btnOpenImg'),
            lightbox: $('#lightbox'),
            lightboxImg: $('#lightboxImg'),
            lightboxClose: $('#lightboxClose')
        };

        buildSidebar();

        els.viewer.style.scrollMarginTop = '96px';

        els.sideGroups.addEventListener('click', function (e) {
            var btn = e.target.closest ? e.target.closest('.side-btn') : null;
            if (!btn) return;
            var idx = parseInt(btn.dataset.idx, 10);
            if (isNaN(idx)) return;
            select(idx);
            if (window.matchMedia && window.matchMedia('(max-width: 1080px)').matches) {
                els.viewer.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
        });

        els.btnPrev.addEventListener('click', function () { step(-1); });
        els.btnNext.addEventListener('click', function () { step(1); });
        els.btnZoom.addEventListener('click', openLightbox);
        els.btnOpenImg.addEventListener('click', function () {
            window.open(imgSrc(SCREENS[current]), '_blank', 'noopener');
        });

        els.lightboxClose.addEventListener('click', closeLightbox);
        els.lightbox.addEventListener('click', function (e) {
            if (e.target === els.lightbox) closeLightbox();
        });

        document.addEventListener('keydown', function (e) {
            if (e.altKey || e.ctrlKey || e.metaKey) return;
            if (lightboxOpen) {
                if (e.key === 'Escape') { e.preventDefault(); closeLightbox(); }
                return;
            }
            var t = e.target || {};
            var tag = (t.tagName || '').toLowerCase();
            if (tag === 'input' || tag === 'textarea' || tag === 'select' || t.isContentEditable) return;
            if (e.key === 'ArrowLeft') { e.preventDefault(); step(-1); }
            if (e.key === 'ArrowRight') { e.preventDefault(); step(1); }
        });

        window.addEventListener('hashchange', function () {
            var idx = readHash();
            if (idx >= 0 && idx !== current) select(idx, { fromHash: true });
        });

        var start = readHash();
        select(start >= 0 ? start : 0, { fromHash: start >= 0 });
        if (start >= 0) {
            // 分享链接直接定位到某页时，滚动到演示区
            window.setTimeout(function () {
                var sec = document.getElementById('screens');
                if (sec) sec.scrollIntoView();
            }, 60);
        }

        initSpy();
        initReveal();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
