/* 采集记录页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1,
        pageSize: 10,
        stations: [],
        equipments: [],
        optionsLoaded: false
    };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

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

    function pad2(n) {
        return n < 10 ? '0' + n : String(n);
    }

    function nowInputValue() {
        var d = new Date();
        return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate())
            + 'T' + pad2(d.getHours()) + ':' + pad2(d.getMinutes()) + ':' + pad2(d.getSeconds());
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            stationKeyword: $('#q-stationKeyword').val().trim(),
            equipmentKeyword: $('#q-equipmentKeyword').val().trim(),
            collectType: $('#q-collectType').val(),
            source: $('#q-source').val(),
            status: $('#q-status').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/collection/record/page', params(), function (page) {
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无采集记录</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    var stationHtml = r.stationCode
                        ? '<span class="aq-code">' + esc(r.stationCode) + '</span> <span class="small">' + esc(r.stationName) + '</span>'
                        : '-';
                    var equipmentHtml = r.equipmentCode
                        ? '<span class="aq-code">' + esc(r.equipmentCode) + '</span> <span class="small">' + esc(r.equipmentName) + '</span>'
                        : '-';
                    var rawHtml = r.rawValue === null || r.rawValue === undefined || r.rawValue === ''
                        ? '-' : '<code>' + esc(r.rawValue) + '</code>';
                    var parsedHtml = r.parsedValue === null || r.parsedValue === undefined || r.parsedValue === ''
                        ? '-' : esc(r.parsedValue) + (r.parsedUnit ? ' <span class="text-muted small">' + esc(r.parsedUnit) + '</span>' : '');
                    html += '<tr>' +
                        '<td>' + esc(r.recordId) + '</td>' +
                        '<td>' + stationHtml + '</td>' +
                        '<td>' + equipmentHtml + '</td>' +
                        '<td>' + dictBadge('collect_type', r.collectType) + '</td>' +
                        '<td>' + rawHtml + '</td>' +
                        '<td>' + parsedHtml + '</td>' +
                        '<td>' + dictBadge('collect_source', r.source) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.collectTime) + '</td>' +
                        '<td>' + dictBadge('collect_status', r.status) + '</td>' +
                        '<td class="small text-muted">' + esc(r.remark) + '</td>' +
                        '</tr>';
                });
            }
            $('#record-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#record-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#record-pager'), page, loadList);
        });
    }

    function loadOptions(cb) {
        if (state.optionsLoaded) {
            if (cb) { cb(); }
            return;
        }
        AquaMES.get('/api/base/org/options', {}, function (orgs) {
            state.stations = $.grep(orgs || [], function (o) { return o.orgType === 6 && o.status === 0; });
            AquaMES.get('/api/equipment/equipment/options', {}, function (list) {
                state.equipments = $.grep(list || [], function (e) { return e.status !== 3 && e.status !== 4; });
                state.optionsLoaded = true;
                if (cb) { cb(); }
            });
        });
    }

    function fillStationSelect(selectedId) {
        var html = '<option value="">请选择工位</option>';
        $.each(state.stations, function (i, o) {
            html += '<option value="' + o.orgId + '"' + (String(o.orgId) === String(selectedId || '') ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(o.orgCode + ' - ' + o.orgName) + '</option>';
        });
        $('#manual-stationId').html(html);
    }

    function fillEquipmentSelect(selectedId) {
        var html = '<option value="">不关联设备（选填）</option>';
        $.each(state.equipments, function (i, e) {
            html += '<option value="' + e.equipmentId + '"' + (String(e.equipmentId) === String(selectedId || '') ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(e.equipmentCode + ' - ' + e.equipmentName) + '</option>';
        });
        $('#manual-equipmentId').html(html);
    }

    function openManual() {
        $('#manual-form')[0].reset();
        loadOptions(function () {
            fillStationSelect(null);
            fillEquipmentSelect(null);
            AquaMES.fillDictSelect($('#manual-collectType'), 'collect_type', '1', null);
            $('#manual-collectTime').val(nowInputValue());
            AquaMES.showModal('manual-modal');
        });
    }

    function normalizeTimeInput(val) {
        if (!val) { return ''; }
        var s = String(val).replace('T', ' ');
        if (s.length === 16) { s += ':00'; }
        return s;
    }

    function saveManual() {
        var stationId = $('#manual-stationId').val();
        var collectType = $('#manual-collectType').val();
        var raw = $('#manual-rawValue').val().trim();
        var parsed = $('#manual-parsedValue').val().trim();
        if (!stationId) { AquaMES.toast('请选择工位', 'warning'); return; }
        if (!collectType) { AquaMES.toast('请选择采集类型', 'warning'); return; }
        if (!raw && !parsed) { AquaMES.toast('原始值和解析值至少填写一项', 'warning'); return; }
        var slaveVal = $('#manual-slaveId').val().trim();
        var regVal = $('#manual-registerAddr').val().trim();
        var dto = {
            stationId: Number(stationId),
            equipmentId: $('#manual-equipmentId').val() ? Number($('#manual-equipmentId').val()) : null,
            collectType: Number(collectType),
            slaveId: slaveVal === '' ? null : Number(slaveVal),
            registerAddr: regVal === '' ? null : Number(regVal),
            rawValue: raw,
            parsedValue: parsed,
            collectTime: normalizeTimeInput($('#manual-collectTime').val()),
            remark: $('#manual-remark').val().trim()
        };
        AquaMES.postJson('/api/collection/record/add', dto, function () {
            AquaMES.hideModal('manual-modal');
            AquaMES.toast('手工补录成功', 'success');
            loadList(1);
        });
    }

    function openReplay() {
        $('#replay-file').val('');
        $('#replay-result').addClass('d-none');
        $('#replay-summary').text('');
        $('#replay-errors').empty();
        $('#replay-errors-wrap').addClass('d-none');
        AquaMES.showModal('replay-modal');
    }

    function downloadTemplate() {
        var lines = [
            'station_code,equipment_code,collect_type,raw_value,slave_id,register_addr,collect_time,remark',
            'ST01-01,EQ005,card,0x03E9,1,0,2026-12-29 18:00:00,CSV回放刷卡',
            'ST02-01,EQ001,weight,0x092E,2,0,2026-12-29 18:01:00,CSV回放称重',
            'ST06-01,EQ004,count,0x000C,3,0,2026-12-29 18:02:00,CSV回放盘数'
        ];
        var blob = new Blob(['\uFEFF' + lines.join('\r\n') + '\r\n'], { type: 'text/csv;charset=utf-8' });
        var url = URL.createObjectURL(blob);
        var a = document.createElement('a');
        a.href = url;
        a.download = '采集记录回放模板.csv';
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        setTimeout(function () { URL.revokeObjectURL(url); }, 1000);
    }

    function doReplay() {
        var input = document.getElementById('replay-file');
        if (!input.files || input.files.length === 0) {
            AquaMES.toast('请选择要回放的 CSV 文件', 'warning');
            return;
        }
        var file = input.files[0];
        if (!/\.csv$/i.test(file.name)) {
            AquaMES.toast('CSV 回放仅支持 .csv 文件', 'warning');
            return;
        }
        var fd = new FormData();
        fd.append('file', file);
        var $btn = $('#btn-do-replay');
        $btn.prop('disabled', true);
        $.ajax({
            url: '/api/collection/record/replay',
            type: 'POST',
            data: fd,
            processData: false,
            contentType: false,
            dataType: 'json'
        }).done(function (res) {
            if (res && res.code === 200) {
                var r = res.data || {};
                $('#replay-summary').text('共 ' + (r.total || 0) + ' 行：成功入库 ' + (r.successCount || 0)
                    + ' 条（正常 ' + (r.normalCount || 0) + ' 条，解析失败 ' + (r.parseFailCount || 0)
                    + ' 条），跳过失败 ' + (r.failCount || 0) + ' 条。');
                var $err = $('#replay-errors').empty();
                var errors = r.errors || [];
                if (errors.length > 0) {
                    $.each(errors, function (i, msg) {
                        $err.append($('<li></li>').text(msg));
                    });
                    $('#replay-errors-wrap').removeClass('d-none');
                } else {
                    $('#replay-errors-wrap').addClass('d-none');
                }
                $('#replay-result').removeClass('d-none');
                if ((r.successCount || 0) > 0) {
                    AquaMES.toast('CSV 回放完成，成功入库 ' + r.successCount + ' 条', 'success');
                    loadList(1);
                } else {
                    AquaMES.toast('CSV 回放未入库任何记录，请查看失败明细', 'danger');
                }
            } else {
                AquaMES.toast((res && res.message) || 'CSV 回放失败', 'danger');
                if (res && res.code === 401) {
                    setTimeout(function () { window.location.href = '/login'; }, 900);
                }
            }
        }).fail(function (xhr) {
            var res = xhr.responseJSON;
            AquaMES.toast((res && res.message) || ('CSV 回放失败（HTTP ' + xhr.status + '）'), 'danger');
        }).always(function () {
            $btn.prop('disabled', false);
        });
    }

    $(function () {
        AquaMES.loadDict('collect_type', function () {
            AquaMES.fillDictSelect($('#q-collectType'), 'collect_type', '', '全部');
            AquaMES.loadDict('collect_source', function () {
                AquaMES.fillDictSelect($('#q-source'), 'collect_source', '', '全部');
                AquaMES.loadDict('collect_status', function () {
                    AquaMES.fillDictSelect($('#q-status'), 'collect_status', '', '全部');
                    loadList(1);
                });
            });
        });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-manual').on('click', openManual);
        $('#btn-save-manual').on('click', saveManual);
        $('#btn-open-replay').on('click', openReplay);
        $('#btn-download-template').on('click', downloadTemplate);
        $('#btn-do-replay').on('click', doReplay);
    });
})(jQuery);
