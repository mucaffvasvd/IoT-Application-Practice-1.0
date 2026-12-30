/* 路线工序页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null, routes: [], processes: [], initialRouteId: null };

    function routeStatusText(status) {
        var text = AquaMES.dictLabel('route_status', status);
        if (text) { return text; }
        if (status === 0) { return '草稿'; }
        if (status === 1) { return '启用'; }
        if (status === 2) { return '停用'; }
        return '状态' + status;
    }

    function loadOptions(cb) {
        AquaMES.get('/api/process/route/options', {}, function (routes) {
            state.routes = routes || [];
            AquaMES.get('/api/process/process/options', {}, function (processes) {
                state.processes = processes || [];
                if (cb) { cb(); }
            });
        });
    }

    function fillRouteSelect($sel, selectedId, placeholder) {
        var html = '';
        if (placeholder !== null && placeholder !== undefined) {
            html += '<option value="">' + AquaMES.escapeHtml(placeholder) + '</option>';
        }
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        $.each(state.routes, function (i, r) {
            var label = r.routeCode + ' - ' + r.routeName + ' [' + routeStatusText(r.status) + ']';
            html += '<option value="' + r.routeId + '"' + (String(r.routeId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(label) + '</option>';
        });
        $sel.html(html);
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

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            routeId: $('#q-routeId').val(),
            processId: $('#q-processId').val(),
            mustQc: $('#q-mustQc').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/process/routeProcess/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无路线工序数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.rpId] = r;
                    var qcText = AquaMES.dictLabel('yes_no', r.mustQc) || (r.mustQc === 1 ? '是' : '否');
                    var qcBadge = r.mustQc === 1
                        ? '<span class="badge text-bg-warning">' + AquaMES.escapeHtml(qcText) + '</span>'
                        : '<span class="badge text-bg-light border">' + AquaMES.escapeHtml(qcText) + '</span>';
                    var ops = '';
                    if (r.routeStatus !== 1) {
                        if (window.AQ_PERMS.edit) {
                            ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + r.rpId + '">修改</button>';
                        }
                        if (window.AQ_PERMS.del) {
                            ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + r.rpId + '">删除</button>';
                        }
                    }
                    if (!ops) {
                        ops = r.routeStatus === 1
                            ? '<span class="text-muted small">路线启用中</span>'
                            : '<span class="text-muted small">-</span>';
                    }
                    html += '<tr>' +
                        '<td class="fw-semibold">' + (r.seqNo === null || r.seqNo === undefined ? '-' : r.seqNo) + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.routeCode || '') + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(r.routeName || '') + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.processCode || '') + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(r.processName || '') + '</td>' +
                        '<td>' + (r.stdHours === null || r.stdHours === undefined ? '0.00' : Number(r.stdHours).toFixed(2)) + '</td>' +
                        '<td>' + qcBadge + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(r.remark || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + ops + '</td>' +
                        '</tr>';
                });
            }
            $('#rp-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#rp-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#rp-pager'), page, loadList);
        });
    }

    function onProcessChange() {
        if (state.editing) { return; }
        var pid = $('#rp-processId').val();
        if (!pid) { return; }
        var target = String(pid);
        var found = null;
        $.each(state.processes, function (i, p) {
            if (String(p.processId) === target) { found = p; return false; }
        });
        if (found) {
            $('#rp-stdHours').val(found.stdHours === null || found.stdHours === undefined ? '0' : Number(found.stdHours));
            $('#rp-mustQc').val(String(found.isQc === 1 ? 1 : 0));
        }
    }

    function onRouteChange() {
        if (state.editing) { return; }
        var rid = $('#rp-routeId').val();
        if (!rid) { return; }
        AquaMES.get('/api/process/routeProcess/page', { pageNum: 1, pageSize: 100, routeId: rid }, function (page) {
            var maxSeq = 0;
            $.each(page.list || [], function (i, r) {
                if (r.seqNo && r.seqNo > maxSeq) { maxSeq = r.seqNo; }
            });
            $('#rp-seqNo').val(maxSeq + 1);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#rp-form')[0].reset();
        $('#rp-rpId').val('');
        $('#rp-modal-title').text('新增路线工序');
        fillRouteSelect($('#rp-routeId'), state.initialRouteId, '请选择工艺路线');
        fillProcessSelect($('#rp-processId'), null, '请选择工序', true);
        $('#rp-routeId').prop('disabled', false);
        $('#rp-processId').prop('disabled', false);
        $('#rp-seqNo').val('1');
        $('#rp-stdHours').val('');
        AquaMES.fillDictSelect($('#rp-mustQc'), 'yes_no', '0', null);
        AquaMES.showModal('rp-modal');
        if ($('#rp-routeId').val()) { onRouteChange(); }
    }

    function openEdit(rpId) {
        var row = state.rows[rpId];
        if (!row) { return; }
        state.editing = row;
        $('#rp-modal-title').text('修改路线工序 - ' + (row.routeCode || '') + ' / ' + (row.processName || ''));
        $('#rp-rpId').val(row.rpId);
        fillRouteSelect($('#rp-routeId'), row.routeId, null);
        fillProcessSelect($('#rp-processId'), row.processId, null, false);
        $('#rp-routeId').prop('disabled', true);
        $('#rp-processId').prop('disabled', true);
        $('#rp-seqNo').val(row.seqNo === null || row.seqNo === undefined ? '' : row.seqNo);
        $('#rp-stdHours').val(row.stdHours === null || row.stdHours === undefined ? '' : Number(row.stdHours));
        AquaMES.fillDictSelect($('#rp-mustQc'), 'yes_no', String(row.mustQc === null || row.mustQc === undefined ? 0 : row.mustQc), null);
        $('#rp-remark').val(row.remark || '');
        AquaMES.showModal('rp-modal');
    }

    function saveRp() {
        var isEdit = !!state.editing;
        var routeId = $('#rp-routeId').val();
        var processId = $('#rp-processId').val();
        var seqText = $('#rp-seqNo').val();
        var stdText = $('#rp-stdHours').val();
        var mustQcText = $('#rp-mustQc').val();
        if (!routeId) { AquaMES.toast('请选择工艺路线', 'warning'); return; }
        if (!processId) { AquaMES.toast('请选择工序', 'warning'); return; }
        var seqNo = parseInt(seqText, 10);
        if (!seqText || isNaN(seqNo) || seqNo < 1) { AquaMES.toast('工序顺序号必须大于等于 1', 'warning'); return; }
        var stdHours = stdText === '' ? null : Number(stdText);
        if (stdHours !== null && (isNaN(stdHours) || stdHours < 0)) { AquaMES.toast('标准工时不能为负数', 'warning'); return; }
        if (mustQcText === '') { AquaMES.toast('请选择是否必检', 'warning'); return; }
        var dto = {
            rpId: isEdit ? state.editing.rpId : null,
            routeId: Number(routeId),
            processId: Number(processId),
            seqNo: seqNo,
            stdHours: stdHours,
            mustQc: parseInt(mustQcText, 10),
            remark: $('#rp-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/process/routeProcess/edit' : '/api/process/routeProcess/add', dto, function () {
            AquaMES.hideModal('rp-modal');
            AquaMES.toast(isEdit ? '路线工序修改成功' : '路线工序新增成功', 'success');
            loadList();
        });
    }

    function deleteRp(rpId) {
        var r = state.rows[rpId];
        if (!r) { return; }
        AquaMES.confirmAction('确定删除路线“' + (r.routeCode || '') + '”中的工序“' + (r.processName || '') + '”（顺序 ' + r.seqNo + '）吗？', function () {
            AquaMES.postForm('/api/process/routeProcess/delete', { rpId: rpId }, function () {
                AquaMES.toast('路线工序已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        var query = new URLSearchParams(window.location.search);
        var rid = query.get('routeId');
        if (rid && /^\d+$/.test(rid)) {
            state.initialRouteId = Number(rid);
        }

        AquaMES.loadDict('route_status', function () {
            AquaMES.loadDict('yes_no', function () {
                AquaMES.fillDictSelect($('#q-mustQc'), 'yes_no', '', '全部');
                loadOptions(function () {
                    fillRouteSelect($('#q-routeId'), state.initialRouteId, '全部');
                    fillProcessSelect($('#q-processId'), null, '全部', false);
                    loadList(1);
                });
            });
        });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#btn-add-rp').on('click', openAdd);
        $('#btn-save-rp').on('click', saveRp);
        $('#rp-processId').on('change', onProcessChange);
        $('#rp-routeId').on('change', onRouteChange);
        $('#rp-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'del') { deleteRp(id); }
        });
    });
})(jQuery);