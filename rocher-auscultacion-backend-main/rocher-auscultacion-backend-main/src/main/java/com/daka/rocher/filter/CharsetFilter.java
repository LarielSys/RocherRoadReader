package com.daka.rocher.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;


import java.io.IOException;

public class CharsetFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setContentType("application/json; charset=UTF-8");
        chain.doFilter(request, response);
    }

    // Other methods can remain empty
}