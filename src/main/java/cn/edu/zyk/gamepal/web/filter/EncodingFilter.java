package cn.edu.zyk.gamepal.web.filter;

import javax.servlet.*;
import java.io.IOException;

/** 编码过滤器：统一设置 request/response 的 UTF-8 编码。 */
public class EncodingFilter implements Filter {

    @Override public void init(FilterConfig f) {}
    @Override public void destroy() {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        chain.doFilter(request, response);
    }
}
