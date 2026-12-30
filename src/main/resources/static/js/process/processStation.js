/* 工序工站页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null, processes: [], stations: [], equipments: [] };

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

    function loadOptions(cb) {
        AquaMES.get('/api/process/process/options', {}, function (processes) {
            state.processes = processes || [];
            AquaMES.get('/api/base/org/options', {}, function (orgs) {
                state.stations = $.grep(orgs || [], function (o) { return o.orgType === 5; });
                AquaMES.get('/api/equipment/equipment/options', {}, function (equipments) {
                    state.equipments = equipments || [];
                    if (cb) { cb(); }
                });
            });
        });
    }

    function fillProcessSelect($sel, selectedId, placeholder, activeOnly) {
        var html = '';
        if (placeholder !== null && placeholder !== undefined) {
            html += '<option value="">' + AquaMES.escapeHtml(placeholder) + '</option>';
        }
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        $.each(state.processes, function (i, p) {
            var isTarget = String(p.processId) === target;
            if (activeOnly && p.status !== 1 && !isTarget) { return; }
            var label = p.processCode + ' - ' + p.processName + (p.status === 1 ? '' : ' [停用]');
            html += '<option value="' + p.processId + '"' + (isTarget ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(label) + '</option>';
        });
        $sel.html(html);
    }

    function fillStationSelect($sel, selectedId, placeholder) {
        var html = '';
        if (placeholder !== null && placeholder !== undefined) {
            html += '<option value="">' + AquaMES.escapeHtml(placeholder) + '</option>';
        }
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        $.each(state.stations, function (i, o) {
            var label = o.orgCode + ' - ' + o.orgName + (o.status === 0 ? '' : ' [停用]');
            html += '<option value="' + o.orgId + '"' + (String(o.orgId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(label) + '</option>';
        });
        $sel.html(html);
    }

    function fillEquipmentSelect($sel, selectedId) {
        var html = '<option value="">不绑定采集设备</option>';
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        $.each(state.equipments, function (i, e) {
            var label = e.equipmentCode + ' - ' + e.equipmentName + (e.equipmentType ? '（' + e.equipmentType + '）' : '');
            html += '<option value="' + e.equipmentId + '"' + (String(e.equipmentId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(label) + '</option>';
        });
        $sel.html(html);
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            processId: $('#q-processId').val(),
            stationId: $('#q-stationId').val(),
            collectMode: $('#q-collectMode').val(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/process/processStation/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="8" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无工序工站配置</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    var key = r.processId + '_' + r.stationId;
                    state.rows[key] = r;
                    var statusBadge = r.status === 1
                        ? '<span class="badge text-bg-success">启用</span>'
                        : '<span class="badge text-bg-secondary">停用</span>';
                    var eqHtml = r.equipmentId
                        ? '<span class="aq-code">' + AquaMES.escapeHtml(r.equipmentCode || '') + '</span> ' + AquaMES.escapeHtml(r.equipmentName || '')
                        : '<span class="text-muted">-</span>';
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-pid="' + r.processId + '" data-sid="' + r.stationId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-pid="' + r.processId + '" data-sid="' + r.stationId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.processCode || '') + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(r.processName || '') + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.stationCode || '') + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(r.stationName || '') + '</td>' +
                        '<td>' + eqHtml + '</td>' +
                        '<td>' + dictBadge('collect_mode', r.collectMode) + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#ps-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#ps-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#ps-pager'), page, loadList);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#ps-form')[0].reset();
        $('#ps-modal-title').text('新增工序工站');
        fillProcessSelect($('#ps-processId'), null, '请选择工序', true);
        fillStationSelect($('#ps-stationId'), null, '请选择工站');
        fillEquipmentSelect($('#ps-equipmentId'), null);
        $('#ps-processId').prop('disabled', false);
        $('#ps-stationId').prop('disabled', false);
        AquaMES.fillDictSelect($('#ps-collectMode'), 'collect_mode', '0', null);
        $('#ps-status').val('1');
        AquaMES.showModal('ps-modal');
    }

    function openEdit(processId, stationId) {
        var row = state.rows[processId + '_' + stationId];
        if (!row) { return; }
        state.editing = row;
        $('#ps-modal-title').text('修改工序工站 - ' + (row.processName || '') + ' / ' + (row.stationName || ''));
        fillProcessSelect($('#ps-processId'), row.processId, null, false);
        fillStationSelect($('#ps-stationId'), row.stationId, null);
        fillEquipmentSelect($('#ps-equipmentId'), row.equipmentId);
        $('#ps-processId').prop('disabled', true);
        $('#ps-stationId').prop('disabled', true);
        AquaMES.fillDictSelect($('#ps-collectMode'), 'collect_mode', String(row.collectMode === null || row.collectMode === undefined ? 0 : row.collectMode), null);
        $('#ps-status').val(String(row.status === null || row.status === undefined ? 1 : row.status));
        AquaMES.showModal('ps-modal');
    }

    function savePs() {
        var isEdit = !!state.editing;
        var processId = $('#ps-processId').val();
        var stationId = $('#ps-stationId').val();
        var equipmentId = $('#ps-equipmentId').val();
        var collectModeText = $('#ps-collectMode').val();
        if (!processId) { AquaMES.toast('请选择工序', 'warning'); return; }
        if (!stationId) { AquaMES.toast('请选择工站', 'warning'); return; }
        if (collectModeText === '') { AquaMES.toast('请选择采集方式', 'warning'); return; }
        var dto = {
            processId: Number(processId),
            stationId: Number(stationId),
            equipmentId: equipmentId ? Number(equipmentId) : null,
            collectMode: parseInt(collectModeText, 10),
            status: parseInt($('#ps-status').val(), 10)
        };
        AquaMES.postJson(isEdit ? '/api/process/processStation/edit' : '/api/process/processStation/add', dto, function () {
            AquaMES.hideModal('ps-modal');
            AquaMES.toast(isEdit ? '工序工站修改成功' : '工序工站新增成功', 'success');
            loadList();
        });
    }

    function deletePs(processId, stationId) {
        var row = state.rows[processId + '_' + stationId];
        if (!row) { return; }
        AquaMES.confirmAction('确定删除工序“' + (row.processName || '') + '”与工站“' + (row.stationName || '') + '”的配置吗？', function () {
            AquaMES.postForm('/api/process/processStation/delete', { processId: processId, stationId: stationId }, function () {
                AquaMES.toast('工序工站配置已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('collect_mode', function () {
            AquaMES.fillDictSelect($('#q-collectMode'), 'collect_mode', '', '全部');
            loadOptions(function () {
                fillProcessSelect($('#q-processId'), null, '全部', false);
                fillStationSelect($('#q-stationId'), null, '全部');
                loadList(1);
            });
        });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#btn-add-ps').on('click', openAdd);
        $('#btn-save-ps').on('click', savePs);
        $('#ps-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var pid = Number($(this).data('pid'));
            var sid = Number($(this).data('sid'));
            if (act === 'edit') { openEdit(pid, sid); }
            else if (act === 'del') { deletePs(pid, sid); }
        });
    });
})(jQuery);