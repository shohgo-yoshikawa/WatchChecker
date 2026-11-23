package com.yoshikawa.watchchecker.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.yoshikawa.watchchecker.domain.Admin;

@Mapper
public interface AdminMapper {
	
    // ログインIDから管理者情報を取得
	@Select("""
			SELECT
				id,
				login_id,
				login_pass
			FROM admins
			WHERE login_id = #{loginId}
			""")
	Admin findByLoginId(@Param("loginId") String loginId);
}
