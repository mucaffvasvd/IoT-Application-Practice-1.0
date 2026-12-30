/* 模拟订单页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null, products: [] };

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

    function loadProducts(cb) {
        AquaMES.get('/api/base/material/options', { materialType: 1, status: 1 }, function (list) {
            state.products = list || [];
            if (cb) { cb(); }
        });
    }

    function fillProductSelect(selectedId) {
        var html = '<option value="">请选择成品</option>';
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        $.each(state.products, function (i, m) {
            html += '<option value="' + m.materialId + '"' + (String(m.materialId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(m.materialCode + ' - ' + m.materialName + (m.spec ? '（' + m.spec + '）' : '')) + '</option>';
        });
        $('#order-productId').html(html);
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            orderNo: $('#q-orderNo').val().trim(),
            productName: $('#q-productName').val().trim(),
            customerName: $('#q-customerName').val().trim(),
            orderStatus: $('#q-orderStatus').val(),
            source: $('#q-source').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/production/order/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无模拟订单数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.orderId] = r;
                    var ops = '';
                    var canEdit = r.orderStatus === 0 && !r.woCount;
                    if (canEdit && window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + r.orderId + '">修改</button>';
                    }
                    if (canEdit && window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm me-1" data-act="cancel" data-id="' + r.orderId + '">取消</button>';
                    }
                    if (canEdit && window.AQ_PERMS.addWo) {
                        ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="wo" data-id="' + r.orderId + '">生成工单</button>';
                    }
                    if (r.woId) {
                        ops += '<a class="btn btn-outline-secondary btn-sm me-1" href="/production/work-order/' + r.woId + '">查看工单</a>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.orderNo) + '</span></td>' +
                        '<td>' + (r.productCode ? '<span class="aq-code">' + AquaMES.escapeHtml(r.productCode) + '</span> ' : '') + AquaMES.escapeHtml(r.productName || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(String(r.qty === null || r.qty === undefined ? '-' : r.qty)) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(r.deliveryDate || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(r.customerName || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(AquaMES.dictLabel('order_source', r.source) || '-') + '</td>' +
                        '<td>' + dictBadge('order_status', r.orderStatus) + '</td>' +
                        '<td>' + (r.woNo ? '<a class="aq-code" href="/production/work-order/' + r.woId + '">' + AquaMES.escapeHtml(r.woNo) + '</a> ' + dictBadge('wo_status', r.woStatus) : '<span class="text-muted">-</span>') + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(r.remark || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#order-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#order-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#order-pager'), page, loadList);
        });
    }

    function todayPlus(days) {
        var d = new Date();
        d.setDate(d.getDate() + days);
        var m = ('0' + (d.getMonth() + 1)).slice(-2);
        var day = ('0' + d.getDate()).slice(-2);
        return d.getFullYear() + '-' + m + '-' + day;
    }

    function openAdd() {
        state.editing = null;
        loadProducts(function () {
            $('#order-form')[0].reset();
            $('#order-orderId').val('');
            $('#order-modal-title').text('新增模拟订单');
            fillProductSelect(null);
            $('#order-deliveryDate').val(todayPlus(7));
            AquaMES.showModal('order-modal');
        });
    }

    function openEdit(orderId) {
        AquaMES.get('/api/production/order/' + orderId, {}, function (r) {
            state.editing = r;
            loadProducts(function () {
                $('#order-modal-title').text('修改模拟订单 - ' + r.orderNo);
                $('#order-orderId').val(r.orderId);
                $('#order-orderNo').val(r.orderNo || '');
                fillProductSelect(r.productId);
                $('#order-qty').val(r.qty);
                $('#order-deliveryDate').val(r.deliveryDate || '');
                $('#order-customerName').val(r.customerName || '');
                $('#order-remark').val(r.remark || '');
                AquaMES.showModal('order-modal');
            });
        });
    }

    function saveOrder() {
        var isEdit = !!state.editing;
        var orderNo = $('#order-orderNo').val().trim();
        var productId = $('#order-productId').val();
        var qty = $('#order-qty').val();
        var deliveryDate = $('#order-deliveryDate').val();
        if (!orderNo) { AquaMES.toast('请输入订单号', 'warning'); return; }
        if (!productId) { AquaMES.toast('请选择成品', 'warning'); return; }
        if (!qty || Number(qty) <= 0) { AquaMES.toast('请输入大于 0 的订单数量', 'warning'); return; }
        if (!deliveryDate) { AquaMES.toast('请选择交货日期', 'warning'); return; }
        var dto = {
            orderId: isEdit ? state.editing.orderId : null,
            orderNo: orderNo,
            productId: Number(productId),
            qty: Number(qty),
            deliveryDate: deliveryDate,
            customerName: $('#order-customerName').val().trim(),
            remark: $('#order-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/production/order/edit' : '/api/production/order/add', dto, function () {
            AquaMES.hideModal('order-modal');
            AquaMES.toast(isEdit ? '订单修改成功' : '订单新增成功', 'success');
            loadList();
        });
    }

    function cancelOrder(orderId) {
        var r = state.rows[orderId];
        if (!r) { return; }
        AquaMES.confirmAction('确定取消订单“' + r.orderNo + '”吗？取消后状态变为已取消且不可恢复。', function () {
            AquaMES.postForm('/api/production/order/delete', { orderId: orderId }, function () {
                AquaMES.toast('订单已取消', 'success');
                loadList();
            });
        });
    }

    function doImport() {
        var input = document.getElementById('import-file');
        if (!input.files || input.files.length === 0) {
            AquaMES.toast('请选择 CSV 或 JSON 文件', 'warning');
            return;
        }
        var fd = new FormData();
        fd.append('file', input.files[0]);
        $.ajax({
            url: '/api/production/order/import',
            type: 'POST',
            data: fd,
            processData: false,
            contentType: false,
            dataType: 'json'
        }).done(function (res) {
            if (res && res.code === 200) {
                var data = res.data || {};
                $('#import-result-box').removeClass('d-none');
                var summary = '文件共 ' + (data.total || 0) + ' 条，成功导入 ' + (data.successCount || 0) + ' 条，失败 ' + (data.failCount || 0) + ' 条。';
                $('#import-result-summary').text(summary);
                var errors = data.errors || [];
                if (errors.length > 0) {
                    $('#import-result-errors').removeClass('d-none').text(errors.join('\n'));
                } else {
                    $('#import-result-errors').addClass('d-none').text('');
                }
                AquaMES.toast(summary, (data.failCount || 0) > 0 ? 'warning' : 'success');
                if ((data.successCount || 0) > 0) { loadList(1); }
            } else {
                AquaMES.toast((res && res.message) || '导入失败', 'danger');
            }
        }).fail(function (xhr) {
            var res = xhr.responseJSON;
            AquaMES.toast((res && res.message) || ('导入失败（HTTP ' + xhr.status + '）'), 'danger');
        });
    }

    $(function () {
        AquaMES.loadDict('order_status', function () {
            AquaMES.fillDictSelect($('#q-orderStatus'), 'order_status', '', '全部');
        });
        AquaMES.loadDict('order_source', function () {
            AquaMES.fillDictSelect($('#q-source'), 'order_source', '', '全部');
        });
        AquaMES.loadDict('wo_status');
        loadList(1);

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-order').on('click', openAdd);
        $('#btn-save-order').on('click', saveOrder);
        $('#btn-import-order').on('click', function () {
            $('#import-file').val('');
            $('#import-result-box').addClass('d-none');
            $('#import-result-errors').addClass('d-none').text('');
            AquaMES.showModal('import-modal');
        });
        $('#btn-do-import').on('click', doImport);
        $('#order-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') {
                openEdit(id);
            } else if (act === 'cancel') {
                cancelOrder(id);
            } else if (act === 'wo') {
                window.location.href = '/production/work-order?orderId=' + id;
            }
        });
    });
})(jQuery);
