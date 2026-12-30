/* 工单详情页面脚本 */
(function ($) {
    'use strict';

    var detailData = null;
    var dictsReady = false;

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

    function renderBasic(wo) {
        var items = [
            ['工单号', wo.woNo],
            ['来源订单', wo.orderNo],
            ['产品', (wo.productCode || '') + ' ' + (wo.productName || '')],
            ['规格 / 单位', (wo.productSpec || '-') + ' / ' + (wo.productUnit || '-')],
            ['BOM', (wo.bomCode || '-') + ' ' + (wo.bomVersion || '') + ' ' + (wo.bomName || '')],
            ['工艺路线', (wo.routeCode || '-') + ' ' + (wo.routeVersion || '') + ' ' + (wo.routeName || '')],
            ['计划数量', wo.planQty],
            ['完工数量', wo.finishedQty === null || wo.finishedQty === undefined ? 0 : wo.finishedQty],
            ['合格数量', wo.qualifiedQty === null || wo.qualifiedQty === undefined ? 0 : wo.qualifiedQty],
            ['计划开工', AquaMES.formatDateTime(wo.planStartTime)],
            ['计划完工', AquaMES.formatDateTime(wo.planEndTime)],
            ['发布人 / 发布时间', (wo.publishedByName || '-') + ' / ' + AquaMES.formatDateTime(wo.publishedTime)],
            ['备注', wo.remark || '-']
        ];
        var html = '';
        $.each(items, function (i, it) {
            html += '<div class="col-md-4 col-lg-3"><div class="text-muted">' + esc(it[0]) + '</div><div class="fw-semibold text-break">' + esc(it[1]) + '</div></div>';
        });
        $('#detail-basic').html(html);
    }

    function renderMaterials(list) {
        var html = '';
        if (!list || list.length === 0) {
            html = '<tr><td colspan="8" class="aq-empty">暂无物料需求</td></tr>';
        } else {
            $.each(list, function (i, m) {
                html += '<tr>' +
                    '<td><span class="aq-code">' + esc(m.materialCode) + '</span></td>' +
                    '<td>' + esc(m.materialName) + '</td>' +
                    '<td>' + esc(m.materialSpec) + '</td>' +
                    '<td>' + esc(m.requiredQty) + '</td>' +
                    '<td>' + esc(m.allocatedQty === null || m.allocatedQty === undefined ? 0 : m.allocatedQty) + '</td>' +
                    '<td>' + (Number(m.shortageQty || 0) > 0 ? '<span class="text-danger fw-semibold">' + esc(m.shortageQty) + '</span>' : esc(m.shortageQty || 0)) + '</td>' +
                    '<td>' + esc(m.materialUnit) + '</td>' +
                    '<td>' + dictBadge('wo_material_status', m.status) + '</td>' +
                    '</tr>';
            });
        }
        $('#mat-tbody').html(html);
    }

    function renderProcesses(list) {
        var html = '';
        if (!list || list.length === 0) {
            html = '<tr><td colspan="10" class="aq-empty">暂无工单工序</td></tr>';
        } else {
            $.each(list, function (i, p) {
                html += '<tr>' +
                    '<td>' + esc(p.seqNo) + '</td>' +
                    '<td><span class="aq-code">' + esc(p.processCode) + '</span></td>' +
                    '<td>' + esc(p.processName) + '</td>' +
                    '<td>' + esc(p.planQty) + '</td>' +
                    '<td>' + esc(p.finishQty === null || p.finishQty === undefined ? 0 : p.finishQty) + '</td>' +
                    '<td>' + esc(p.goodQty === null || p.goodQty === undefined ? 0 : p.goodQty) + '</td>' +
                    '<td>' + esc(p.defectQty === null || p.defectQty === undefined ? 0 : p.defectQty) + '</td>' +
                    '<td>' + dictBadge('wo_process_status', p.status) + '</td>' +
                    '<td>' + AquaMES.formatDateTime(p.startTime) + '</td>' +
                    '<td>' + AquaMES.formatDateTime(p.endTime) + '</td>' +
                    '</tr>';
            });
        }
        $('#proc-tbody').html(html);
    }

    function renderDefects(list) {
        var html = '';
        if (!list || list.length === 0) {
            html = '<tr><td colspan="8" class="aq-empty">暂无残次品记录</td></tr>';
        } else {
            $.each(list, function (i, d) {
                html += '<tr>' +
                    '<td><span class="aq-code">' + esc(d.defectNo) + '</span></td>' +
                    '<td>' + esc(d.processName) + '</td>' +
                    '<td>' + esc(d.empName) + '</td>' +
                    '<td>' + esc(d.defectQty) + '</td>' +
                    '<td>' + esc(d.defectType) + '</td>' +
                    '<td>' + esc(d.handleMethod) + '</td>' +
                    '<td>' + dictBadge('defect_handle_status', d.handleStatus) + '</td>' +
                    '<td>' + AquaMES.formatDateTime(d.reportTime) + '</td>' +
                    '</tr>';
            });
        }
        $('#defect-tbody').html(html);
    }

    function renderAbnormals(list) {
        var html = '';
        if (!list || list.length === 0) {
            html = '<tr><td colspan="5" class="aq-empty">暂无异常工序记录</td></tr>';
        } else {
            $.each(list, function (i, a) {
                html += '<tr>' +
                    '<td>' + esc(a.processName) + '</td>' +
                    '<td title="' + AquaMES.escapeHtml(a.abnormalDesc || '') + '">' + esc(a.abnormalType) + '</td>' +
                    '<td>' + AquaMES.formatDateTime(a.findTime) + '</td>' +
                    '<td>' + dictBadge('abnormal_status', a.handleStatus) + '</td>' +
                    '<td class="small text-muted">' + esc(a.handleResult) + '</td>' +
                    '</tr>';
            });
        }
        $('#abn-tbody').html(html);
    }

    function renderAll() {
        if (!detailData || !dictsReady) { return; }
        var d = detailData;
        var wo = d.workOrder || {};
        $('#detail-wo-no').text(wo.woNo || '');
        $('#detail-status-badge').html(dictBadge('wo_status', wo.woStatus));
        var rate = wo.progressRate === null || wo.progressRate === undefined ? 0 : Number(wo.progressRate);
        rate = Math.min(100, Math.max(0, rate));
        $('#detail-progress-bar').css('width', rate + '%');
        $('#detail-progress-text').text(rate.toFixed(1) + '%（工序 ' + (wo.processDone || 0) + '/' + (wo.processCount || 0) + '）');
        $('#detail-progress-bar').toggleClass('bg-success', rate >= 100).toggleClass('bg-primary', rate < 100);
        renderBasic(wo);
        renderMaterials(d.materials);
        renderProcesses(d.processes);
        renderDefects(d.defects);
        renderAbnormals(d.abnormals);

        $('#btn-detail-publish, #btn-detail-finish, #btn-detail-close, #btn-detail-del').addClass('d-none');
        if (wo.woStatus === 0) {
            if (window.AQ_PERMS.publish) { $('#btn-detail-publish').removeClass('d-none'); }
            if (window.AQ_PERMS.del) { $('#btn-detail-del').removeClass('d-none'); }
        } else if (wo.woStatus === 2 && window.AQ_PERMS.changeStatus) {
            $('#btn-detail-finish').removeClass('d-none');
        } else if (wo.woStatus === 3 && window.AQ_PERMS.changeStatus) {
            $('#btn-detail-close').removeClass('d-none');
        }
    }

    function loadDetail() {
        AquaMES.get('/api/production/workOrder/' + window.AQ_WO_ID, {}, function (data) {
            detailData = data;
            dictsReady = true;
            renderAll();
        });
    }

    function loadDicts(cb) {
        var types = ['wo_status', 'wo_material_status', 'wo_process_status', 'defect_handle_status', 'abnormal_status'];
        var remain = types.length;
        $.each(types, function (i, t) {
            AquaMES.loadDict(t, function () {
                remain--;
                if (remain === 0 && cb) { cb(); }
            });
        });
    }

    $(function () {
        loadDicts(function () { loadDetail(); });
        $('#btn-detail-publish').on('click', function () {
            AquaMES.confirmAction('确定发布该工单吗？发布时将按 BOM 校验库存并按 FIFO 扣减原料、写库存流水，任一步失败整体回滚。', function () {
                AquaMES.postForm('/api/production/workOrder/publish', { woId: window.AQ_WO_ID }, function () {
                    AquaMES.toast('工单已发布并完成 FIFO 备料出库', 'success');
                    loadDetail();
                });
            });
        });
        $('#btn-detail-del').on('click', function () {
            AquaMES.confirmAction('确定删除该工单草稿吗？其物料需求与工序将一并删除且不可恢复。', function () {
                AquaMES.postForm('/api/production/workOrder/delete', { woId: window.AQ_WO_ID }, function () {
                    AquaMES.toast('工单草稿已删除', 'success');
                    window.location.href = '/production/work-order';
                });
            });
        });
        $('#btn-detail-finish').on('click', function () {
            AquaMES.confirmAction('确定执行完工确认吗？需全部工序已完成且完工数量不小于计划数量。', function () {
                AquaMES.postForm('/api/production/workOrder/changeStatus', { woId: window.AQ_WO_ID, target: 3 }, function () {
                    AquaMES.toast('完工确认成功', 'success');
                    loadDetail();
                });
            });
        });
        $('#btn-detail-close').on('click', function () {
            AquaMES.confirmAction('确定关闭归档该工单吗？归档后工单只读，且要求无未处理残次品与未关闭异常工序。', function () {
                AquaMES.postForm('/api/production/workOrder/changeStatus', { woId: window.AQ_WO_ID, target: 4 }, function () {
                    AquaMES.toast('工单已关闭归档', 'success');
                    loadDetail();
                });
            });
        });
    });
})(jQuery);
