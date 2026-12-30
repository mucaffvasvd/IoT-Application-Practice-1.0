/* 上岗记录页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, stations: [], employees: [] };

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

    function loadBaseOptions(cb) {
        AquaMES.get('/api/base/org/options', {}, function (orgs) {
            state.stations = $.grep(orgs || [], function (o) {
                return o.orgType === 6 && o.status === 0;
            });
            AquaMES.get('/api/base/employee/options', {}, function (emps) {
                state.employees = $.grep(emps || [], function (e) { return e.status === 0; });
                if (cb) { cb(); }
            });
        });
    }

    function stationOptionsHtml(placeholder) {
        var html = '<option value="">' + placeholder + '</option>';
        $.each(state.stations, function (i, s) {
            html += '<option value="' + s.orgId + '">' + AquaMES.escapeHtml(s.orgCode + ' - ' + s.orgName) + '</option>';
        });
        return html;
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/production/attendance/page', {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            keyword: $('#q-keyword').val().trim(),
            stationId: $('#q-stationId').val(),
            status: $('#q-status').val(),
            source: $('#q-source').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        }, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="11" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无上岗记录数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.attId] = r;
                    var ops = '';
                    if (r.status === 0 && window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm" data-act="checkout" data-id="' + r.attId + '">下岗</button>';
                    }
                    var empHtml = r.empName
                        ? esc(r.empName) + ' <span class="text-muted small">' + esc(r.empNo) + '</span>'
                        : '<span class="text-danger small">未匹配员工</span>';
                    html += '<tr>' +
                        '<td>' + empHtml + '</td>' +
                        '<td><span class="aq-code">' + esc(r.cardNo) + '</span></td>' +
                        '<td>' + esc(r.stationName) + '</td>' +
                        '<td>' + (r.woId ? '<a class="aq-code" href="/production/work-order/' + r.woId + '">' + esc(r.woNo) + '</a>' : '<span class="text-muted">-</span>') + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.onTime) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.offTime) + '</td>' +
                        '<td>' + esc(r.workHours === null || r.workHours === undefined ? '-' : r.workHours) + '</td>' +
                        '<td>' + esc(AquaMES.dictLabel('attendance_source', r.source) || '-') + '</td>' +
                        '<td>' + dictBadge('attendance_status', r.status) + '</td>' +
                        '<td class="small text-muted">' + esc(r.remark) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#attendance-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#attendance-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#attendance-pager'), page, loadList);
        });
    }

    function openAdd() {
        $('#attendance-form')[0].reset();
        $('#att-stationId').html(stationOptionsHtml('请选择工位'));
        $('#att-cardNo').val('');
        var empHtml = '<option value="">不指定员工（按卡号匹配，可留空）</option>';
        $.each(state.employees, function (i, e) {
            empHtml += '<option value="' + e.empId + '">'
                + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName + (e.cardNo ? '（卡号 ' + e.cardNo + '）' : '（未绑卡）')) + '</option>';
        });
        $('#att-empId').html(empHtml);
        AquaMES.fillDictSelect($('#att-source'), 'attendance_source', '2', null);
        $('#att-woId').html('<option value="">不关联工单</option>');
        AquaMES.get('/api/production/options/workOrders', { activeOnly: true }, function (list) {
            var html = '<option value="">不关联工单</option>';
            $.each(list || [], function (i, wo) {
                html += '<option value="' + wo.woId + '">' + AquaMES.escapeHtml(wo.woNo + ' - ' + (wo.productName || '')) + '</option>';
            });
            $('#att-woId').html(html);
            AquaMES.showModal('attendance-modal');
        });
    }

    function findByCard(cardNo) {
        for (var i = 0; i < state.employees.length; i++) {
            if (state.employees[i].cardNo && String(state.employees[i].cardNo) === String(cardNo)) {
                return state.employees[i];
            }
        }
        return null;
    }

    function saveAttendance() {
        var cardNo = $('#att-cardNo').val().trim();
        var empId = $('#att-empId').val();
        var stationId = $('#att-stationId').val();
        if (!cardNo && !empId) {
            AquaMES.toast('卡号与员工至少填写一项', 'warning');
            return;
        }
        if (!stationId) {
            AquaMES.toast('请选择工位', 'warning');
            return;
        }
        if (cardNo && empId) {
            var selected = null;
            for (var i = 0; i < state.employees.length; i++) {
                if (String(state.employees[i].empId) === String(empId)) { selected = state.employees[i]; break; }
            }
            if (selected && selected.cardNo && String(selected.cardNo) !== cardNo) {
                AquaMES.toast('卡号与所选员工不一致，请核对或清空其中一项', 'warning');
                return;
            }
        }
        var dto = {
            empId: empId ? Number(empId) : null,
            cardNo: cardNo || null,
            stationId: Number(stationId),
            woId: $('#att-woId').val() ? Number($('#att-woId').val()) : null,
            source: $('#att-source').val() ? Number($('#att-source').val()) : null,
            remark: $('#att-remark').val().trim()
        };
        AquaMES.postJson('/api/production/attendance/checkIn', dto, function () {
            AquaMES.hideModal('attendance-modal');
            AquaMES.toast('上岗登记成功', 'success');
            loadList(1);
        });
    }

    function checkOut(attId) {
        var r = state.rows[attId];
        if (!r) { return; }
        AquaMES.confirmAction('确定为员工“' + (r.empName || '未知') + '”办理下岗吗？工时将按当前时间与上岗时间之差自动计算。', function () {
            AquaMES.postForm('/api/production/attendance/checkOut', { attId: attId }, function () {
                AquaMES.toast('下岗办理成功', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('attendance_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'attendance_status', '', '全部');
        });
        AquaMES.loadDict('attendance_source', function () {
            AquaMES.fillDictSelect($('#q-source'), 'attendance_source', '', '全部');
        });
        loadBaseOptions(function () {
            $('#q-stationId').html(stationOptionsHtml('全部'));
            loadList(1);
        });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-attendance').on('click', openAdd);
        $('#btn-save-attendance').on('click', saveAttendance);
        $('#att-cardNo').on('blur', function () {
            var cardNo = $(this).val().trim();
            if (!cardNo) { return; }
            var emp = findByCard(cardNo);
            if (emp) {
                $('#att-empId').val(String(emp.empId));
            }
        });
        $('#attendance-tbody').on('click', 'button[data-act="checkout"]', function () {
            checkOut(Number($(this).data('id')));
        });
    });
})(jQuery);
