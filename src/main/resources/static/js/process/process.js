/* 工序管理页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null };

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            processCode: $('#q-processCode').val().trim(),
            processName: $('#q-processName').val().trim(),
            isQc: $('#q-isQc').val(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/process/process/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无工序数据</td></tr>';
            } else {
                $.each(page.list, function (i, p) {
                    state.rows[p.processId] = p;
                    var qcBadge = p.isQc === 1
                        ? '<span class="badge text-bg-warning">必检</span>'
                        : '<span class="badge text-bg-light border">免检</span>';
                    var statusBadge = p.status === 1
                        ? '<span class="badge text-bg-success">启用</span>'
                        : '<span class="badge text-bg-secondary">停用</span>';
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + p.processId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + p.processId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(p.processCode) + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(p.processName) + '</td>' +
                        '<td>' + (p.stdHours === null || p.stdHours === undefined ? '0.00' : Number(p.stdHours).toFixed(2)) + '</td>' +
                        '<td>' + qcBadge + '</td>' +
                        '<td>' + (p.sortNo === null || p.sortNo === undefined ? '-' : p.sortNo) + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(p.remark || '-') + '</td>' +
                        '<td class="small text-muted">' + AquaMES.escapeHtml(AquaMES.formatDateTime(p.updateTime || p.createTime)) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#proc-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#proc-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#proc-pager'), page, loadList);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#proc-form')[0].reset();
        $('#proc-processId').val('');
        $('#proc-modal-title').text('新增工序');
        $('#proc-stdHours').val('0');
        $('#proc-isQc').val('0');
        $('#proc-sortNo').val('0');
        $('#proc-status').val('1');
        AquaMES.showModal('proc-modal');
    }

    function openEdit(processId) {
        AquaMES.get('/api/process/process/' + processId, {}, function (p) {
            state.editing = p;
            $('#proc-modal-title').text('修改工序 - ' + p.processName);
            $('#proc-processId').val(p.processId);
            $('#proc-processCode').val(p.processCode || '');
            $('#proc-processName').val(p.processName || '');
            $('#proc-stdHours').val(p.stdHours === null || p.stdHours === undefined ? '0' : Number(p.stdHours));
            $('#proc-isQc').val(String(p.isQc === null || p.isQc === undefined ? 0 : p.isQc));
            $('#proc-sortNo').val(p.sortNo === null || p.sortNo === undefined ? 0 : p.sortNo);
            $('#proc-status').val(String(p.status === null || p.status === undefined ? 1 : p.status));
            $('#proc-remark').val(p.remark || '');
            AquaMES.showModal('proc-modal');
        });
    }

    function saveProcess() {
        var isEdit = !!state.editing;
        var code = $('#proc-processCode').val().trim();
        var name = $('#proc-processName').val().trim();
        var stdText = $('#proc-stdHours').val();
        var sortText = $('#proc-sortNo').val();
        if (!code) { AquaMES.toast('请输入工序编码', 'warning'); return; }
        if (!name) { AquaMES.toast('请输入工序名称', 'warning'); return; }
        var stdHours = stdText === '' ? 0 : Number(stdText);
        if (isNaN(stdHours) || stdHours < 0) { AquaMES.toast('标准工时不能为负数', 'warning'); return; }
        var sortNo = sortText === '' ? 0 : parseInt(sortText, 10);
        if (isNaN(sortNo) || sortNo < 0) { AquaMES.toast('显示顺序不能为负数', 'warning'); return; }
        var dto = {
            processId: isEdit ? state.editing.processId : null,
            processCode: code,
            processName: name,
            stdHours: stdHours,
            isQc: parseInt($('#proc-isQc').val(), 10),
            sortNo: sortNo,
            status: parseInt($('#proc-status').val(), 10),
            remark: $('#proc-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/process/process/edit' : '/api/process/process/add', dto, function () {
            AquaMES.hideModal('proc-modal');
            AquaMES.toast(isEdit ? '工序修改成功' : '工序新增成功', 'success');
            loadList();
        });
    }

    function deleteProcess(processId) {
        var p = state.rows[processId];
        if (!p) { return; }
        AquaMES.confirmAction('确定删除工序“' + p.processName + '（' + p.processCode + '）”吗？被工艺路线、工序工站、生产或质量记录引用时不能删除。', function () {
            AquaMES.postForm('/api/process/process/delete', { processId: processId }, function () {
                AquaMES.toast('工序已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        loadList(1);

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-process').on('click', openAdd);
        $('#btn-save-process').on('click', saveProcess);
        $('#proc-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'del') { deleteProcess(id); }
        });
    });
})(jQuery);