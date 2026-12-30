/* 派工任务页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null, wopMap: {}, workOrders: [] };

    function dictBadge(dictType, value) {
        var label = AquaMES.dictLabel(dictType, value);
        if (!label) { label = value === null || value === undefined ? '-' : String(value); }
        var cls = 'text-bg-light border';
        var items = AquaMES.dictItems(dictType) || [];
        for (var i = 0; i < items.length; i++) {
            if (String(items[i].dictValue) === String(value) && items[i].cssClass) {
                cls = items[i].cssClass;
                break;
            }
        }
        return '<span class="badge ' + AquaMES.escapeHtml(cls) + '">' + AquaMES.escapeHtml(label) + '</span>';
    }

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/production/dispatch/page', {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            woNo: $('#q-woNo').val().trim(),
            processName: $('#q-processName').val().trim(),
            empName: $('#q-empName').val().trim(),
            status: $('#q-status').val()
        }, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="12" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无派工任务数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.dispatchId] = r;
                    var ops = '';
                    if ((r.status === 0 || r.status === 1) && window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm" data-act="edit" data-id="' + r.dispatchId + '">修改</button>';
                    }
                    var procProgress = esc(r.wopFinishQty === null || r.wopFinishQty === undefined ? 0 : r.wopFinishQty) + ' / ' + esc(r.wopPlanQty);
                    html += '<tr>' +
                        '<td><a class="aq-code" href="/production/work-order/' + r.woId + '">' + esc(r.woNo) + '</a></td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td><span class="aq-code">' + esc(r.processCode) + '</span> ' + esc(r.processName) + '</td>' +
                        '<td>' + esc(r.stationName) + (r.stationCode ? ' <span class="text-muted small">' + esc(r.stationCode) + '</span>' : '') + '</td>' +
                        '<td>' + esc(r.empName) + (r.empNo ? ' <span class="text-muted small">' + esc(r.empNo) + '</span>' : '') + '</td>' +
                        '<td>' + esc(r.planQty) + '</td>' +
                        '<td>' + procProgress + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.dispatchTime) + '</td>' +
                        '<td>' + esc(r.dispatcherName) + '</td>' +
                        '<td>' + dictBadge('dispatch_status', r.status) + '</td>' +
                        '<td class="small text-muted">' + esc(r.remark) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#dispatch-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#dispatch-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#dispatch-pager'), page, loadList);
        });
    }

    function loadWorkOrders(selectedId, cb) {
        AquaMES.get('/api/production/options/workOrders', { activeOnly: true }, function (list) {
            state.workOrders = list || [];
            var html = '<option value="">请选择已发布/生产中的工单</option>';
            var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
            var found = false;
            $.each(state.workOrders, function (i, wo) {
                if (String(wo.woId) === target) { found = true; }
                html += '<option value="' + wo.woId + '"' + (String(wo.woId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(wo.woNo + ' - ' + (wo.productName || '') + '（计划 ' + wo.planQty + '）') + '</option>';
            });
            if (target && !found && state.editing) {
                html += '<option value="' + state.editing.woId + '" selected>'
                    + AquaMES.escapeHtml(state.editing.woNo + ' - ' + (state.editing.productName || '')) + '</option>';
            }
            $('#dispatch-woId').html(html);
            if (cb) { cb(); }
        });
    }

    function loadWoProcesses(woId, selectedWopId, cb) {
        var $sel = $('#dispatch-woProcessId');
        if (!woId) {
            $sel.html('<option value="">请先选择工单</option>');
            state.wopMap = {};
            if (cb) { cb(null); }
            return;
        }
        $sel.html('<option value="">加载中...</option>');
        AquaMES.get('/api/production/options/woProcesses', { woId: woId, activeOnly: false }, function (list) {
            state.wopMap = {};
            var html = '<option value="">请选择未完工工序</option>';
            var target = selectedWopId === null || selectedWopId === undefined ? '' : String(selectedWopId);
            $.each(list || [], function (i, p) {
                state.wopMap[p.wopId] = p;
                if (p.status === 2 && String(p.wopId) !== target) { return; }
                html += '<option value="' + p.wopId + '"' + (String(p.wopId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(p.seqNo + '. ' + p.processCode + ' ' + p.processName + '（计划 ' + p.planQty + '，已完工 ' + (p.finishQty || 0) + '）') + '</option>';
            });
            $sel.html(html);
            var selected = state.wopMap[target] || null;
            if (cb) { cb(selected); }
        });
    }

    function loadStations(processId, selectedStationId, cb) {
        var $sel = $('#dispatch-stationId');
        if (!processId) {
            $sel.html('<option value="">请先选择工单工序</option>');
            if (cb) { cb(); }
            return;
        }
        $sel.html('<option value="">加载中...</option>');
        AquaMES.get('/api/production/options/stations', { processId: processId }, function (list) {
            var html = '<option value="">请选择工位</option>';
            var target = selectedStationId === null || selectedStationId === undefined ? '' : String(selectedStationId);
            $.each(list || [], function (i, s) {
                html += '<option value="' + s.orgId + '"' + (String(s.orgId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(s.orgCode + ' - ' + s.orgName) + '</option>';
            });
            if ((list || []).length === 0) {
                html += '<option value="" disabled>该工序未配置启用的工序工站</option>';
            }
            $sel.html(html);
            if (cb) { cb(); }
        });
    }

    function loadEmployees(stationId, selectedEmpId, cb) {
        var $sel = $('#dispatch-empId');
        if (!stationId) {
            $sel.html('<option value="">请先选择工位</option>');
            if (cb) { cb(); }
            return;
        }
        $sel.html('<option value="">加载中...</option>');
        AquaMES.get('/api/production/options/employees', { stationId: stationId }, function (list) {
            var html = '<option value="">请选择已绑定该工位的在职员工</option>';
            var target = selectedEmpId === null || selectedEmpId === undefined ? '' : String(selectedEmpId);
            $.each(list || [], function (i, e) {
                html += '<option value="' + e.empId + '"' + (String(e.empId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName + (e.cardNo ? '（卡号 ' + e.cardNo + '）' : '')) + '</option>';
            });
            if ((list || []).length === 0) {
                html += '<option value="" disabled>该工位暂无绑定员工</option>';
            }
            $sel.html(html);
            if (cb) { cb(); }
        });
    }

    function fillStatusSelect(current) {
        var items = AquaMES.dictItems('dispatch_status') || [];
        var html = '';
        $.each(items, function (i, d) {
            var v = Number(d.dictValue);
            if (current === 1 && v === 0) { return; }
            html += '<option value="' + d.dictValue + '">' + AquaMES.escapeHtml(d.dictLabel) + '</option>';
        });
        $('#dispatch-status').html(html).val(String(current));
    }

    function setAssignmentDisabled(disabled) {
        $('#dispatch-woId, #dispatch-woProcessId, #dispatch-stationId, #dispatch-empId, #dispatch-planQty').prop('disabled', !!disabled);
    }

    function openAdd() {
        state.editing = null;
        $('#dispatch-form')[0].reset();
        $('#dispatch-dispatchId').val('');
        $('#dispatch-modal-title').text('新增派工任务');
        setAssignmentDisabled(false);
        $('#dispatch-status-wrap').addClass('d-none');
        $('#dispatch-woProcessId').html('<option value="">请先选择工单</option>');
        $('#dispatch-stationId').html('<option value="">请先选择工单工序</option>');
        $('#dispatch-empId').html('<option value="">请先选择工位</option>');
        loadWorkOrders(null, function () {
            AquaMES.showModal('dispatch-modal');
        });
    }

    function openEdit(dispatchId) {
        AquaMES.get('/api/production/dispatch/' + dispatchId, {}, function (vo) {
            state.editing = vo;
            $('#dispatch-form')[0].reset();
            $('#dispatch-dispatchId').val(vo.dispatchId);
            $('#dispatch-modal-title').text('修改派工任务 #' + vo.dispatchId);
            $('#dispatch-remark').val(vo.remark || '');
            loadWorkOrders(vo.woId, function () {
                $('#dispatch-woId').prop('disabled', true);
                loadWoProcesses(vo.woId, vo.woProcessId, function (wop) {
                    $('#dispatch-woProcessId').prop('disabled', true);
                    var processId = wop ? wop.processId : vo.processId;
                    loadStations(processId, vo.stationId, function () {
                        $('#dispatch-stationId').prop('disabled', true);
                        loadEmployees(vo.stationId, vo.empId, function () {
                            $('#dispatch-empId').prop('disabled', true);
                            $('#dispatch-planQty').val(vo.planQty);
                            if (vo.status === 1) {
                                $('#dispatch-planQty').prop('disabled', true);
                            } else {
                                $('#dispatch-planQty').prop('disabled', false);
                                $('#dispatch-woId, #dispatch-woProcessId, #dispatch-stationId, #dispatch-empId').prop('disabled', false);
                            }
                            $('#dispatch-status-wrap').removeClass('d-none');
                            fillStatusSelect(vo.status);
                            AquaMES.showModal('dispatch-modal');
                        });
                    });
                });
            });
        });
    }

    function saveDispatch() {
        var isEdit = !!state.editing;
        var woProcessId = $('#dispatch-woProcessId').val();
        var stationId = $('#dispatch-stationId').val();
        var empId = $('#dispatch-empId').val();
        var planQty = $('#dispatch-planQty').val();
        if (!woProcessId) { AquaMES.toast('请选择工单工序', 'warning'); return; }
        if (!stationId) { AquaMES.toast('请选择工位', 'warning'); return; }
        if (!empId) { AquaMES.toast('请选择员工', 'warning'); return; }
        if (!planQty || Number(planQty) <= 0) { AquaMES.toast('请输入大于 0 的派工数量', 'warning'); return; }
        var wop = state.wopMap[woProcessId];
        if (!isEdit && wop) {
            var remain = Number(wop.planQty || 0) - Number(wop.finishQty || 0);
            if (Number(planQty) > Number(wop.planQty || 0)) {
                AquaMES.toast('派工数量不能超过工序计划数量 ' + wop.planQty, 'warning');
                return;
            }
        }
        var dto = {
            dispatchId: isEdit ? state.editing.dispatchId : null,
            woProcessId: Number(woProcessId),
            stationId: Number(stationId),
            empId: Number(empId),
            planQty: Number(planQty),
            remark: $('#dispatch-remark').val().trim()
        };
        if (isEdit) {
            dto.status = Number($('#dispatch-status').val());
        }
        AquaMES.postJson(isEdit ? '/api/production/dispatch/edit' : '/api/production/dispatch/add', dto, function () {
            AquaMES.hideModal('dispatch-modal');
            AquaMES.toast(isEdit ? '派工任务修改成功' : '派工任务已创建（待接单）', 'success');
            loadList();
        });
    }

    $(function () {
        AquaMES.loadDict('dispatch_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'dispatch_status', '', '全部');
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
        $('#btn-add-dispatch').on('click', openAdd);
        $('#btn-save-dispatch').on('click', saveDispatch);

        $('#dispatch-woId').on('change', function () {
            var woId = $(this).val();
            $('#dispatch-stationId').html('<option value="">请先选择工单工序</option>');
            $('#dispatch-empId').html('<option value="">请先选择工位</option>');
            loadWoProcesses(woId, null, null);
        });
        $('#dispatch-woProcessId').on('change', function () {
            var wopId = $(this).val();
            var wop = state.wopMap[wopId];
            $('#dispatch-empId').html('<option value="">请先选择工位</option>');
            loadStations(wop ? wop.processId : null, null, null);
        });
        $('#dispatch-stationId').on('change', function () {
            loadEmployees($(this).val(), null, null);
        });
        $('#dispatch-tbody').on('click', 'button[data-act="edit"]', function () {
            openEdit(Number($(this).data('id')));
        });
    });
})(jQuery);
