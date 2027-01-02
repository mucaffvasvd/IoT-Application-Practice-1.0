package com.aquames.module.statistics.controller;

import com.aquames.common.BusinessException;
import com.aquames.module.statistics.service.PublicTraceService;
import com.aquames.module.statistics.service.TraceCodeService;
import com.aquames.module.statistics.vo.PublicTraceVO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

/**
 * 公开成品追溯页：无需登录，凭 HMAC 签名 token 访问只读脱敏追溯报告。
 * 该路径在 WebMvcConfig.PUBLIC_PATHS 中放行，仅暴露白名单字段，不提供任何写操作。
 */
@Controller
public class PublicTraceController {

    private final TraceCodeService traceCodeService;
    private final PublicTraceService publicTraceService;

    public PublicTraceController(TraceCodeService traceCodeService, PublicTraceService publicTraceService) {
        this.traceCodeService = traceCodeService;
        this.publicTraceService = publicTraceService;
    }

    @GetMapping("/trace/{token}")
    public ModelAndView publicTrace(@PathVariable("token") String token) {
        String woNo = traceCodeService.resolveWoNo(token);
        if (woNo == null) {
            return invalid();
        }
        try {
            PublicTraceVO trace = publicTraceService.loadPublicTrace(woNo);
            ModelAndView mav = new ModelAndView("trace/public");
            mav.getModel().put("trace", trace);
            mav.getModel().put("tokenTail", token.length() > 10 ? token.substring(token.length() - 10) : token);
            return mav;
        } catch (BusinessException e) {
            return invalid();
        }
    }

    private ModelAndView invalid() {
        ModelAndView mav = new ModelAndView("trace/invalid");
        mav.setStatus(HttpStatus.NOT_FOUND);
        return mav;
    }
}
