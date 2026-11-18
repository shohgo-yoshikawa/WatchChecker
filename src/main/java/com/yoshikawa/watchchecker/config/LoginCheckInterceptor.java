package com.yoshikawa.watchchecker.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginCheckInterceptor implements HandlerInterceptor {
	
	@Override
	public boolean preHandle(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler)throws Exception{
		//CORSの事前確認リクエストは通す
		if("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			return true;
		}
		
		//現在のセッションを獲得する
		HttpSession session = request.getSession(false);
		
		//ログイン情報があればアクセスを許可する
		if(session != null && session.getAttribute("loginAdmin") != null) {
			return true;
		}
		
		//ログインしていなければ401エラーを返す
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setCharacterEncoding("UTF-8");
		response.setContentType("application/json;charset=UTF-8");
		response.getWriter().write(
			"{\"message\":\"ログインしていません\"}"
				
			);
		return false;
	}

}
