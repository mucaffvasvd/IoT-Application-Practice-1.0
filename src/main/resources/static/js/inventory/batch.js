/* 库存批次页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {} };

    function statusBadge(status) {
        var text = AquaMES.dictLabel('inv_batch_status', status) || ('状态' + status);
        var cls = 'secondary';
        if (status === 0) { cls = 'warning'; }
        else if (status === 1) { cls = 'success'; }
        else if (status === 2) { cls = 'info'; }
        else if (status === 3) { cls = 'danger'; }
        return '<span class="badge text-bg-' + cls + '">' + AquaMES.escapeHtml(text) + '</span>';
    }

    function num(v) {
        if (v === null || v === undefined) { return ''; }
        return Number(v);
    }

    function loadMaterials(cb) {
        AquaMES.get('/api/base/material/options', { status: 1 }, function (list) {
            var html = '<option value="">请选择物料</option>';
            $.each(list || [], function (i, m) {
                var label = m.materialCode + ' - ' + m.materialName + (m.spec ? '（' + m.spec + '）' : '') + ' / ' + m.unit;
                html += '<option value="' + m.materialId + '">' + AquaMES.escapeHtml(label) + '</option>';
            });
            $('#ba-materialId').html(html);
            if (cb) { cb(); }
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            keyword: $('#q-keyword').val().trim(),
            batchNo: $('#q-batchNo').val().trim(),
            warehouse: $('#q-warehouse').val().trim(),
            status: $('#q-status').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/inventory/batch/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="12" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无库存批次</td></tr>';
            } else {
                $.each(page.list, function (i, b) {
                    state.rows[b.batchId] = b;
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm" data-act="adjust" data-id="' + b.batchId + '">库存调整</button>';
                    }
                    var matType = AquaMES.dictLabel('material_type', b.materialType);
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(b.batchNo) + '</span></td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(b.materialCode || '') + '</span> ' +
                        AquaMES.escapeHtml(b.materialName || '') +
                        (matType ? ' <span class="badge text-bg-light border">' + AquaMES.escapeHtml(matType) + '</span>' : '') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.materialSpec || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.warehouse || '-') + '</td>' +
                        '<td>' + num(b.qtyIn) + '</td>' +
                        '<td class="fw-semibold">' + num(b.qtyAvailable) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.materialUnit || '-') + '</td>' +
                        '<td class="text-muted">' + AquaMES.formatDateTime(b.inTime) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.expiryDate || '-') + '</td>' +
                        '<td>' + statusBadge(b.status) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.supplier || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#batch-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#batch-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#batch-pager'), page, loadList);
        });
    }

    function openAdd() {
        $('#batch-add-form')[0].reset();
        $('#ba-warehouse').val('原料库');
        AquaMES.fillDictSelect($('#ba-status'), 'inv_batch_status', '1', null);
        loadMaterials();
        AquaMES.showModal('batch-add-modal');
    }

    function saveBatch() {
        var materialId = $('#ba-materialId').val();
        var warehouse = $('#ba-warehouse').val().trim();
        var qtyText = $('#ba-qtyIn').val();
        if (!materialId) { AquaMES.toast('请选择物料', 'warning'); return; }
        if (!warehouse) { AquaMES.toast('请输入仓库', 'warning'); return; }
        var qty = Number(qtyText);
        if (!qtyText || isNaN(qty) || qty <= 0) { AquaMES.toast('入库数量必须大于 0', 'warning'); return; }
        var inTime = $('#ba-inTime').val();
        var expiryDate = $('#ba-expiryDate').val();
        var dto = {
            batchNo: $('#ba-batchNo').val().trim(),
            materialId: Number(materialId),
            warehouse: warehouse,
            qtyIn: qty,
            inTime: inTime || null,
            expiryDate: expiryDate || null,
            status: parseInt($('#ba-status').val(), 10),
            supplier: $('#ba-supplier').val().trim(),
            remark: $('#ba-remark').val().trim()
        };
        AquaMES.postJson('/api/inventory/batch/add', dto, function () {
            AquaMES.hideModal('batch-add-modal');
            AquaMES.toast('入库登记成功，已生成采购入库流水', 'success');
            loadList(1);
        });
    }

    function openAdjust(batchId) {
        var b = state.rows[batchId];
        if (!b) { return; }
        $('#adj-batchId').val(b.batchId);
        $('#adj-info').html(
            '批次号：<span class="aq-code">' + AquaMES.escapeHtml(b.batchNo) + '</span>　' +
            '物料：' + AquaMES.escapeHtml((b.materialCode || '') + ' ' + (b.materialName || '')) + '<br>' +
            '入库数量：<strong>' + num(b.qtyIn) + '</strong> ' + AquaMES.escapeHtml(b.materialUnit || '') +
            '　当前可用：<strong>' + num(b.qtyAvailable) + '</strong> ' + AquaMES.escapeHtml(b.materialUnit || '')
        );
        $('#adj-qtyAvailable').val(num(b.qtyAvailable));
        AquaMES.fillDictSelect($('#adj-status'), 'inv_batch_status', String(b.status), null);
        $('#adj-remark').val('');
        AquaMES.showModal('batch-adjust-modal');
    }

    function saveAdjust() {
        var batchId = Number($('#adj-batchId').val());
        var qtyText = $('#adj-qtyAvailable').val();
        var qty = Number(qtyText);
        if (qtyText === '' || isNaN(qty) || qty < 0) {
            AquaMES.toast('请输入不小于 0 的可用数量', 'warning');
            return;
        }
        AquaMES.postJson('/api/inventory/batch/adjust', {
            batchId: batchId,
            qtyAvailable: qty,
            status: parseInt($('#adj-status').val(), 10),
            remark: $('#adj-remark').val().trim()
        }, function () {
            AquaMES.hideModal('batch-adjust-modal');
            AquaMES.toast('库存调整成功', 'success');
            loadList();
        });
    }

    $(function () {
        AquaMES.loadDict('inv_batch_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'inv_batch_status', '', '全部');
            loadList(1);
        });
        AquaMES.loadDict('material_type', function () { /* 表格徽标显示 */ });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-batch').on('click', openAdd);
        $('#btn-save-batch').on('click', saveBatch);
        $('#btn-save-adjust').on('click', saveAdjust);
        $('#batch-tbody').on('click', 'button[data-act="adjust"]', function () {
            openAdjust(Number($(this).data('id')));
        });
    });
})(jQuery);
