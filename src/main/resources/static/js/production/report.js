/* 生产报工页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, wopMap: {} };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/production/report/page', {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            woNo: $('#q-woNo').val().trim(),
            processName: $('#q-processName').val().trim(),
            empName: $('#q-empName').val().trim(),
            source: $('#q-source').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        }, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="16" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无生产报工数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.reportId] = r;
                    var ops = '';
                    if ((r.woStatus === 1 || r.woStatus === 2) && window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + r.reportId + '">删除</button>';
                    }
                    var yieldHtml = r.yieldRate === null || r.yieldRate === undefined ? '-' : Number(r.yieldRate).toFixed(2) + '%';
                    html += '<tr>' +
                        '<td><a class="aq-code" href="/production/work-order/' + r.woId + '">' + esc(r.woNo) + '</a></td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td><span class="aq-code">' + esc(r.processCode) + '</span> ' + esc(r.processName) + '</td>' +
                        '<td>' + esc(r.empName) + (r.empNo ? ' <span class="text-muted small">' + esc(r.empNo) + '</span>' : '') + '</td>' +
                        '<td>' + esc(r.stationName) + '</td>' +
                        '<td>' + esc(r.totalPieces) + '</td>' +
                        '<td>' + esc(r.goodPieces) + '</td>' +
                        '<td>' + esc(r.defectPieces) + '</td>' +
                        '<td>' + yieldHtml + '</td>' +
                        '<td>' + esc(r.weight) + '</td>' +
                        '<td>' + esc(r.palletCount) + '</td>' +
                        '<td>' + esc(r.workHours) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.reportTime) + '</td>' +
                        '<td>' + esc(AquaMES.dictLabel('report_source', r.source) || '-') + '</td>' +
                        '<td class="small text-muted">' + esc(r.remark) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#report-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#report-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#report-pager'), page, loadList);
        });
    }

    function loadWorkOrders(selectedId, cb) {
        AquaMES.get('/api/production/options/workOrders', { activeOnly: true }, function (list) {
            var html = '<option value="">请选择已发布/生产中的工单</option>';
            var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
            $.each(list || [], function (i, wo) {
                html += '<option value="' + wo.woId + '"' + (String(wo.woId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(wo.woNo + ' - ' + (wo.productName || '') + '（计划 ' + wo.planQty + '）') + '</option>';
            });
            $('#report-woId').html(html);
            if (cb) { cb(); }
        });
    }

    function loadWoProcesses(woId) {
        var $sel = $('#report-woProcessId');
        if (!woId) {
            $sel.html('<option value="">请先选择工单</option>');
            state.wopMap = {};
            return;
        }
        $sel.html('<option value="">加载中...</option>');
        AquaMES.get('/api/production/options/woProcesses', { woId: woId, activeOnly: true }, function (list) {
            state.wopMap = {};
            var html = '<option value="">请选择未完工工序</option>';
            $.each(list || [], function (i, p) {
                state.wopMap[p.wopId] = p;
                var remain = Number(p.planQty || 0) - Number(p.finishQty || 0);
                html += '<option value="' + p.wopId + '">'
                    + AquaMES.escapeHtml(p.seqNo + '. ' + p.processCode + ' ' + p.processName + '（计划 ' + p.planQty + '，已报完工 ' + (p.finishQty || 0) + '，剩余 ' + remain + '）') + '</option>';
            });
            $sel.html(html);
        });
    }

    function loadStations(processId) {
        var $sel = $('#report-stationId');
        $('#report-empId').html('<option value="">请先选择工位</option>');
        if (!processId) {
            $sel.html('<option value="">请先选择工单工序</option>');
            return;
        }
        $sel.html('<option value="">加载中...</option>');
        AquaMES.get('/api/production/options/stations', { processId: processId }, function (list) {
            var html = '<option value="">请选择工位</option>';
            $.each(list || [], function (i, s) {
                html += '<option value="' + s.orgId + '">' + AquaMES.escapeHtml(s.orgCode + ' - ' + s.orgName) + '</option>';
            });
            if ((list || []).length === 0) {
                html += '<option value="" disabled>该工序未配置启用的工序工站</option>';
            }
            $sel.html(html);
        });
    }

    function loadEmployees(stationId) {
        var $sel = $('#report-empId');
        if (!stationId) {
            $sel.html('<option value="">请先选择工位</option>');
            return;
        }
        $sel.html('<option value="">加载中...</option>');
        AquaMES.get('/api/production/options/employees', { stationId: stationId }, function (list) {
            var html = '<option value="">请选择已绑定该工位的在职员工</option>';
            $.each(list || [], function (i, e) {
                html += '<option value="' + e.empId + '">'
                    + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName + (e.cardNo ? '（卡号 ' + e.cardNo + '）' : '')) + '</option>';
            });
            if ((list || []).length === 0) {
                html += '<option value="" disabled>该工位暂无绑定员工</option>';
            }
            $sel.html(html);
        });
    }

    function openAdd() {
        $('#report-form')[0].reset();
        state.wopMap = {};
        $('#report-woProcessId').html('<option value="">请先选择工单</option>');
        $('#report-stationId').html('<option value="">请先选择工单工序</option>');
        $('#report-empId').html('<option value="">请先选择工位</option>');
        AquaMES.fillDictSelect($('#report-source'), 'report_source', '1', null);
        $('#report-defectPieces').val('0');
        $('#report-palletCount, #report-weight, #report-workHours, #report-reportTime').val('');
        loadWorkOrders(null, function () {
            AquaMES.showModal('report-modal');
        });
    }

    function numberOrNull(val) {
        if (val === null || val === undefined || String(val).trim() === '') { return null; }
        var n = Number(val);
        return isNaN(n) ? null : n;
    }

    function saveReport() {
        var woId = $('#report-woId').val();
        var woProcessId = $('#report-woProcessId').val();
        var stationId = $('#report-stationId').val();
        var empId = $('#report-empId').val();
        var totalPieces = $('#report-totalPieces').val();
        var goodPieces = $('#report-goodPieces').val();
        var defectPieces = $('#report-defectPieces').val();
        if (!woId) { AquaMES.toast('请选择工单', 'warning'); return; }
        if (!woProcessId) { AquaMES.toast('请选择工单工序', 'warning'); return; }
        if (!stationId) { AquaMES.toast('请选择工位', 'warning'); return; }
        if (!empId) { AquaMES.toast('请选择员工', 'warning'); return; }
        var total = Number(totalPieces);
        var good = Number(goodPieces);
        var defect = defectPieces === '' ? 0 : Number(defectPieces);
        if (!totalPieces || isNaN(total) || total <= 0 || Math.floor(total) !== total) {
            AquaMES.toast('总片数必须为大于 0 的整数', 'warning');
            return;
        }
        if (goodPieces === '' || isNaN(good) || good < 0 || Math.floor(good) !== good) {
            AquaMES.toast('请输入不小于 0 的整数成品片数', 'warning');
            return;
        }
        if (isNaN(defect) || defect < 0 || Math.floor(defect) !== defect) {
            AquaMES.toast('请输入不小于 0 的整数残次片数', 'warning');
            return;
        }
        if (good > total) { AquaMES.toast('成品片数不能超过总片数', 'warning'); return; }
        if (good + defect > total) { AquaMES.toast('成品片数与残次片数之和不能超过总片数', 'warning'); return; }
        var wop = state.wopMap[woProcessId];
        if (wop) {
            var remaining = Number(wop.planQty || 0) - Number(wop.finishQty || 0);
            if (total > remaining + 1e-9) {
                AquaMES.toast('本次总片数超过工序剩余可报工数量（剩余 ' + remaining + '）', 'warning');
                return;
            }
        }
        var weight = numberOrNull($('#report-weight').val());
        var workHours = numberOrNull($('#report-workHours').val());
        var palletCount = numberOrNull($('#report-palletCount').val());
        if (weight !== null && weight < 0) { AquaMES.toast('重量不能为负数', 'warning'); return; }
        if (workHours !== null && workHours < 0) { AquaMES.toast('工时不能为负数', 'warning'); return; }
        if (palletCount !== null && (palletCount < 0 || Math.floor(palletCount) !== palletCount)) {
            AquaMES.toast('盘数必须为不小于 0 的整数', 'warning');
            return;
        }
        var reportTime = $('#report-reportTime').val();
        var dto = {
            woId: Number(woId),
            woProcessId: Number(woProcessId),
            empId: Number(empId),
            stationId: Number(stationId),
            totalPieces: total,
            goodPieces: good,
            defectPieces: defect,
            weight: weight,
            palletCount: palletCount,
            workHours: workHours,
            reportTime: reportTime ? reportTime.replace('T', ' ') : null,
            source: $('#report-source').val() ? Number($('#report-source').val()) : null,
            remark: $('#report-remark').val().trim()
        };
        AquaMES.postJson('/api/production/report/add', dto, function () {
            AquaMES.hideModal('report-modal');
            AquaMES.toast('生产报工成功，工序与工单进度已更新', 'success');
            loadList(1);
        });
    }

    function deleteReport(reportId) {
        var r = state.rows[reportId];
        if (!r) { return; }
        AquaMES.confirmAction('确定删除这条报工记录吗？删除后将重新汇总该工序完工/合格/残次数量，并回退或恢复工序状态。', function () {
            AquaMES.postForm('/api/production/report/delete', { reportId: reportId }, function () {
                AquaMES.toast('报工记录已删除并重新汇总', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('report_source', function () {
            AquaMES.fillDictSelect($('#q-source'), 'report_source', '', '全部');
        });
        loadList(1);

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-report').on('click', openAdd);
        $('#btn-save-report').on('click', saveReport);

        $('#report-woId').on('change', function () {
            $('#report-stationId').html('<option value="">请先选择工单工序</option>');
            $('#report-empId').html('<option value="">请先选择工位</option>');
            loadWoProcesses($(this).val());
        });
        $('#report-woProcessId').on('change', function () {
            var wop = state.wopMap[$(this).val()];
            loadStations(wop ? wop.processId : null);
        });
        $('#report-stationId').on('change', function () {
            loadEmployees($(this).val());
        });
        $('#report-totalPieces, #report-goodPieces').on('input', function () {
            // 默认把残次片数同步为“总片数 - 成品片数”，用户仍可自行改小（允许有未分类的损耗）
            var t = parseInt($('#report-totalPieces').val(), 10);
            var g = parseInt($('#report-goodPieces').val(), 10);
            if (!isNaN(t) && !isNaN(g) && g >= 0 && g <= t) {
                $('#report-defectPieces').val(t - g);
            }
        });
        $('#report-tbody').on('click', 'button[data-act="del"]', function () {
            deleteReport(Number($(this).data('id')));
        });
    });
})(jQuery);
