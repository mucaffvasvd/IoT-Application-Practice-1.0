/* 员工工位页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, employees: [], stations: [] };

    function stationLabel(o) {
        var depth = o.ancestors ? Math.max(0, String(o.ancestors).split(',').length - 1) : 0;
        var prefix = new Array(depth + 1).join('　　');
        return prefix + (depth > 0 ? '└ ' : '') + o.orgName + '（' + o.orgCode + '）';
    }

    function loadOptions(cb) {
        AquaMES.get('/api/base/org/options', {}, function (orgs) {
            state.stations = $.grep(orgs || [], function (o) { return o.orgType === 6 && o.status === 0; });
            AquaMES.get('/api/base/employee/options', {}, function (emps) {
                state.employees = emps || [];
                var searchHtml = '<option value="">全部</option>';
                var formHtml = '<option value="">请选择员工</option>';
                $.each(state.employees, function (i, e) {
                    var label = e.empNo + ' - ' + e.empName + (e.post ? '（' + e.post + '）' : '') + (e.status === 1 ? ' [离职]' : '');
                    formHtml += '<option value="' + e.empId + '">' + AquaMES.escapeHtml(label) + '</option>';
                });
                var formStation = '<option value="">请选择工位</option>';
                $.each(state.stations, function (i, s) {
                    var label = AquaMES.escapeHtml(stationLabel(s));
                    searchHtml += '<option value="' + s.orgId + '">' + label + '</option>';
                    formStation += '<option value="' + s.orgId + '">' + label + '</option>';
                });
                $('#q-stationId').html(searchHtml);
                $('#es-empId').html(formHtml);
                $('#es-stationId').html(formStation);
                if (cb) { cb(); }
            });
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            empNo: $('#q-empNo').val().trim(),
            empName: $('#q-empName').val().trim(),
            stationId: $('#q-stationId').val(),
            isPrimary: $('#q-isPrimary').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/base/employee-station/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无绑定数据</td></tr>';
            } else {
                $.each(page.list, function (i, b) {
                    state.rows[b.empId + '_' + b.stationId] = b;
                    var primary = b.isPrimary === '1';
                    var badge = primary
                        ? '<span class="badge text-bg-primary">主岗</span>'
                        : '<span class="badge text-bg-light border">兼岗</span>';
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        if (primary) {
                            ops += '<button class="btn btn-outline-secondary btn-sm me-1" data-act="setSecondary" data-emp="' + b.empId + '" data-station="' + b.stationId + '">设为兼岗</button>';
                        } else {
                            ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="setPrimary" data-emp="' + b.empId + '" data-station="' + b.stationId + '">设为主岗</button>';
                        }
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-emp="' + b.empId + '" data-station="' + b.stationId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(b.empNo) + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(b.empName) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.post || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.empOrgName || '-') + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(b.stationCode || '') + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(b.stationName || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.stationParentName || '-') + '</td>' +
                        '<td>' + badge + '</td>' +
                        '<td class="text-muted">' + AquaMES.formatDateTime(b.bindTime) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#es-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#es-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#es-pager'), page, loadList);
        });
    }

    function openAdd() {
        $('#es-form')[0].reset();
        $('#es-isPrimary').val('0');
        loadOptions();
        AquaMES.showModal('es-modal');
    }

    function saveBinding() {
        var empId = $('#es-empId').val();
        var stationId = $('#es-stationId').val();
        if (!empId) { AquaMES.toast('请选择员工', 'warning'); return; }
        if (!stationId) { AquaMES.toast('请选择工位', 'warning'); return; }
        AquaMES.postJson('/api/base/employee-station/add', {
            empId: Number(empId),
            stationId: Number(stationId),
            isPrimary: $('#es-isPrimary').val()
        }, function () {
            AquaMES.hideModal('es-modal');
            AquaMES.toast('绑定成功', 'success');
            loadList();
        });
    }

    function changePrimary(empId, stationId, isPrimary) {
        AquaMES.postJson('/api/base/employee-station/changePrimary', {
            empId: empId,
            stationId: stationId,
            isPrimary: isPrimary
        }, function () {
            AquaMES.toast(isPrimary === '1' ? '已设为主岗' : '已设为兼岗', 'success');
            loadList();
        });
    }

    function deleteBinding(empId, stationId) {
        var b = state.rows[empId + '_' + stationId] || {};
        AquaMES.confirmAction('确定删除“' + (b.empName || empId) + '”在工位“' + (b.stationName || stationId) + '”的绑定吗？', function () {
            AquaMES.postForm('/api/base/employee-station/delete', { empId: empId, stationId: stationId }, function () {
                AquaMES.toast('绑定已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        loadOptions();
        loadList(1);

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-binding').on('click', openAdd);
        $('#btn-save-es').on('click', saveBinding);
        $('#es-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var empId = Number($(this).data('emp'));
            var stationId = Number($(this).data('station'));
            if (act === 'setPrimary') { changePrimary(empId, stationId, '1'); }
            else if (act === 'setSecondary') { changePrimary(empId, stationId, '0'); }
            else if (act === 'del') { deleteBinding(empId, stationId); }
        });
    });
})(jQuery);
