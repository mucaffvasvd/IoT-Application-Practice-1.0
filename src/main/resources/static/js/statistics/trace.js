/* 质量追溯（9500）页面脚本：按工单追溯 / 按批次追溯 */
(function ($) {
    'use strict';

    var dicts = ['wo_status', 'wo_process_status', 'inv_batch_status', 'inv_biz_type', 'report_source',
        'defect_handle_status', 'abnormal_status', 'violation_status'];

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function code(v) {
        return '<span class="aq-code">' + esc(v) + '</span>';
    }

    function dt(v) {
        return v ? '<span class="small">' + AquaMES.escapeHtml(AquaMES.formatDateTime(v)) + '</span>' : '-';
    }

    function dictBadge(dictType, value) {
        if (value === null || value === undefined || value === '') { return '<span class="text-muted">-</span>'; }
        var label = AquaMES.dictLabel(dictType, value) || String(value);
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

    function infoItem(label, valueHtml, colCls) {
        return '<div class="' + (colCls || 'col-6 col-md-4 col-lg-3') + '"><dt>' + AquaMES.escapeHtml(label) + '</dt><dd>' + valueHtml + '</dd></div>';
    }

    function section(title, icon, headers, rows, renderRow, emptyCols) {
        var body = '';
        if (!rows || rows.length === 0) {
            body = '<tr><td colspan="' + (emptyCols || headers.length) + '" class="aq-empty py-3">无记录</td></tr>';
        } else {
            $.each(rows, function (i, r) { body += '<tr>' + renderRow(r, i) + '</tr>'; });
        }
        return '<div class="aq-card mb-3">' +
            '<div class="aq-card-body pb-0"><h6 class="aq-trace-section-title"><i class="bi ' + icon + ' me-1 text-primary"></i>' + AquaMES.escapeHtml(title) +
            ' <span class="badge rounded-pill text-bg-light border ms-1">' + (rows ? rows.length : 0) + '</span></h6></div>' +
            '<div class="table-responsive"><table class="table table-sm table-hover aq-table mb-0 align-middle">' +
            '<thead><tr>' + $.map(headers, function (h) { return '<th>' + AquaMES.escapeHtml(h) + '</th>'; }).join('') + '</tr></thead>' +
            '<tbody>' + body + '</tbody></table></div></div>';
    }

    function showLoading() {
        $('#trace-placeholder').addClass('d-none');
        $('#wo-trace-result').addClass('d-none');
        $('#batch-trace-result').addClass('d-none');
        $('#trace-loading').removeClass('d-none');
    }

    function hideLoading() {
        $('#trace-loading').addClass('d-none');
    }

    /* ---------------- 工单追溯 ---------------- */

    function renderWorkOrder(v) {
        if (!v) { return; }
        var html = '';
        html += '<div class="aq-card mb-3"><div class="aq-card-body">' +
            '<div class="d-flex flex-wrap align-items-center gap-2 mb-3">' +
            '<h5 class="mb-0"><i class="bi bi-file-earmark-text me-1 text-primary"></i>工单 ' + esc(v.woNo) + '</h5>' +
            dictBadge('wo_status', v.woStatus) +
            '<span class="small text-muted ms-auto">计划 ' + esc(v.planQty) + ' / 完工 ' + esc(v.finishedQty) + ' / 合格 ' + esc(v.qualifiedQty) + '</span>' +
            '</div>' +
            '<dl class="row aq-trace-info mb-0">' +
            infoItem('订单号', code(v.orderNo)) +
            infoItem('客户', esc(v.customerName)) +
            infoItem('产品', code(v.productCode) + ' ' + esc(v.productName)) +
            infoItem('BOM', v.bomCode ? code(v.bomCode) + ' ' + esc(v.bomName) : '-') +
            infoItem('工艺路线', v.routeCode ? code(v.routeCode) + ' ' + esc(v.routeName) : '-') +
            infoItem('计划数量', esc(v.planQty)) +
            infoItem('完工数量', esc(v.finishedQty)) +
            infoItem('合格数量', esc(v.qualifiedQty)) +
            infoItem('计划开始时间', dt(v.planStartTime)) +
            infoItem('计划结束时间', dt(v.planEndTime)) +
            infoItem('发布时间', dt(v.publishedTime)) +
            infoItem('备注', esc(v.remark)) +
            '</dl></div></div>';

        html += section('BOM 物料需求', 'bi-diagram-2', ['物料编码', '物料名称', '单位', '需求数量', '已分配数量', '分配状态'], v.materials, function (r) {
            var st = r.status === 1 ? '<span class="badge text-bg-success">已分配</span>' : '<span class="badge text-bg-secondary">待分配</span>';
            return '<td>' + code(r.materialCode) + '</td><td>' + esc(r.materialName) + '</td><td>' + esc(r.unit) + '</td>' +
                '<td class="text-end">' + esc(r.requiredQty) + '</td><td class="text-end">' + esc(r.allocatedQty) + '</td><td>' + st + '</td>';
        }, 6);

        html += section('批次出库流水', 'bi-box-arrow-up', ['流水号', '批次号', '物料编码', '物料名称', '单位', '变动数量', '结存数量', '时间', '备注'], v.transactions, function (r) {
            var qty = Number(r.qtyChange);
            var qtyCls = qty < 0 ? 'text-danger' : 'text-success';
            return '<td>' + code(r.transNo) + '</td><td>' + code(r.batchNo) + '</td><td>' + code(r.materialCode) + '</td><td>' + esc(r.materialName) + '</td>' +
                '<td>' + esc(r.unit) + '</td><td class="text-end ' + qtyCls + '">' + esc(r.qtyChange) + '</td><td class="text-end">' + esc(r.qtyBalance) + '</td>' +
                '<td>' + dt(r.transTime) + '</td><td class="small text-muted">' + esc(r.remark) + '</td>';
        }, 9);

        html += section('工艺工序进度', 'bi-gear', ['序号', '工序编码', '工序名称', '计划数量', '完工数量', '合格数量', '残次数量', '状态', '开始时间', '结束时间'], v.processes, function (r) {
            return '<td>' + esc(r.seqNo) + '</td><td>' + code(r.processCode) + '</td><td>' + esc(r.processName) + '</td>' +
                '<td class="text-end">' + esc(r.planQty) + '</td><td class="text-end">' + esc(r.finishQty) + '</td>' +
                '<td class="text-end">' + esc(r.goodQty) + '</td><td class="text-end text-danger">' + esc(r.defectQty) + '</td>' +
                '<td>' + dictBadge('wo_process_status', r.status) + '</td><td>' + dt(r.startTime) + '</td><td>' + dt(r.endTime) + '</td>';
        }, 10);

        html += section('报工记录', 'bi-clipboard-check', ['报工ID', '工序', '工号', '姓名', '工位', '总片数', '成品片数', '残次片数', '工时', '来源', '报工时间', '备注'], v.reports, function (r) {
            var station = r.stationCode || r.stationName ? esc(r.stationCode) + ' ' + esc(r.stationName) : '-';
            return '<td>' + esc(r.reportId) + '</td><td>' + esc(r.processName) + '</td><td>' + code(r.empNo) + '</td><td>' + esc(r.empName) + '</td>' +
                '<td class="small">' + station + '</td><td class="text-end">' + esc(r.totalPieces) + '</td><td class="text-end text-success">' + esc(r.goodPieces) + '</td>' +
                '<td class="text-end text-danger">' + esc(r.defectPieces) + '</td><td class="text-end">' + esc(r.workHours) + '</td>' +
                '<td>' + dictBadge('report_source', r.source) + '</td><td>' + dt(r.reportTime) + '</td><td class="small text-muted">' + esc(r.remark) + '</td>';
        }, 12);

        html += section('残次品记录', 'bi-exclamation-diamond', ['残次单号', '缺陷类型', '工序', '责任员工', '残次数量', '处理方式', '处理状态', '上报时间', '备注'], v.defects, function (r) {
            return '<td>' + code(r.defectNo) + '</td><td><span class="badge text-bg-danger">' + esc(r.defectType) + '</span></td><td>' + esc(r.processName) + '</td>' +
                '<td>' + code(r.empNo) + ' ' + esc(r.empName) + '</td><td class="text-end fw-semibold text-danger">' + esc(r.defectQty) + '</td>' +
                '<td>' + esc(r.handleMethod) + '</td><td>' + dictBadge('defect_handle_status', r.handleStatus) + '</td>' +
                '<td>' + dt(r.reportTime) + '</td><td class="small text-muted">' + esc(r.remark) + '</td>';
        }, 9);

        html += section('异常工序记录', 'bi-bug', ['异常ID', '异常类型', '工序', '异常描述', '发现人', '发现时间', '处理人', '处理状态', '处理结果', '关闭时间'], v.abnormals, function (r) {
            return '<td>' + esc(r.abnormalId) + '</td><td>' + esc(r.abnormalType) + '</td><td>' + esc(r.processName) + '</td>' +
                '<td class="small">' + esc(r.abnormalDesc) + '</td><td>' + esc(r.finderName) + '</td><td>' + dt(r.findTime) + '</td>' +
                '<td>' + esc(r.handlerName) + '</td><td>' + dictBadge('abnormal_status', r.handleStatus) + '</td>' +
                '<td class="small">' + esc(r.handleResult) + '</td><td>' + dt(r.closeTime) + '</td>';
        }, 10);

        html += section('违规记录', 'bi-person-exclamation', ['违规ID', '违规类型', '违规描述', '工站', '员工', '记录人', '处理结果', '状态', '违规时间'], v.violations, function (r) {
            return '<td>' + esc(r.violationId) + '</td><td>' + esc(r.violationType) + '</td><td class="small">' + esc(r.violationDesc) + '</td>' +
                '<td>' + esc(r.stationName) + '</td><td>' + esc(r.empName) + '</td><td>' + esc(r.recorderName) + '</td>' +
                '<td class="small">' + esc(r.handleResult) + '</td><td>' + dictBadge('violation_status', r.status) + '</td><td>' + dt(r.violationTime) + '</td>';
        }, 9);

        $('#batch-trace-result').addClass('d-none');
        $('#wo-trace-result').html(html).removeClass('d-none');
    }

    function traceWorkOrder() {
        var woNo = $.trim($('#wo-no-input').val() || $('#wo-select').val() || '');
        if (!woNo) {
            AquaMES.toast('请输入或选择工单号', 'warning');
            return;
        }
        $('#wo-no-input').val(woNo);
        showLoading();
        var req = AquaMES.get('/api/statistics/trace', { woNo: woNo }, function (data) {
            hideLoading();
            renderWorkOrder(data);
        });
        req.done(function (res) {
            if (!res || res.code !== 200) {
                hideLoading();
                $('#trace-placeholder').removeClass('d-none');
            }
        }).fail(function () {
            hideLoading();
            $('#trace-placeholder').removeClass('d-none');
        });
    }

    /* ---------------- 批次追溯 ---------------- */

    function renderBatch(v) {
        if (!v) { return; }
        var html = '';
        html += '<div class="aq-card mb-3"><div class="aq-card-body">' +
            '<div class="d-flex flex-wrap align-items-center gap-2 mb-3">' +
            '<h5 class="mb-0"><i class="bi bi-boxes me-1 text-primary"></i>批次 ' + esc(v.batchNo) + '</h5>' +
            dictBadge('inv_batch_status', v.status) +
            '<span class="small text-muted ms-auto">' + esc(v.materialName) + ' · 可用 ' + esc(v.qtyAvailable) + ' ' + esc(v.unit) + '</span>' +
            '</div>' +
            '<dl class="row aq-trace-info mb-0">' +
            infoItem('物料编码', code(v.materialCode)) +
            infoItem('物料名称', esc(v.materialName)) +
            infoItem('单位', esc(v.unit)) +
            infoItem('仓库', esc(v.warehouse)) +
            infoItem('入库数量', esc(v.qtyIn)) +
            infoItem('可用数量', esc(v.qtyAvailable)) +
            infoItem('入库时间', dt(v.inTime)) +
            infoItem('到期日期', esc(v.expiryDate)) +
            infoItem('供应商', esc(v.supplier), 'col-6 col-md-4 col-lg-6') +
            infoItem('备注', esc(v.remark), 'col-6 col-md-4 col-lg-6') +
            '</dl></div></div>';

        html += section('关联工单（该批次领用出库）', 'bi-list-task', ['工单号', '订单号', '产品', '领用数量', '出库时间', '工单状态', '操作'], v.relatedWorkOrders, function (r) {
            return '<td>' + code(r.woNo) + '</td><td class="small">' + esc(r.orderNo) + '</td><td>' + esc(r.productName) + '</td>' +
                '<td class="text-end fw-semibold">' + esc(r.qtyUsed) + '</td><td>' + dt(r.transTime) + '</td>' +
                '<td>' + dictBadge('wo_status', r.woStatus) + '</td>' +
                '<td><a class="btn btn-sm btn-outline-primary py-0" href="/statistics/trace?woNo=' + encodeURIComponent(r.woNo) + '"><i class="bi bi-search me-1"></i>追溯该工单</a></td>';
        }, 7);

        html += section('批次库存流水（全部业务）', 'bi-arrow-left-right', ['流水号', '业务类型', '业务单号', '变动数量', '结存数量', '时间', '操作人', '备注'], v.transactions, function (r) {
            var qty = Number(r.qtyChange);
            var qtyCls = qty < 0 ? 'text-danger' : 'text-success';
            return '<td>' + code(r.transNo) + '</td><td>' + dictBadge('inv_biz_type', r.bizType) + '</td><td>' + code(r.bizNo) + '</td>' +
                '<td class="text-end ' + qtyCls + '">' + esc(r.qtyChange) + '</td><td class="text-end">' + esc(r.qtyBalance) + '</td>' +
                '<td>' + dt(r.transTime) + '</td><td>' + esc(r.operName) + '</td><td class="small text-muted">' + esc(r.remark) + '</td>';
        }, 8);

        $('#wo-trace-result').addClass('d-none');
        $('#batch-trace-result').html(html).removeClass('d-none');
    }

    function traceBatch() {
        var batchNo = $.trim($('#batch-no-input').val() || '');
        if (!batchNo) {
            AquaMES.toast('请输入批次号', 'warning');
            return;
        }
        showLoading();
        var req = AquaMES.get('/api/statistics/trace/batch', { batchNo: batchNo }, function (data) {
            hideLoading();
            renderBatch(data);
        });
        req.done(function (res) {
            if (!res || res.code !== 200) {
                hideLoading();
                $('#trace-placeholder').removeClass('d-none');
            }
        }).fail(function () {
            hideLoading();
            $('#trace-placeholder').removeClass('d-none');
        });
    }

    /* ---------------- 成品溯源码 ---------------- */

    function renderTraceCode(v) {
        if (!v) { return; }
        var html = '<div class="aq-card"><div class="aq-card-body">' +
            '<div class="row g-4 align-items-center">' +
            '<div class="col-12 col-md-4 text-center">' +
            '<div class="aq-trace-qr-box d-inline-block p-2 bg-white border rounded-3">' +
            '<img src="' + esc(v.qrUrl) + '" alt="成品溯源码" class="img-fluid" style="width:220px;height:220px;">' +
            '</div>' +
            '<div class="small text-muted mt-2">扫码查看公开追溯报告</div>' +
            '</div>' +
            '<div class="col-12 col-md-8">' +
            '<div class="d-flex flex-wrap align-items-center gap-2 mb-2">' +
            '<h5 class="mb-0"><i class="bi bi-qr-code me-1 text-primary"></i>' + esc(v.woNo) + ' · ' + esc(v.productName) + '</h5>' +
            '<span class="badge text-bg-success">签名有效</span>' +
            '</div>' +
            '<div class="small text-muted">该二维码指向公开只读追溯页，手机或其他电脑扫码/打开链接无需登录即可查看；页面仅展示脱敏后的产品、批次、工序、原料批次、报工与质量摘要。</div>' +
            '<label class="form-label mt-3 mb-1" for="trace-public-url">公开追溯链接</label>' +
            '<div class="input-group input-group-sm">' +
            '<input type="text" class="form-control" id="trace-public-url" readonly value="' + esc(v.traceUrl) + '">' +
            '<button class="btn btn-outline-primary" type="button" id="btn-copy-trace-url"><i class="bi bi-clipboard me-1"></i>复制链接</button>' +
            '</div>' +
            '<div class="d-flex flex-wrap gap-2 mt-3">' +
            '<a href="' + esc(v.traceUrl) + '" target="_blank" rel="noopener" class="btn btn-primary btn-sm"><i class="bi bi-box-arrow-up-right me-1"></i>打开溯源页</a>' +
            '<a href="' + esc(v.qrDownloadUrl) + '" class="btn btn-outline-secondary btn-sm"><i class="bi bi-download me-1"></i>下载二维码 PNG</a>' +
            '<button type="button" class="btn btn-outline-success btn-sm" id="btn-open-print"><i class="bi bi-printer me-1"></i>打印追溯报告</button>' +
            '</div>' +
            '<div class="small text-muted mt-3"><i class="bi bi-shield-check me-1"></i>追溯 token 使用 HMAC-SHA256 签名，无法通过修改工单号枚举其他批次。</div>' +
            '</div>' +
            '</div>' +
            '</div></div>';
        $('#trace-code-result').html(html).removeClass('d-none');
    }

    function generateTraceCode() {
        var woNo = $.trim($('#code-wo-select').val() || '');
        if (!woNo) {
            AquaMES.toast('请先选择成品生产工单', 'warning');
            return;
        }
        var $btn = $('#btn-gen-code');
        $btn.prop('disabled', true).find('i').addClass('aq-spin');
        AquaMES.get('/api/statistics/trace-code', { woNo: woNo }, function (data) {
            renderTraceCode(data);
        }).always(function () {
            $btn.prop('disabled', false).find('i').removeClass('aq-spin');
        });
    }

    function copyTraceUrl() {
        var $input = $('#trace-public-url');
        var url = $input.val();
        if (!url) { return; }
        function done() { AquaMES.toast('公开追溯链接已复制', 'success'); }
        if (navigator.clipboard && window.isSecureContext) {
            navigator.clipboard.writeText(url).then(done, function () { fallbackCopy($input, done); });
        } else {
            fallbackCopy($input, done);
        }
    }

    function fallbackCopy($input, done) {
        $input[0].removeAttribute('readonly');
        $input[0].select();
        $input[0].setSelectionRange(0, 99999);
        try {
            if (document.execCommand('copy')) {
                done();
            } else {
                AquaMES.toast('请手动选中链接复制', 'warning');
            }
        } catch (e) {
            AquaMES.toast('请手动选中链接复制', 'warning');
        }
        $input.attr('readonly', 'readonly');
    }

    /* ---------------- 初始化 ---------------- */

    function loadWorkOrderOptions() {
        AquaMES.get('/api/production/options/workOrders', {}, function (list) {
            var html = '<option value="">请选择工单</option>';
            $.each(list || [], function (i, w) {
                html += '<option value="' + AquaMES.escapeHtml(w.woNo) + '">' + AquaMES.escapeHtml(w.woNo + ' - ' + (w.productName || '')) + '</option>';
            });
            $('#wo-select').html(html);
            $('#code-wo-select').html(html);
        });
    }

    function syncTabPlaceholder(target) {
        if (target === '#pane-code') {
            $('#trace-placeholder, #trace-loading, #wo-trace-result, #batch-trace-result').addClass('d-none');
            return;
        }
        $('#trace-loading').addClass('d-none');
        if (target === '#pane-wo') {
            $('#batch-trace-result').addClass('d-none');
            $('#trace-placeholder').toggleClass('d-none', !$('#wo-trace-result').hasClass('d-none'));
        } else if (target === '#pane-batch') {
            $('#wo-trace-result').addClass('d-none');
            $('#trace-placeholder').toggleClass('d-none', !$('#batch-trace-result').hasClass('d-none'));
        }
    }

    function bindEvents() {
        $('#trace-tabs button[data-bs-toggle="pill"]').on('shown.bs.tab', function (e) {
            syncTabPlaceholder($(e.target).attr('data-bs-target'));
        });
        $('#btn-trace-wo').on('click', traceWorkOrder);
        $('#wo-select').on('change', function () {
            var v = $(this).val();
            if (v) {
                $('#wo-no-input').val(v);
                traceWorkOrder();
            }
        });
        $('#wo-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); traceWorkOrder(); }
        });
        $('#btn-trace-batch').on('click', traceBatch);
        $('#batch-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); traceBatch(); }
        });
        $('#btn-gen-code').on('click', generateTraceCode);
        $('#trace-code-result').on('click', '#btn-copy-trace-url', copyTraceUrl);
        $('#trace-code-result').on('click', '#btn-open-print', function () {
            var $input = $('#trace-public-url');
            var url = $input.val();
            if (!url) { return; }
            var printUrl = url + (url.indexOf('?') >= 0 ? '&' : '?') + 'print=1';
            window.open(printUrl, '_blank', 'noopener');
        });
    }

    $(function () {
        loadWorkOrderOptions();
        bindEvents();
        var qs = new URLSearchParams(window.location.search);
        var woNo = qs.get('woNo');
        var batchNo = qs.get('batchNo');
        if (woNo) {
            $('#wo-no-input').val(woNo);
            traceWorkOrder();
        } else if (batchNo) {
            if (window.bootstrap && document.getElementById('tab-batch')) {
                new bootstrap.Tab(document.getElementById('tab-batch')).show();
            }
            $('#batch-no-input').val(batchNo);
            traceBatch();
        }
    });
})(jQuery);
