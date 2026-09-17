package com.yoshikawa.watchchecker.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.yoshikawa.watchchecker.domain.Admin;

@Mapper
public interface AdminMapper {
	
	@Select("""
			SELECT
				id,
				login_id,
				login_pass
			FROM admins
			WHERE login_id = #{loginId}
			""")
	Admin findByLoginId(String loginId);
}
