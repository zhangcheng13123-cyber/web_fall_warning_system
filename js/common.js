(function (window) {
    'use strict';

    async function request(method, url, body) {
        const options = {
            method: method,
            headers: {'Content-Type': 'application/json'},
            credentials: 'same-origin'
        };
        if (body !== undefined) {
            options.body = JSON.stringify(body);
        }
        const response = await fetch(url, options);
        if (response.status === 401) {
            window.location.href = 'index.html';
            throw new Error('未登录或会话已过期');
        }
        if (response.status === 403) {
            throw new Error('当前角色无权访问该功能');
        }
        const result = await response.json();
        if (result.code !== 200) {
            throw new Error(result.msg || '请求失败');
        }
        return result.data;
    }

    const api = {
        get: function (url) {
            return request('GET', url);
        },
        post: function (url, body) {
            return request('POST', url, body === undefined ? {} : body);
        },
        put: function (url, body) {
            return request('PUT', url, body);
        },
        del: function (url) {
            return request('DELETE', url);
        }
    };

    function qs(params) {
        const search = new URLSearchParams();
        Object.keys(params || {}).forEach(function (key) {
            const value = params[key];
            if (value !== null && value !== undefined && value !== '') {
                search.append(key, value);
            }
        });
        const text = search.toString();
        return text ? '?' + text : '';
    }

    function esc(value) {
        if (value === null || value === undefined) {
            return '';
        }
        return String(value).replace(/[&<>"']/g, function (ch) {
            return {'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[ch];
        });
    }

    function fmtTime(value) {
        if (!value) {
            return '-';
        }
        return String(value).replace('T', ' ').slice(0, 19);
    }

    function camelKeys(row) {
        if (row === null || typeof row !== 'object') {
            return row;
        }
        const out = {};
        Object.keys(row).forEach(function (key) {
            out[key.replace(/_([a-z])/g, function (match, ch) {
                return ch.toUpperCase();
            })] = row[key];
        });
        return out;
    }

    function toast(message, isError) {
        const box = document.createElement('div');
        box.className = 'toast-box' + (isError ? ' error' : '');
        box.textContent = message;
        document.body.appendChild(box);
        window.setTimeout(function () {
            box.remove();
        }, 2800);
    }

    function guard(promise) {
        return promise.catch(function (error) {
            toast(error.message, true);
            throw error;
        });
    }

    function logout() {
        api.post('/api/auth/logout').then(function () {
            window.location.href = 'index.html';
        });
    }

    const EVENT_STATUS = {
        PENDING: ['待处理', 'warning'],
        CONFIRMED: ['已确认', 'success'],
        REJECTED: ['已驳回', 'neutral'],
        ARCHIVED: ['已归档', 'info']
    };

    const ALERT_STATUS = {
        PENDING: ['待确认', 'warning'],
        CONFIRMED: ['已确认', 'success'],
        REJECTED: ['已驳回', 'neutral'],
        ESCALATED: ['已升级', 'danger']
    };

    const SEVERITY = {
        HIGH: ['高', 'danger'],
        MEDIUM: ['中', 'warning'],
        LOW: ['低', 'info']
    };

    const REPLAY_STATUS = {
        RUNNING: ['回放中', 'primary'],
        PAUSED: ['已暂停', 'warning'],
        FINISHED: ['已完成', 'success'],
        STOPPED: ['已停止', 'neutral']
    };

    const TIMELINE_ACTION = {
        CREATE: '事件生成',
        CLAIM: '认领事件',
        HANDLE: '登记处置',
        ARCHIVE: '归档事件',
        CONFIRM: '确认预警',
        REJECT: '驳回预警',
        ESCALATE: '升级预警'
    };

    const TIMELINE_TONE = {
        CREATE: 'primary',
        CLAIM: 'primary',
        HANDLE: 'info',
        ARCHIVE: 'success',
        CONFIRM: 'success',
        REJECT: 'neutral',
        ESCALATE: 'danger'
    };

    function badge(map, key) {
        const item = map[key];
        if (!item) {
            return '<span class="fg-badge tone-neutral"><span class="dot"></span>' + esc(key) + '</span>';
        }
        return '<span class="fg-badge tone-' + item[1] + '"><span class="dot"></span>' + item[0] + '</span>';
    }

    function toneBadge(label, tone) {
        return '<span class="fg-badge tone-' + (tone || 'neutral') + '"><span class="dot"></span>' + esc(label) + '</span>';
    }

    const ICONS = {
        elder: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="9" cy="8" r="3.5"/><path d="M2.5 20v-1.5a5.5 5.5 0 0 1 11 0V20"/><path d="M17 11h4M19 9v4"/></svg>',
        device: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="12" rx="2"/><path d="M8 20h8M12 16v4M7 8h.01M11 8h.01M15 8h.01M7 12h10"/></svg>',
        online: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5a10 10 0 0 1 14 0M8.5 15.5a6 6 0 0 1 7 0"/><circle cx="12" cy="19" r="1.4"/></svg>',
        event: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>',
        today: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M8 3v4M16 3v4M3 10h18"/></svg>',
        pending: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 8-3 8h18s-3-1-3-8Z"/><path d="M13.7 20a2 2 0 0 1-3.4 0"/></svg>',
        check: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="m8 12.5 2.6 2.6L16 9.5"/></svg>',
        escalated: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="m12 3 9 16H3L12 3Z"/><path d="M12 9v4M12 16h.01"/></svg>',
        trend: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 17 9 12l4 3 7-8"/><path d="M15 7h5v5"/></svg>',
        list: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01"/></svg>',
        replay: '<svg viewBox="0 0 24 24" fill="none" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 1 0 2.3-5.6L4 8.5"/><path d="M4 4v4.5h4.5"/><path d="M12 8v4l2.8 1.8"/></svg>'
    };

    function kpiCard(label, value, iconKey, tone, hint) {
        return '<div class="kpi tone-' + (tone || 'primary') + '">' +
            '<div class="kpi-top"><div class="label">' + esc(label) + '</div>' +
            '<div class="kpi-icon">' + (ICONS[iconKey] || ICONS.event) + '</div></div>' +
            '<div class="value">' + esc(value === undefined || value === null ? 0 : value) + '</div>' +
            (hint ? '<div class="hint">' + esc(hint) + '</div>' : '') +
            '</div>';
    }

    function timelineHtml(t) {
        const action = TIMELINE_ACTION[t.action] || t.action;
        const tone = TIMELINE_TONE[t.action] || 'neutral';
        return '<li class="tl-' + tone + '">' +
            '<div class="tl-head"><span class="tl-title">' + esc(action) + '</span>' +
            '<span class="tl-time">' + fmtTime(t.createTime) + '</span></div>' +
            '<div class="tl-meta">操作人：' + esc(t.operator) + '（' + esc(t.operatorRole) + '）</div>' +
            (t.detail ? '<div class="tl-detail">' + esc(t.detail) + '</div>' : '') +
            '</li>';
    }

    function confirmDialog(message, title) {
        return new Promise(function (resolve) {
            const wrap = document.createElement('div');
            wrap.className = 'modal fade';
            wrap.innerHTML = '<div class="modal-dialog modal-dialog-centered"><div class="modal-content">' +
                '<div class="modal-header"><h5 class="modal-title">' + esc(title || '操作确认') + '</h5>' +
                '<button type="button" class="btn-close" data-bs-dismiss="modal"></button></div>' +
                '<div class="modal-body">' + esc(message) + '</div>' +
                '<div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">取消</button>' +
                '<button type="button" class="btn btn-primary" data-role="ok">确定</button></div>' +
                '</div></div>';
            document.body.appendChild(wrap);
            const modal = new window.bootstrap.Modal(wrap);
            let done = false;
            function finish(result) {
                if (done) return;
                done = true;
                modal.hide();
                wrap.addEventListener('hidden.bs.modal', function () {
                    wrap.remove();
                    resolve(result);
                }, {once: true});
            }
            wrap.querySelector('[data-role="ok"]').addEventListener('click', function () {
                finish(true);
            });
            wrap.addEventListener('hidden.bs.modal', function () {
                if (!done) {
                    done = true;
                    resolve(false);
                }
            }, {once: true});
            modal.show();
        });
    }

    function exportCsv(filename, headers, rows) {
        function cell(value) {
            const text = value === null || value === undefined ? '' : String(value);
            return '"' + text.replace(/"/g, '""') + '"';
        }
        const lines = [headers.map(cell).join(',')].concat(
            rows.map(function (row) {
                return row.map(cell).join(',');
            })
        );
        const blob = new Blob(['\ufeff' + lines.join('\r\n')], {type: 'text/csv;charset=utf-8'});
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = filename;
        document.body.appendChild(link);
        link.click();
        link.remove();
        URL.revokeObjectURL(link.href);
        toast('已导出 ' + rows.length + ' 条记录');
    }

    function chartBase() {
        return {
            color: ['#1e3a8a', '#1d4ed8', '#2563eb', '#0284c7', '#0e7490', '#4f46e5', '#38bdf8', '#7c8ff5', '#0891b2', '#93c5fd'],
            tooltip: {
                backgroundColor: 'rgba(12, 33, 72, 0.96)',
                borderWidth: 0,
                padding: [12, 16],
                confine: true,
                textStyle: {color: '#ffffff', fontSize: 16, lineHeight: 24},
                extraCssText: 'border-radius:14px;box-shadow:0 12px 30px rgba(12,33,72,.28);'
            },
            textStyle: {
                fontFamily: '"Microsoft YaHei", "PingFang SC", Arial, sans-serif',
                fontSize: 16
            }
        };
    }

    /* 柱状图悬停放大：鼠标进入柱体所在列附近时，在其上方叠加放大的高亮柱 */
    function attachBarZoom(chart, config) {
        const dom = chart.getDom && chart.getDom();
        if (!dom || !chart.getZr) {
            return;
        }
        const axis = config.axis || 'x';
        const maxBar = config.maxBar || 32;
        const getData = config.getData;
        const getColor = config.getColor;
        let ghost = null;
        let timer = null;

        function remove() {
            if (ghost) {
                ghost.remove();
                ghost = null;
            }
        }

        function clearSoon() {
            window.clearTimeout(timer);
            timer = window.setTimeout(remove, 50);
        }

        function show(index, data) {
            const names = data.names;
            const value = data.values[index];
            if (!value || names.length < 2) {
                remove();
                return;
            }
            const first = chart.convertToPixel(axis === 'x' ? {xAxisIndex: 0} : {yAxisIndex: 0}, names[0]);
            const last = chart.convertToPixel(axis === 'x' ? {xAxisIndex: 0} : {yAxisIndex: 0}, names[names.length - 1]);
            const step = Math.abs(last - first) / (names.length - 1);
            const thickness = Math.min(maxBar, step * 0.56) * 1.16;
            let rect;
            if (axis === 'x') {
                const center = chart.convertToPixel({xAxisIndex: 0}, names[index]);
                const top = chart.convertToPixel({yAxisIndex: 0}, value);
                const base = chart.convertToPixel({yAxisIndex: 0}, 0);
                rect = {
                    left: center - thickness / 2,
                    top: Math.min(top, base) - 6,
                    width: thickness,
                    height: Math.abs(base - top) + 6
                };
            } else {
                const center = chart.convertToPixel({yAxisIndex: 0}, names[index]);
                const right = chart.convertToPixel({xAxisIndex: 0}, value);
                const base = chart.convertToPixel({xAxisIndex: 0}, 0);
                rect = {
                    left: Math.min(base, right) - 2,
                    top: center - thickness / 2,
                    width: Math.abs(right - base) + 8,
                    height: thickness
                };
            }
            if (!ghost) {
                ghost = document.createElement('div');
                ghost.className = 'bar-ghost';
                dom.appendChild(ghost);
            }
            ghost.style.left = rect.left + 'px';
            ghost.style.top = rect.top + 'px';
            ghost.style.width = Math.max(2, rect.width) + 'px';
            ghost.style.height = Math.max(2, rect.height) + 'px';
            ghost.style.background = getColor(index);
            ghost.style.borderRadius = axis === 'x' ? '8px 8px 0 0' : '0 8px 8px 0';
            ghost.style.opacity = '1';
        }

        chart.getZr().on('mousemove', function (event) {
            const data = getData();
            const names = data.names || [];
            if (names.length < 2) {
                clearSoon();
                return;
            }
            const px = event.offsetX;
            const py = event.offsetY;
            let index;
            let inRange;
            if (axis === 'x') {
                const first = chart.convertToPixel({xAxisIndex: 0}, names[0]);
                const last = chart.convertToPixel({xAxisIndex: 0}, names[names.length - 1]);
                const step = (last - first) / (names.length - 1);
                index = Math.round((px - first) / step);
                if (index < 0 || index >= names.length) {
                    clearSoon();
                    return;
                }
                const value = data.values[index];
                if (!value) {
                    clearSoon();
                    return;
                }
                const top = chart.convertToPixel({yAxisIndex: 0}, value);
                const base = chart.convertToPixel({yAxisIndex: 0}, 0);
                inRange = py >= Math.min(top, base) - 18 && py <= base + 12;
            } else {
                const first = chart.convertToPixel({yAxisIndex: 0}, names[0]);
                const last = chart.convertToPixel({yAxisIndex: 0}, names[names.length - 1]);
                const step = (last - first) / (names.length - 1);
                index = Math.round((py - first) / step);
                if (index < 0 || index >= names.length) {
                    clearSoon();
                    return;
                }
                const value = data.values[index];
                if (!value) {
                    clearSoon();
                    return;
                }
                const right = chart.convertToPixel({xAxisIndex: 0}, value);
                const base = chart.convertToPixel({xAxisIndex: 0}, 0);
                inRange = px >= base - 12 && px <= Math.max(base, right) + 18;
            }
            if (!inRange) {
                clearSoon();
                return;
            }
            window.clearTimeout(timer);
            show(index, data);
        });
        chart.getZr().on('globalout', function () {
            window.clearTimeout(timer);
            remove();
        });
    }

    /* 图表容器尺寸变化时自动重绘，避免面板拉伸后画布留白 */
    function initChartResize() {
        if (typeof window.ResizeObserver !== 'function' || !window.echarts) {
            return;
        }
        const observer = new ResizeObserver(function (entries) {
            window.requestAnimationFrame(function () {
                entries.forEach(function (entry) {
                    const instance = window.echarts.getInstanceByDom(entry.target);
                    if (instance) {
                        instance.resize();
                    }
                });
            });
        });
        document.querySelectorAll('.chart').forEach(function (el) {
            observer.observe(el);
        });
    }

    function pad(n) {
        return String(n).padStart(2, '0');
    }

    function initChrome() {
        const clock = document.getElementById('topbarClock');
        function tick() {
            if (!clock) return;
            const now = new Date();
            const week = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][now.getDay()];
            clock.textContent = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate()) +
                ' ' + week + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes()) + ':' + pad(now.getSeconds());
        }
        tick();
        window.setInterval(tick, 1000);
        const avatar = document.getElementById('userAvatar');
        const name = document.querySelector('.user-meta .name');
        if (avatar && name && name.textContent.trim() && name.textContent.trim() !== '未登录') {
            avatar.textContent = name.textContent.trim().charAt(0);
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        initChrome();
        initChartResize();
    });

    window.fg = {
        api: api,
        qs: qs,
        esc: esc,
        fmtTime: fmtTime,
        camelKeys: camelKeys,
        toast: toast,
        guard: guard,
        logout: logout,
        badge: badge,
        toneBadge: toneBadge,
        kpiCard: kpiCard,
        timelineHtml: timelineHtml,
        confirmDialog: confirmDialog,
        exportCsv: exportCsv,
        chartBase: chartBase,
        attachBarZoom: attachBarZoom,
        pad: pad,
        ICONS: ICONS,
        EVENT_STATUS: EVENT_STATUS,
        ALERT_STATUS: ALERT_STATUS,
        SEVERITY: SEVERITY,
        REPLAY_STATUS: REPLAY_STATUS,
        TIMELINE_ACTION: TIMELINE_ACTION
    };
})(window);
