/* 生产工单列表页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1, pageSize: 10, rows: {}, editing: null,
        orders: [], boms: [], routes: []
    };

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
        AquaMES.get('/api/production/order/options', {}, function (orders) {
            state.orders = orders || [];
            AquaMES.get('/api/base/bom/options', {}, function (boms) {
                state.boms = boms || [];
                AquaMES.get('/api/process/route/options', {}, function (routes) {
                    state.routes = routes || [];
                    if (cb) { cb(); }
                });
            });
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            woNo: $('#q-woNo').val().trim(),
            orderNo: $('#q-orderNo').val().trim(),
            productName: $('#q-productName').val().trim(),
            woStatus: $('#q-woStatus').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/production/workOrder/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无生产工单数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.woId] = r;
                    var ops = '<a class="btn btn-outline-secondary btn-sm me-1" href="/production/work-order/' + r.woId + '">详情</a>';
                    if (r.woStatus === 0) {
                        if (window.AQ_PERMS.edit) {
                            ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + r.woId + '">修改</button>';
                        }
                        if (window.AQ_PERMS.del) {
                            ops += '<button class="btn btn-outline-danger btn-sm me-1" data-act="del" data-id="' + r.woId + '">删除</button>';
                        }
                        if (window.AQ_PERMS.publish) {
                            ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="publish" data-id="' + r.woId + '">发布</button>';
                        }
                    } else if (r.woStatus === 2 && window.AQ_PERMS.changeStatus) {
                        ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="finish" data-id="' + r.woId + '">完工确认</button>';
                    } else if (r.woStatus === 3 && window.AQ_PERMS.changeStatus) {
                        ops += '<button class="btn btn-outline-dark btn-sm me-1" data-act="close" data-id="' + r.woId + '">关闭归档</button>';
                    }
                    var rate = r.progressRate === null || r.progressRate === undefined ? 0 : Number(r.progressRate);
                    var barCls = rate >= 100 ? 'bg-success' : (rate > 0 ? 'bg-primary' : 'bg-secondary');
                    var progressHtml = '<div class="d-flex align-items-center gap-2">' +
                        '<div class="progress flex-grow-1" style="height:6px;min-width:60px;"><div class="progress-bar ' + barCls + '" style="width:' + Math.min(100, Math.max(0, rate)) + '%"></div></div>' +
                        '<span class="small text-muted text-nowrap">' + rate.toFixed(1) + '%</span></div>' +
                        '<div class="small text-muted">工序 ' + (r.processDone || 0) + '/' + (r.processCount || 0) + '</div>';
                    html += '<tr>' +
                        '<td><a class="aq-code" href="/production/work-order/' + r.woId + '">' + AquaMES.escapeHtml(r.woNo) + '</a></td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.orderNo || '-') + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(r.productName || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(r.bomCode || '-') + (r.bomVersion ? ' ' + AquaMES.escapeHtml(r.bomVersion) : '') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(r.routeCode || '-') + (r.routeVersion ? ' ' + AquaMES.escapeHtml(r.routeVersion) : '') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(String(r.planQty === null || r.planQty === undefined ? '-' : r.planQty)) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(String(r.finishedQty || 0)) + ' / ' + AquaMES.escapeHtml(String(r.qualifiedQty || 0)) + '</td>' +
                        '<td style="min-width:150px;">' + progressHtml + '</td>' +
                        '<td>' + dictBadge('wo_status', r.woStatus) + '</td>' +
                        '<td class="text-end aq-actions">' + ops + '</td>' +
                        '</tr>';
                });
            }
            $('#wo-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#wo-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#wo-pager'), page, loadList);
        });
    }

    function nowLocalInput() {
        var d = new Date();
        var pad = function (n) { return ('0' + n).slice(-2); };
        return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()) + 'T' + pad(d.getHours()) + ':' + pad(d.getMinutes());
    }

    function fillOrderSelect(selectedId, disabled) {
        var html = '<option value="">请选择待下工单订单</option>';
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        $.each(state.orders, function (i, o) {
            if (o.woCount > 0 && String(o.orderId) !== target) { return; }
            html += '<option value="' + o.orderId + '"' + (String(o.orderId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(o.orderNo + ' - ' + (o.productName || '') + ' × ' + o.qty) + '</option>';
        });
        var $sel = $('#wo-orderId');
        $sel.html(html).prop('disabled', !!disabled);
    }

    function fillBomSelect(productId, selectedId, enabledOnly) {
        var html = '<option value="">请选择 BOM</option>';
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        var count = 0;
        $.each(state.boms, function (i, b) {
            if (String(b.productId) !== String(productId)) { return; }
            if (enabledOnly && b.status !== 1 && String(b.bomId) !== target) { return; }
            count++;
            html += '<option value="' + b.bomId + '"' + (String(b.bomId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(b.bomCode + ' - ' + b.bomName + ' ' + b.version + (b.status === 1 ? '' : ' [未启用]')) + '</option>';
        });
        if (count === 0 && !selectedId) {
            html += '<option value="" disabled>该产品暂无可用 BOM</option>';
        }
        $('#wo-bomId').html(html);
    }

    function fillRouteSelect(productId, selectedId, enabledOnly) {
        var html = '<option value="">请选择工艺路线</option>';
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        var count = 0;
        $.each(state.routes, function (i, r) {
            if (String(r.productId) !== String(productId)) { return; }
            if (enabledOnly && r.status !== 1 && String(r.routeId) !== target) { return; }
            count++;
            html += '<option value="' + r.routeId + '"' + (String(r.routeId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(r.routeCode + ' - ' + r.routeName + ' ' + r.version + (r.status === 1 ? '' : ' [未启用]')) + '</option>';
        });
        if (count === 0 && !selectedId) {
            html += '<option value="" disabled>该产品暂无可用路线</option>';
        }
        $('#wo-routeId').html(html);
    }

    function findOrder(orderId) {
        for (var i = 0; i < state.orders.length; i++) {
            if (String(state.orders[i].orderId) === String(orderId)) { return state.orders[i]; }
        }
        return null;
    }

    function applyOrder(orderId, selectedBomId, selectedRouteId, enabledOnly) {
        var order = findOrder(orderId);
        if (!order) {
            $('#wo-product-info').text('');
            fillBomSelect('', null, enabledOnly);
            fillRouteSelect('', null, enabledOnly);
            return;
        }
        $('#wo-product-info').html('产品：<span class="fw-semibold">' + AquaMES.escapeHtml(order.productCode + ' ' + order.productName) + '</span>，订单数量 ' + AquaMES.escapeHtml(String(order.qty)));
        fillBomSelect(order.productId, selectedBomId, enabledOnly);
        fillRouteSelect(order.productId, selectedRouteId, enabledOnly);
        if (!selectedBomId && $('#wo-bomId option').length === 2) {
            $('#wo-bomId').prop('selectedIndex', 1);
        }
        if (!selectedRouteId && $('#wo-routeId option').length === 2) {
            $('#wo-routeId').prop('selectedIndex', 1);
        }
        if (!selectedBomId) {
            $('#wo-planQty').val(order.qty).attr('max', order.qty);
            if (!$('#wo-planStartTime').val()) { $('#wo-planStartTime').val(nowLocalInput()); }
            if (!$('#wo-planEndTime').val()) {
                $('#wo-planEndTime').val((order.deliveryDate || '') + 'T18:00');
            }
        }
    }

    function openAdd(preselectOrderId) {
        state.editing = null;
        $('#wo-form')[0].reset();
        $('#wo-woId').val('');
        $('#wo-modal-title').text('新增工单草稿');
        $('#wo-planStartTime').val(nowLocalInput());
        fillOrderSelect(preselectOrderId, false);
        applyOrder(preselectOrderId, null, null, true);
        if (!preselectOrderId) {
            $('#wo-product-info').text('');
            fillBomSelect('', null, true);
            fillRouteSelect('', null, true);
        }
        AquaMES.showModal('wo-modal');
    }

    function openEdit(woId) {
        AquaMES.get('/api/production/work-order/' + woId, {}, function (detail) {
            var wo = detail.workOrder;
            state.editing = wo;
            $('#wo-form')[0].reset();
            $('#wo-modal-title').text('修改工单草稿 - ' + wo.woNo);
            $('#wo-woId').val(wo.woId);
            fillOrderSelect(wo.orderId, true);
            applyOrder(wo.orderId, wo.bomId, wo.routeId, false);
            $('#wo-planQty').val(wo.planQty);
            $('#wo-planStartTime').val((wo.planStartTime || '').replace(' ', 'T').substring(0, 16));
            $('#wo-planEndTime').val((wo.planEndTime || '').replace(' ', 'T').substring(0, 16));
            $('#wo-remark').val(wo.remark || '');
            AquaMES.showModal('wo-modal');
        });
    }

    function saveWo() {
        var isEdit = !!state.editing;
        var orderId = $('#wo-orderId').val();
        var bomId = $('#wo-bomId').val();
        var routeId = $('#wo-routeId').val();
        var planQty = $('#wo-planQty').val();
        var planStartTime = $('#wo-planStartTime').val();
        var planEndTime = $('#wo-planEndTime').val();
        if (!orderId) { AquaMES.toast('请选择来源订单', 'warning'); return; }
        if (!bomId) { AquaMES.toast('请选择 BOM', 'warning'); return; }
        if (!routeId) { AquaMES.toast('请选择工艺路线', 'warning'); return; }
        if (!planQty || Number(planQty) <= 0) { AquaMES.toast('请输入大于 0 的计划数量', 'warning'); return; }
        if (!planStartTime || !planEndTime) { AquaMES.toast('请填写计划开工与完工时间', 'warning'); return; }
        if (planEndTime <= planStartTime) { AquaMES.toast('计划完工时间必须晚于计划开工时间', 'warning'); return; }
        var dto = {
            woId: isEdit ? state.editing.woId : null,
            orderId: Number(orderId),
            bomId: Number(bomId),
            routeId: Number(routeId),
            planQty: Number(planQty),
            planStartTime: planStartTime,
            planEndTime: planEndTime,
            remark: $('#wo-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/production/workOrder/edit' : '/api/production/workOrder/add', dto, function () {
            AquaMES.hideModal('wo-modal');
            AquaMES.toast(isEdit ? '工单草稿修改成功' : '工单草稿创建成功，已展开物料需求与工序', 'success');
            loadList();
        });
    }

    function publish(woId) {
        var r = state.rows[woId];
        if (!r) { return; }
        AquaMES.confirmAction('确定发布工单“' + r.woNo + '”吗？发布时将按 BOM 校验库存并按 FIFO 扣减原料、写库存流水，任一步失败整体回滚。', function () {
            AquaMES.postForm('/api/production/workOrder/publish', { woId: woId }, function () {
                AquaMES.toast('工单已发布并完成 FIFO 备料出库', 'success');
                loadList();
            });
        });
    }

    function changeStatus(woId, target) {
        var r = state.rows[woId];
        if (!r) { return; }
        var label = target === 3 ? '完工确认' : '关闭归档';
        var tip = target === 3
            ? '确定对工单“' + r.woNo + '”执行完工确认吗？需全部工序已完成且完工数量不小于计划数量。'
            : '确定归档工单“' + r.woNo + '”吗？归档后工单只读，且要求无未处理残次品与未关闭异常工序。';
        AquaMES.confirmAction(tip, function () {
            AquaMES.postForm('/api/production/workOrder/changeStatus', { woId: woId, target: target }, function () {
                AquaMES.toast(label + '成功', 'success');
                loadList();
            });
        });
    }

    function deleteWo(woId) {
        var r = state.rows[woId];
        if (!r) { return; }
        AquaMES.confirmAction('确定删除工单草稿“' + r.woNo + '”吗？其物料需求与工序将一并删除且不可恢复。', function () {
            AquaMES.postForm('/api/production/workOrder/delete', { woId: woId }, function () {
                AquaMES.toast('工单草稿已删除', 'success');
                loadList();
            });
        });
    }

    function queryParam(name) {
        var m = new RegExp('[?&]' + name + '=([^&]*)').exec(window.location.search);
        return m ? decodeURIComponent(m[1]) : '';
    }

    $(function () {
        AquaMES.loadDict('wo_status', function () {
            AquaMES.fillDictSelect($('#q-woStatus'), 'wo_status', '', '全部');
        });
        loadOptions(function () {
            loadList(1);
            var orderId = queryParam('orderId');
            if (orderId && window.AQ_PERMS.add) {
                var order = findOrder(orderId);
                if (order && !order.woCount) {
                    openAdd(orderId);
                }
            }
        });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-wo').on('click', function () { openAdd(null); });
        $('#btn-save-wo').on('click', saveWo);
        $('#wo-orderId').on('change', function () {
            var orderId = $(this).val();
            $('#wo-planQty').val('').removeAttr('max');
            $('#wo-planEndTime').val('');
            applyOrder(orderId, null, null, true);
        });
        $('#wo-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'del') { deleteWo(id); }
            else if (act === 'publish') { publish(id); }
            else if (act === 'finish') { changeStatus(id, 3); }
            else if (act === 'close') { changeStatus(id, 4); }
        });
    });
})(jQuery);
