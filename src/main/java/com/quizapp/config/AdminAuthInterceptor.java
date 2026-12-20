
package com.quizapp.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        String uri = request.getRequestURI();

        // Allow admin login and registration pages
        if (uri.equals("/admin-login")
                || uri.equals("/admin-register")) {
            return true;
        }

        // Protect all other admin pages
        if (uri.startsWith("/admin")) {

            HttpSession session = request.getSession(false);

            if (session == null ||
                    session.getAttribute("adminId") == null) {

                response.sendRedirect("/admin-login");
                return false;
            }
        }

        return true;
    }
}
